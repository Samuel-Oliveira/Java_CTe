package br.com.swconsultoria.cte.eventos;

import br.com.swconsultoria.cte.Assinar;
import br.com.swconsultoria.cte.Validar;
import br.com.swconsultoria.cte.dom.ConfiguracoesCte;
import br.com.swconsultoria.cte.dom.enuns.AssinaturaEnum;
import br.com.swconsultoria.cte.dom.enuns.ServicosEnum;
import br.com.swconsultoria.cte.exception.CteException;
import br.com.swconsultoria.cte.util.ObjetoCTeUtil;
import br.com.swconsultoria.cte.util.StubUtil;
import br.com.swconsultoria.cte.util.WebServiceCteUtil;
import br.com.swconsultoria.cte.wsdl.cte_recepcao_evento.CTeRecepcaoEventoV4Stub;
import lombok.extern.java.Log;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.util.AXIOMUtil;
import org.apache.axis2.transport.http.HTTPConstants;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.stream.XMLStreamException;
import java.io.StringReader;
import java.rmi.RemoteException;

@Log
public class Eventos {

    private static final String NAMESPACE_CTE = "http://www.portalfiscal.inf.br/cte";

    private Eventos() {}

    public static String enviarEvento(ConfiguracoesCte config, String xml, ServicosEnum tipoEvento, boolean valida)
            throws CteException {

        try {

            xml = Assinar.assinaCte(config, xml, AssinaturaEnum.EVENTO);

            log.info("[XML-ENVIO-" + tipoEvento + "]: " + xml);

            if (valida) {
                new Validar().validaXml(config, xml, ServicosEnum.EVENTO);
                validaDetalheEvento(config, xml, tipoEvento);
            }

            OMElement ome = AXIOMUtil.stringToOM(xml);

            return envio(config, tipoEvento, ome);
        } catch (RemoteException | XMLStreamException e) {
            throw new CteException(e);
        }

    }

    /**
     * O XSD do envelope (eventoCTe) aceita qualquer conteúdo em detEvento (xs:any com processContents="skip"),
     * então o conteúdo do evento (evCancCTe, evApropriaCredPres...) é validado à parte, no XSD do próprio evento.
     */
    static void validaDetalheEvento(ConfiguracoesCte config, String xml, ServicosEnum tipoEvento) throws CteException {
        if (ServicosEnum.EVENTO.equals(tipoEvento) || tipoEvento.getXsd().isEmpty()) {
            return;
        }
        new Validar().validaXml(config, conteudoDetEvento(xml), tipoEvento);
    }

    /** Primeiro elemento dentro de infEvento/detEvento, serializado com a própria declaração de namespace. */
    static String conteudoDetEvento(String xml) throws CteException {
        Document documento;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            documento = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        } catch (Exception e) {
            throw new CteException("Erro ao ler o XML do evento para validar o detEvento: " + e.getMessage(), e);
        }

        NodeList detEvento = documento.getElementsByTagNameNS(NAMESPACE_CTE, "detEvento");
        if (detEvento.getLength() > 0) {
            for (Node filho = detEvento.item(0).getFirstChild(); filho != null; filho = filho.getNextSibling()) {
                if (filho.getNodeType() == Node.ELEMENT_NODE) {
                    return ObjetoCTeUtil.elementToString((Element) filho);
                }
            }
        }
        throw new CteException("Evento sem conteúdo em infEvento/detEvento.");
    }

    private static String envio(ConfiguracoesCte config, ServicosEnum tipoEvento, OMElement ome) throws CteException, RemoteException {
        CTeRecepcaoEventoV4Stub.CteDadosMsg dadosMsg = new CTeRecepcaoEventoV4Stub.CteDadosMsg();
        dadosMsg.setExtraElement(ome);

        String url = WebServiceCteUtil.getUrl(config, tipoEvento);

        CTeRecepcaoEventoV4Stub stub = new CTeRecepcaoEventoV4Stub(url);
        StubUtil.configuraHttpClient(stub, config, url);
        // Timeout
        if (ObjetoCTeUtil.verifica(config.getTimeout()).isPresent()) {
            stub._getServiceClient().getOptions().setProperty(HTTPConstants.SO_TIMEOUT, config.getTimeout());
            stub._getServiceClient().getOptions().setProperty(HTTPConstants.CONNECTION_TIMEOUT, config.getTimeout());
        }
        CTeRecepcaoEventoV4Stub.CteRecepcaoEventoResult result = stub.cteRecepcaoEvento(dadosMsg);

        log.info("[XML-RETORNO-" + tipoEvento + "]: " + result.getExtraElement().toString());
        return result.getExtraElement().toString();
    }
}