package br.com.swconsultoria.cte.eventos;

import br.com.swconsultoria.cte.dom.ConfiguracoesCte;
import br.com.swconsultoria.cte.dom.Evento;
import br.com.swconsultoria.cte.dom.enuns.AmbienteEnum;
import br.com.swconsultoria.cte.dom.enuns.EstadosEnum;
import br.com.swconsultoria.cte.dom.enuns.EventosEnum;
import br.com.swconsultoria.cte.dom.enuns.ServicosEnum;
import br.com.swconsultoria.cte.exception.CteException;
import br.com.swconsultoria.cte.exception.CteValidacaoException;
import br.com.swconsultoria.cte.util.CancelamentoUtil;
import br.com.swconsultoria.cte.util.XmlCteUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Validação do conteúdo do detEvento no XSD do próprio evento, sem rede nem certificado.
 */
class EventosValidacaoTest {

    private static final String CHAVE = "52261112345678000195570010000001231000001234";

    private static String evento(String conteudoDetEvento) {
        return "<eventoCTe xmlns=\"http://www.portalfiscal.inf.br/cte\" versao=\"4.00\">"
                + "<infEvento Id=\"ID211110" + CHAVE + "001\">"
                + "<cOrgao>52</cOrgao><tpAmb>2</tpAmb><CNPJ>12345678000195</CNPJ>"
                + "<chCTe>" + CHAVE + "</chCTe><dhEvento>2026-11-28T10:00:00-03:00</dhEvento>"
                + "<tpEvento>211110</tpEvento><nSeqEvento>1</nSeqEvento>"
                + "<detEvento versaoEvento=\"4.00\">" + conteudoDetEvento + "</detEvento>"
                + "</infEvento></eventoCTe>";
    }

    private static final String APROPRIACAO_VALIDA = "<evApropriaCredPres>"
            + "<descEvento>Apropriacao Credito Presumido</descEvento>"
            + "<vBCCredPres>1000.00</vBCCredPres><cCredPres>01</cCredPres>"
            + "</evApropriaCredPres>";

    private static ConfiguracoesCte config() {
        ConfiguracoesCte config = new ConfiguracoesCte();
        config.setPastaSchemas("schemas");
        return config;
    }

    @Test
    @DisplayName("extrai o conteúdo do detEvento com a declaração do namespace do CT-e")
    void extraiConteudoDetEvento() throws CteException {
        String conteudo = Eventos.conteudoDetEvento(evento(APROPRIACAO_VALIDA));

        assertTrue(conteudo.startsWith("<evApropriaCredPres"), conteudo);
        assertTrue(conteudo.contains("xmlns=\"http://www.portalfiscal.inf.br/cte\""), conteudo);
        assertTrue(conteudo.contains("<cCredPres>01</cCredPres>"), conteudo);
    }

    @Test
    @DisplayName("evento 211110 completo passa na validação do evApropriaCredPres_v4.00.xsd")
    void detEventoValido() {
        assertDoesNotThrow(() ->
                Eventos.validaDetalheEvento(config(), evento(APROPRIACAO_VALIDA), ServicosEnum.APROPRIACAO_CREDITO_PRESUMIDO));
    }

    @Test
    @DisplayName("evento 211110 sem cCredPres é recusado pelo XSD do evento, que o envelope não confere")
    void detEventoInvalido() {
        String semCCredPres = APROPRIACAO_VALIDA.replace("<cCredPres>01</cCredPres>", "");

        CteValidacaoException erro = assertThrows(CteValidacaoException.class, () ->
                Eventos.validaDetalheEvento(config(), evento(semCCredPres), ServicosEnum.APROPRIACAO_CREDITO_PRESUMIDO));
        assertTrue(erro.getMessage().contains("cCredPres"), erro.getMessage());
    }

    @Test
    @DisplayName("cancelamento montado pela biblioteca passa no evCancCTe_v4.00.xsd; sem nProt, é recusado")
    void cancelamentoMontadoPelaBiblioteca() throws Exception {
        ConfiguracoesCte config = config();
        config.setEstado(EstadosEnum.GO);
        config.setAmbiente(AmbienteEnum.HOMOLOGACAO);
        Evento evento = new Evento();
        evento.setChave(CHAVE);
        evento.setCnpj("12345678000195");
        evento.setProtocolo("152260000000001");
        evento.setMotivo("Teste de cancelamento do CT-e");

        // mesma serialização do Cancelar.eventoCancelamento
        String xml = XmlCteUtil.objectToXml(CancelamentoUtil.montaCancelamento(evento, config))
                .replace(" xmlns:ns2=\"http://www.w3.org/2000/09/xmldsig#\"", "");
        assertDoesNotThrow(() -> Eventos.validaDetalheEvento(config, xml, ServicosEnum.CANCELAMENTO));

        String semProtocolo = xml.replace("<nProt>152260000000001</nProt>", "");
        assertNotEquals(xml, semProtocolo);
        assertThrows(CteValidacaoException.class,
                () -> Eventos.validaDetalheEvento(config, semProtocolo, ServicosEnum.CANCELAMENTO));
    }

    @Test
    @DisplayName("detEvento vazio é erro")
    void detEventoVazio() {
        assertThrows(CteException.class, () -> Eventos.conteudoDetEvento(evento("")));
    }

    @Test
    @DisplayName("o serviço genérico EVENTO não tem XSD de detalhe e não valida nada a mais")
    void servicoEventoNaoValidaDetalhe() {
        assertDoesNotThrow(() -> Eventos.validaDetalheEvento(config(), evento(""), ServicosEnum.EVENTO));
    }

    @Test
    @DisplayName("código do EPEC do CT-e é 110113")
    @SuppressWarnings("deprecation")
    void codigoEpec() {
        assertEquals("110113", EventosEnum.EPEC.getCodigo());
    }
}
