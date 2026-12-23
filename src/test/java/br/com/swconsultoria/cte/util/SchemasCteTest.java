package br.com.swconsultoria.cte.util;

import br.com.swconsultoria.cte.schema_400.Duto;
import br.com.swconsultoria.cte.schema_400.TCTeSimp;
import br.com.swconsultoria.cte.schema_400.TTribCTe;
import br.com.swconsultoria.cte.schema_400.TTribSN;
import br.com.swconsultoria.cte.schema_400_eventos.EvApropriaCredPres;
import br.com.swconsultoria.cte.schema_400_eventos.EvCancTribSN;
import br.com.swconsultoria.cte.schema_400_eventos.EvEstornoApropCredPres;
import br.com.swconsultoria.cte.schema_400_eventos.EvTribSN;
import br.com.swconsultoria.cte.schema_400_eventos.TTotalSN;
import br.com.swconsultoria.cte.schema_400_eventos.TTribItemSN;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import javax.xml.XMLConstants;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.File;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Confere a pasta schemas/ (NT 2026.005 RTC SN v1.01) e as classes JAXB geradas a partir dela,
 * sem rede nem certificado.
 */
class SchemasCteTest {

    private static final File PASTA_SCHEMAS = new File("schemas");

    static Stream<String> xsds() {
        String[] nomes = PASTA_SCHEMAS.list((dir, nome) -> nome.endsWith(".xsd"));
        assertNotNull(nomes, "pasta schemas/ nao encontrada");
        return Arrays.stream(nomes).sorted();
    }

    @ParameterizedTest
    @MethodSource("xsds")
    @DisplayName("todo XSD da pasta schemas/ compila")
    void xsdCompila(String xsd) {
        assertDoesNotThrow(() -> schema(xsd));
    }

    @Test
    @DisplayName("evento 211110 gerado pelo JAXB valida no evApropriaCredPres_v4.00.xsd")
    void eventoApropriacaoCreditoPresumidoValida() throws Exception {
        EvApropriaCredPres ev = new EvApropriaCredPres();
        ev.setDescEvento("Apropriacao Credito Presumido");
        ev.setVBCCredPres("1000.00");
        ev.setCCredPres("01");
        EvApropriaCredPres.GIBSCredPres ibs = new EvApropriaCredPres.GIBSCredPres();
        ibs.setPCredPres("1.0000");
        ibs.setVCredPres("10.00");
        ev.setGIBSCredPres(ibs);
        EvApropriaCredPres.GCBSCredPres cbs = new EvApropriaCredPres.GCBSCredPres();
        cbs.setPCredPres("2.0000");
        cbs.setVCredPres("20.00");
        ev.setGCBSCredPres(cbs);

        String xml = marshal(ev);

        assertDoesNotThrow(() -> schema("evApropriaCredPres_v4.00.xsd").newValidator()
                .validate(new StreamSource(new StringReader(xml))));
    }

    @Test
    @DisplayName("evento 211111 gerado pelo JAXB valida no evEstornoApropCredPres_v4.00.xsd")
    void eventoEstornoApropriacaoCreditoPresumidoValida() throws Exception {
        EvEstornoApropCredPres ev = new EvEstornoApropCredPres();
        ev.setDescEvento("Estorno da Apropriacao do Credito Presumido");
        ev.setNProt("143260000000001");
        ev.setNProtApropCredPres("143260000000002");
        ev.setIdEvento("52261212345678000195570010000001231000001234" + "211110" + "001");
        ev.setVCredPresIBS("10.00");
        ev.setVCredPresCBS("20.00");

        String xml = marshal(ev);

        assertDoesNotThrow(() -> schema("evEstornoApropCredPres_v4.00.xsd").newValidator()
                .validate(new StreamSource(new StringReader(xml))));
    }

