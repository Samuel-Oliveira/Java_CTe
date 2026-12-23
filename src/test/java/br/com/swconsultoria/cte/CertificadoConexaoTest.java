package br.com.swconsultoria.cte;

import br.com.swconsultoria.certificado.Certificado;
import br.com.swconsultoria.certificado.CertificadoService;
import br.com.swconsultoria.cte.dom.ConfiguracoesCte;
import br.com.swconsultoria.cte.dom.Evento;
import br.com.swconsultoria.cte.dom.enuns.AmbienteEnum;
import br.com.swconsultoria.cte.dom.enuns.ConsultaDFeEnum;
import br.com.swconsultoria.cte.dom.enuns.EstadosEnum;
import br.com.swconsultoria.cte.dom.enuns.PessoaEnum;
import br.com.swconsultoria.cte.exception.CteException;
import br.com.swconsultoria.cte.schema_400.TCTe;
import br.com.swconsultoria.cte.schema_400.TCTeOS;
import br.com.swconsultoria.cte.schema_400.TCTeSimp;
import br.com.swconsultoria.cte.schema_400_eventos.TRetEvento;
import br.com.swconsultoria.cte.util.CancelamentoUtil;
import br.com.swconsultoria.cte.util.CartaCorrecaoUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsExchange;
import com.sun.net.httpserver.HttpsParameters;
import com.sun.net.httpserver.HttpsServer;
import org.apache.commons.httpclient.protocol.Protocol;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.TrustManagerFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Confere com que certificado cada serviço se conecta, contra um servidor HTTPS local que exige o certificado do
 * cliente. Não acessa a SEFAZ. Os PFX são autoassinados e fictícios.
 */
class CertificadoConexaoTest {

    private static final String SENHA = "123456";
    private static final String SENHA_CACERT = "changeit";
    private static final String EMPRESA_A = "empresa-a";
    private static final String EMPRESA_B = "empresa-b";
    private static final String CHAVE = "52261112345678000195570010000001231000001234";
    private static final int THREADS = 8;
    private static final int CONEXOES = 80;

    @TempDir
    static Path pasta;

    private static HttpsServer servidor;
    private static ExecutorService executorServidor;
    private static byte[] cacert;
    private static Path webServices;
    private static volatile String ultimaEmpresa;

    /** Toda chamada da biblioteca que abre conexão. */
    enum Servico {
        STATUS(Cte::statusServico),
        CONSULTA(config -> Cte.consultaXml(config, CHAVE)),
        DISTRIBUICAO(config -> Cte.distribuicaoDfe(config, PessoaEnum.JURIDICA, "12345678000195",
                ConsultaDFeEnum.NSU, "000000000000000")),
        ENVIO_CTE(config -> Cte.enviarCte(config, new TCTe())),
        ENVIO_CTE_OS(config -> Cte.enviarCteOS(config, new TCTeOS())),
        ENVIO_CTE_SIMP(config -> Cte.enviarCteSimp(config, new TCTeSimp())),
        EVENTO(config -> Cte.cancelarCte(config, CancelamentoUtil.montaCancelamento(evento(), config), false));

        private final Chamada chamada;

        Servico(Chamada chamada) {
            this.chamada = chamada;
        }
    }

    interface Chamada {
        void executa(ConfiguracoesCte config) throws CteException;
    }

