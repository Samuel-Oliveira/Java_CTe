package br.com.swconsultoria.cte.dom;

import br.com.swconsultoria.certificado.Certificado;
import br.com.swconsultoria.certificado.CertificadoService;
import br.com.swconsultoria.cte.dom.enuns.AmbienteEnum;
import br.com.swconsultoria.cte.dom.enuns.EstadosEnum;
import org.junit.jupiter.api.Test;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfiguracoesCteTest {

    private static final int CONFIGURACOES = 20000;

    /** O charset padrão é do processo inteiro: se ficar nulo, derruba quem estiver assinando em outra thread. */
    @Test
    void criarConfiguracoesNaoDeixaOutraThreadSemCharset() throws Exception {
        Certificado certificado = CertificadoService.certificadoPfxBytes(
                Files.readAllBytes(Paths.get("src/test/resources/assinar-empresa-a.pfx")), "123456");
        Logger logger = Logger.getLogger(ConfiguracoesCte.class.getName());
        Level nivel = logger.getLevel();
        AtomicBoolean criando = new AtomicBoolean(true);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        logger.setLevel(Level.OFF);
        try {
            Future<Integer> leituras = executor.submit(() -> {
                int nulas = 0;
                while (criando.get()) {
                    nulas += Charset.defaultCharset() == null ? 1 : 0;
                }
                return nulas;
            });
            for (int i = 0; i < CONFIGURACOES; i++) {
                ConfiguracoesCte.criarConfiguracoes(EstadosEnum.GO, AmbienteEnum.HOMOLOGACAO, certificado, "schemas");
            }
            criando.set(false);
            assertEquals(0, leituras.get(), "leituras do charset padrão que vieram nulas");
        } finally {
            criando.set(false);
            executor.shutdownNow();
            logger.setLevel(nivel);
        }
    }
}
