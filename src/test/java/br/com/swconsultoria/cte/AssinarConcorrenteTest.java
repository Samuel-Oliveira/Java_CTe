package br.com.swconsultoria.cte;

import br.com.swconsultoria.certificado.Certificado;
import br.com.swconsultoria.certificado.CertificadoService;
import br.com.swconsultoria.cte.dom.ConfiguracoesCte;
import br.com.swconsultoria.cte.dom.enuns.AmbienteEnum;
import br.com.swconsultoria.cte.dom.enuns.AssinaturaEnum;
import br.com.swconsultoria.cte.dom.enuns.EstadosEnum;
import br.com.swconsultoria.cte.exception.CteException;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Assina em paralelo com os certificados de duas empresas. Os PFX são autoassinados e fictícios.
 */
class AssinarConcorrenteTest {

    private static final String SENHA = "123456";
    private static final int THREADS = 8;
    private static final int ASSINATURAS = 1000;
    private static final String XML = "<eventoCTe xmlns=\"http://www.portalfiscal.inf.br/cte\" versao=\"4.00\">"
            + "<infEvento Id=\"ID1\"><tpEvento>110111</tpEvento></infEvento></eventoCTe>";

    @Test
    void cadaEmpresaAssinaComOProprioCertificado() throws Exception {
        Empresa[] empresas = {new Empresa("empresa-a"), new Empresa("empresa-b")};
        List<Callable<Boolean>> tarefas = new ArrayList<>();
        for (int i = 0; i < ASSINATURAS; i++) {
            Empresa empresa = empresas[i % empresas.length];
            tarefas.add(() -> empresa.assinou(empresa.assina()));
        }

        int trocadas = 0;
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        try {
            for (Future<Boolean> assinatura : executor.invokeAll(tarefas)) {
                trocadas += assinatura.get() ? 0 : 1;
            }
        } finally {
            executor.shutdownNow();
        }

        assertEquals(0, trocadas, "XMLs assinados com a chave ou o certificado de outra empresa");
    }

    /** O mesmo cruzamento sem depender do escalonador: a empresa B assina enquanto a A carrega o certificado. */
    @Test
    void assinaturaDeOutraEmpresaNoMeioDaPrimeiraNaoInterfere() throws Exception {
        Empresa empresaA = new Empresa("empresa-a");
        Empresa empresaB = new Empresa("empresa-b");
        empresaA.config.setCertificado(new CertificadoIntercalado(empresaA.config.getCertificado(), empresaB));

        assertTrue(empresaA.assinou(empresaA.assina()), "XML assinado com a chave ou o certificado de outra empresa");
    }

    /** Certificado que faz outra empresa assinar toda vez que o alias dele é lido. */
    private static final class CertificadoIntercalado extends Certificado {

        private final Empresa outra;

        private CertificadoIntercalado(Certificado original, Empresa outra) {
            this.outra = outra;
            setNome(original.getNome());
            setSenha(original.getSenha());
            setArquivoBytes(original.getArquivoBytes());
            setTipoCertificado(original.getTipoCertificado());
        }

        @Override
        public String getNome() {
            try {
                outra.assina();
            } catch (CteException e) {
                throw new IllegalStateException(e);
            }
            return super.getNome();
        }
    }

    private static final class Empresa {

        private final ConfiguracoesCte config;
        private final X509Certificate certificado;

        private Empresa(String nome) throws Exception {
            byte[] pfx = Files.readAllBytes(Paths.get("src/test/resources/assinar-" + nome + ".pfx"));
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(new ByteArrayInputStream(pfx), SENHA.toCharArray());
            certificado = (X509Certificate) keyStore.getCertificate(nome);
            config = ConfiguracoesCte.criarConfiguracoes(EstadosEnum.GO, AmbienteEnum.HOMOLOGACAO,
                    CertificadoService.certificadoPfxBytes(pfx, SENHA), "schemas");
        }

        private String assina() throws CteException {
            return Assinar.assinaCte(config, XML, AssinaturaEnum.EVENTO);
        }

        private boolean assinou(String xml) throws Exception {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            Document document = factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            ((Element) document.getElementsByTagName("infEvento").item(0)).setIdAttribute("Id", true);

            String publicado = document.getElementsByTagNameNS(XMLSignature.XMLNS, "X509Certificate")
                    .item(0).getTextContent().replaceAll("\\s", "");
            DOMValidateContext contexto = new DOMValidateContext(certificado.getPublicKey(),
                    document.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature").item(0));
            // o CT-e assina com SHA-1, que a validação segura dos JDKs novos recusa
            contexto.setProperty("org.jcp.xml.dsig.secureValidation", Boolean.FALSE);

            return publicado.equals(Base64.getEncoder().encodeToString(certificado.getEncoded()))
                    && XMLSignatureFactory.getInstance("DOM").unmarshalXMLSignature(contexto).validate(contexto);
        }
    }
}