    @BeforeAll
    static void sobeServidor() throws Exception {
        KeyStore confiaveis = KeyStore.getInstance("JKS");
        confiaveis.load(null, null);
        for (String empresa : new String[]{EMPRESA_A, EMPRESA_B}) {
            confiaveis.setCertificateEntry(empresa, keyStore(empresa).getCertificate(empresa));
        }
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        confiaveis.store(saida, SENHA_CACERT.toCharArray());
        cacert = saida.toByteArray();

        KeyManagerFactory chaves = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        chaves.init(keyStore(EMPRESA_A), SENHA.toCharArray());
        TrustManagerFactory confianca = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        confianca.init(confiaveis);
        SSLContext ssl = SSLContext.getInstance("TLSv1.2");
        ssl.init(chaves.getKeyManagers(), confianca.getTrustManagers(), null);

        servidor = HttpsServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        servidor.setHttpsConfigurator(new HttpsConfigurator(ssl) {
            @Override
            public void configure(HttpsParameters parametros) {
                SSLParameters sslParametros = getSSLContext().getDefaultSSLParameters();
                sslParametros.setNeedClientAuth(true);
                parametros.setSSLParameters(sslParametros);
            }
        });
        servidor.createContext("/status", troca -> responde(troca, 200));
        // nos outros serviços só interessa quem conectou: a Fault encerra a chamada
        servidor.createContext("/", troca -> responde(troca, 500));
        executorServidor = Executors.newFixedThreadPool(THREADS);
        servidor.setExecutor(executorServidor);
        servidor.start();

        String url = "https://localhost:" + servidor.getAddress().getPort();
        webServices = pasta.resolve("WebServicesTeste.ini");
        Files.write(webServices, ("[CTe_GO_H]\nUsar=CTe_SVRS_H\n[CTe_SVRS_H]\n"
                + "CTeStatusServico_4.00=" + url + "/status\n"
                + "CTeConsultaProtocolo_4.00=" + url + "/consulta\n"
                + "CTeRecepcaoSinc_4.00=" + url + "/cte\n"
                + "CTeRecepcaoOS_4.00=" + url + "/cteos\n"
                + "CTeRecepcaoSimp_4.00=" + url + "/ctesimp\n"
                + "RecepcaoEvento_4.00=" + url + "/evento\n"
                + "[CTe_AN_H]\nCTeDistribuicaoDFe_1.00=" + url + "/distribuicao\n").getBytes(StandardCharsets.UTF_8));
    }

    @AfterAll
    static void desceServidor() {
        servidor.stop(0);
        executorServidor.shutdownNow();
    }

    @AfterEach
    void desfazRegistroDoProcesso() {
        Protocol.unregisterProtocol("https");
    }

    @ParameterizedTest
    @EnumSource(Servico.class)
    void modoMultithreadingConectaComOCertificadoDaConfiguracao(Servico servico) throws Exception {
        Cte.statusServico(config(EMPRESA_B, false));
        assertEquals(EMPRESA_B, ultimaEmpresa);
        Protocol doProcesso = Protocol.getProtocol("https");

        assertEquals(EMPRESA_A, empresaQueConectou(servico, config(EMPRESA_A, true)));

        assertSame(doProcesso, Protocol.getProtocol("https"), "o modo multithreading trocou o certificado do processo");
    }

    @ParameterizedTest
    @EnumSource(Servico.class)
    void modoPadraoContinuaRegistrandoOCertificadoNoProcesso(Servico servico) throws Exception {
        Cte.statusServico(config(EMPRESA_B, false));
        Protocol anterior = Protocol.getProtocol("https");

        assertEquals(EMPRESA_A, empresaQueConectou(servico, config(EMPRESA_A, false)));

        assertNotSame(anterior, Protocol.getProtocol("https"));
    }

    @Test
    void empresasSimultaneasConectamCadaUmaComOSeuCertificado() throws Exception {
        List<Callable<Boolean>> tarefas = new ArrayList<>();
        for (int i = 0; i < CONEXOES; i++) {
            String empresa = i % 2 == 0 ? EMPRESA_A : EMPRESA_B;
            // o servidor devolve no xMotivo a empresa do certificado que recebeu
            tarefas.add(() -> empresa.equals(Cte.statusServico(config(empresa, true)).getXMotivo()));
        }

        int trocadas = 0;
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        try {
            for (Future<Boolean> conexao : executor.invokeAll(tarefas)) {
                trocadas += conexao.get() ? 0 : 1;
            }
        } finally {
            executor.shutdownNow();
        }

        assertEquals(0, trocadas, "conexões abertas com o certificado de outra empresa");
    }

    @Test
    void montarProcEventoNaoTrocaOCertificadoDoProcesso() throws Exception {
        Cte.statusServico(config(EMPRESA_B, false));
        Protocol doProcesso = Protocol.getProtocol("https");
        ConfiguracoesCte empresaA = config(EMPRESA_A, false);

        CancelamentoUtil.criaProcEventoCancelamento(empresaA,
                CancelamentoUtil.montaCancelamento(evento(), empresaA), new TRetEvento());
        assertSame(doProcesso, Protocol.getProtocol("https"), "criaProcEventoCancelamento");

        CartaCorrecaoUtil.criaProcEventoCCe(empresaA,
                CancelamentoUtil.montaCancelamento(evento(), empresaA), new TRetEvento());
        assertSame(doProcesso, Protocol.getProtocol("https"), "criaProcEventoCCe");
    }

