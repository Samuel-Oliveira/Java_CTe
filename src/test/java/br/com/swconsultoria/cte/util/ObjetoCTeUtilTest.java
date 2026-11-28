package br.com.swconsultoria.cte.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ObjetoCTeUtilTest {

    @ParameterizedTest(name = "tpEmis {0}: sign = {1}")
    @CsvSource({"1,false", "2,true", "3,false", "4,true", "7,false", "8,false"})
    @DisplayName("QR Code leva sign na Contingência Offline (2) e no EPEC (4), regras G215/G217")
    void exigeAssinaturaQrCode(char tpEmis, boolean esperado) {
        // tpEmis é a posição 35 da chave (índice 34)
        String chave = "5226111234567800019557001000000123" + tpEmis + "000001234";
        assertEquals(44, chave.length());
        assertEquals(esperado, ObjetoCTeUtil.exigeAssinaturaQrCode(chave));
    }
}
