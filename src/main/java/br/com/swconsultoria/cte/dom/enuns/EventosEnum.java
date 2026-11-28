package br.com.swconsultoria.cte.dom.enuns;

/**
 * @author Samuel Oliveira - samuk.exe@hotmail.com
 * Data: 02/03/2019 - 22:31
 */
public enum EventosEnum {

    CANCELAMENTO("110111"),
    CCE("110110"),
    EPEC("110140"),
    /** Apropriação de Crédito Presumido, enviado pelo tomador (NT 2026.004). */
    APROPRIACAO_CREDITO_PRESUMIDO("211110"),
    /** Tributação do Simples Nacional, gerado pela Administração Tributária (NT 2026.005). */
    TRIBUTACAO_SN("412140"),
    /** Cancelamento da Tributação do Simples Nacional, gerado pela Administração Tributária (NT 2026.005). */
    CANCELAMENTO_TRIBUTACAO_SN("412141");

    private final String codigo;

    EventosEnum(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