    @Test
    void montarProcEventoContinuaRecusandoCertificadoVencido() throws Exception {
        ConfiguracoesCte vencida = config(EMPRESA_A, false);
        vencida.getCertificado().setValido(false);

        assertThrows(CteException.class, () -> CancelamentoUtil.criaProcEventoCancelamento(vencida,
                CancelamentoUtil.montaCancelamento(evento(), vencida), new TRetEvento()));
        assertThrows(CteException.class, () -> CartaCorrecaoUtil.criaProcEventoCCe(vencida,
                CancelamentoUtil.montaCancelamento(evento(), vencida), new TRetEvento()));
    }

    private static String empresaQueConectou(Servico servico, ConfiguracoesCte config) throws CteException {
        ultimaEmpresa = null;
        if (servico == Servico.STATUS) {
            servico.chamada.executa(config);
        } else {
            assertThrows(CteException.class, () -> servico.chamada.executa(config));
        }
        return ultimaEmpresa;
    }

    private static void responde(HttpExchange troca, int status) throws IOException {
        X509Certificate cliente = (X509Certificate) ((HttpsExchange) troca).getSSLSession().getPeerCertificates()[0];
        String empresa = cliente.getSubjectX500Principal().getName().contains("EMPRESA FICTICIA A") ? EMPRESA_A : EMPRESA_B;
        ultimaEmpresa = empresa;
        InputStream corpo = troca.getRequestBody();
        byte[] descarte = new byte[4096];
        while (corpo.read(descarte) != -1) {
            // lê até o fim para o cliente terminar o envio
        }
        String conteudo = status == 200
                ? "<cteStatusServicoCTResult xmlns=\"http://www.portalfiscal.inf.br/cte/wsdl/CTeStatusServicoV4\">"
                + "<retConsStatServCTe xmlns=\"http://www.portalfiscal.inf.br/cte\" versao=\"4.00\"><cStat>107</cStat>"
                + "<xMotivo>" + empresa + "</xMotivo></retConsStatServCTe></cteStatusServicoCTResult>"
                : "<soap:Fault><soap:Code><soap:Value>soap:Receiver</soap:Value></soap:Code>"
                + "<soap:Reason><soap:Text xml:lang=\"pt\">teste</soap:Text></soap:Reason></soap:Fault>";
        byte[] resposta = ("<soap:Envelope xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\"><soap:Body>"
                + conteudo + "</soap:Body></soap:Envelope>").getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().set("Content-Type", "application/soap+xml; charset=utf-8");
        troca.sendResponseHeaders(status, resposta.length);
        troca.getResponseBody().write(resposta);
        troca.close();
    }

    private static ConfiguracoesCte config(String empresa, boolean multithreading) throws Exception {
        Certificado certificado = CertificadoService.certificadoPfxBytes(pfx(empresa), SENHA);
        certificado.setModoMultithreading(multithreading);
        ConfiguracoesCte config = ConfiguracoesCte.criarConfiguracoes(EstadosEnum.GO, AmbienteEnum.HOMOLOGACAO,
                certificado, "schemas");
        config.setCacert(new ByteArrayInputStream(cacert));
        config.setArquivoWebService(webServices.toString());
        return config;
    }

    private static Evento evento() {
        Evento evento = new Evento();
        evento.setChave(CHAVE);
        evento.setCnpj("12345678000195");
        evento.setProtocolo("152260000000001");
        evento.setMotivo("Teste de cancelamento do CT-e");
        return evento;
    }

    private static KeyStore keyStore(String empresa) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(new ByteArrayInputStream(pfx(empresa)), SENHA.toCharArray());
        return keyStore;
    }

    private static byte[] pfx(String empresa) throws IOException {
        return Files.readAllBytes(Paths.get("src/test/resources/assinar-" + empresa + ".pfx"));
    }
}
