package br.com.swconsultoria.cte.util;

import br.com.swconsultoria.certificado.Certificado;
import br.com.swconsultoria.certificado.CertificadoService;
import br.com.swconsultoria.certificado.exception.CertificadoException;
import br.com.swconsultoria.cte.dom.ConfiguracoesCte;
import br.com.swconsultoria.cte.exception.CteException;
import org.apache.axis2.client.Options;
import org.apache.axis2.client.Stub;
import org.apache.axis2.transport.http.HTTPConstants;
import org.apache.commons.httpclient.HttpClient;

/**
 * Configuração da conexão dos stubs dos serviços do CT-e.
 */
public class StubUtil {

    private StubUtil() {}

    /**
     * Com o modo multithreading do {@link Certificado} ligado ({@code certificado.setModoMultithreading(true)}), faz o
     * stub se conectar com o certificado desta configuração, sem usar nem trocar o certificado SSL do processo.
     * Com o modo desligado, que é o padrão, não faz nada: vale o certificado registrado no processo por
     * {@link ConfiguracoesUtil#iniciaConfiguracoes(ConfiguracoesCte)}.
     *
     * @param stub   stub do serviço que será chamado
     * @param config configuração com o certificado e, se houver, o cacert
     * @param url    endereço do serviço
     * @throws CteException se não for possível carregar o certificado ou o cacert
     */
    public static void configuraHttpClient(Stub stub, ConfiguracoesCte config, String url) throws CteException {
        Certificado certificado = config.getCertificado();
        if (!certificado.isModoMultithreading()) {
            return;
        }

        try {
            HttpClient httpClient = ObjetoCTeUtil.verifica(config.getCacert()).isPresent()
                    ? CertificadoService.getHttpsClient(certificado, url, config.getCacert())
                    : CertificadoService.getHttpsClient(certificado, url);

            Options options = stub._getServiceClient().getOptions();
            options.setProperty(HTTPConstants.CACHED_HTTP_CLIENT, httpClient);
            options.setProperty(HTTPConstants.CUSTOM_PROTOCOL_HANDLER, httpClient.getHostConfiguration().getProtocol());
        } catch (CertificadoException e) {
            throw new CteException(e);
        }
    }

}