    @Test
    @DisplayName("evento 412140 usa a raiz evTribSN (NT 2026.005 v1.01), valida no XSD e faz ida e volta pelo JAXB")
    void eventoTributacaoSnIdaVolta() throws Exception {
        EvTribSN ev = new EvTribSN();
        ev.setDescEvento("Tributacao do Simples Nacional");
        ev.setNProt("135260000000001");
        TTribItemSN item = new TTribItemSN();
        item.setNItem("1");
        item.setVRBSNItem("100.00");
        item.setTpRBSN("1");
        ev.getGTribItemSN().add(item);
        TTotalSN total = new TTotalSN();
        total.setVRBSNTot("100.00");
        ev.setGTotalSN(total);

        String xml = marshal(ev);
        assertTrue(xml.contains("<evTribSN"), xml);
        schema("evTributacaoSN_v1.00.xsd").newValidator().validate(new StreamSource(new StringReader(xml)));

        assertEquals("100.00", XmlCteUtil.xmlToObject(xml, EvTribSN.class).getGTotalSN().getVRBSNTot());
    }

    @Test
    @DisplayName("modal dutoviario com dRefPgto valida no XSD (NT 2026.004 v1.02)")
    void dutoviarioComDataReferenciaPagamento() throws Exception {
        Duto duto = new Duto();
        duto.setVTar("1.000000");
        duto.setDIni("2026-12-01");
        duto.setDFim("2026-12-31");
        duto.setDRefPgto("2026-12-31");

        String xml = marshal(duto);

        assertDoesNotThrow(() -> schema("cteModalDutoviario_v4.00.xsd").newValidator()
                .validate(new StreamSource(new StringReader(xml))));
    }

    @Test
    @DisplayName("evento 412141 faz ida e volta pelo JAXB e valida no XSD")
    void eventoCancelamentoTributacaoSnIdaVolta() throws Exception {
        EvCancTribSN ev = new EvCancTribSN();
        ev.setDescEvento("Cancelamento da Tributacao do Simples Nacional");
        ev.setNProt("135260000000001");
        ev.setNProtEvTribSN("135260000000002");

        String xml = marshal(ev);
        schema("evCancTributacaoSN_v1.00.xsd").newValidator().validate(new StreamSource(new StringReader(xml)));

        EvCancTribSN lido = XmlCteUtil.xmlToObject(xml, EvCancTribSN.class);
        assertEquals("135260000000002", lido.getNProtEvTribSN());
    }

    @Test
    @DisplayName("CT-e Simplificado: IBSCBS por item (det), totais e regime do emitente (NT 2026.004 e 2026.005)")
    void cteSimplificadoNovaEstrutura() {
        TCTeSimp.InfCte.Det det = new TCTeSimp.InfCte.Det();
        det.setVPrestLiq("90.00");
        TTribCTe trib = new TTribCTe();
        TTribSN sn = new TTribSN();
        TTribSN.GCBSSN cbsSn = new TTribSN.GCBSSN();
        cbsSn.setPCBSSN("1.0000");
        cbsSn.setVCBSSN("0.90");
        sn.setGCBSSN(cbsSn);
        trib.setGTribSN(sn);
        det.setIBSCBS(trib);

        TCTeSimp.InfCte.Total total = new TCTeSimp.InfCte.Total();
        total.setVTPrestLiq("90.00");

        TCTeSimp.InfCte.Emit emit = new TCTeSimp.InfCte.Emit();
        emit.setTpRegimeIBSCBS("1");

        assertEquals("0.90", det.getIBSCBS().getGTribSN().getGCBSSN().getVCBSSN());
        assertEquals("90.00", total.getVTPrestLiq());
        assertEquals("1", emit.getTpRegimeIBSCBS());
    }

    private static Schema schema(String xsd) throws Exception {
        return SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(new File(PASTA_SCHEMAS, xsd));
    }

    private static String marshal(Object objeto) throws Exception {
        Marshaller marshaller = JAXBContext.newInstance(objeto.getClass()).createMarshaller();
        StringWriter sw = new StringWriter();
        marshaller.marshal(objeto, sw);
        return sw.toString();
    }
}
