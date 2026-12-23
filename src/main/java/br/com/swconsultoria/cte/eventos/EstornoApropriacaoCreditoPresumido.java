package br.com.swconsultoria.cte.eventos;

import br.com.swconsultoria.cte.dom.ConfiguracoesCte;
import br.com.swconsultoria.cte.dom.enuns.ServicosEnum;
import br.com.swconsultoria.cte.exception.CteException;
import br.com.swconsultoria.cte.schema_400_eventos.TEvento;
import br.com.swconsultoria.cte.schema_400_eventos.TRetEvento;
import br.com.swconsultoria.cte.util.XmlCteUtil;

import javax.xml.bind.JAXBException;

/**
 * Evento de Estorno da Apropriação de Crédito Presumido (211111), da NT 2026.004 v1.02.
 * Enviado pelo tomador do serviço, autorizado só na SVRS.
 */
public class EstornoApropriacaoCreditoPresumido {

    EstornoApropriacaoCreditoPresumido() {}

    public static TRetEvento eventoEstornoApropriacaoCreditoPresumido(ConfiguracoesCte config, TEvento enviEvento, boolean valida) throws CteException {

        try {

            String xml = XmlCteUtil.objectToXml(enviEvento)
                    .replace(" xmlns:ns2=\"http://www.w3.org/2000/09/xmldsig#\"", "")
                    .replace("<evento v", "<evento xmlns=\"http://www.portalfiscal.inf.br/cte\" v");

            xml = Eventos.enviarEvento(config, xml, ServicosEnum.ESTORNO_APROPRIACAO_CREDITO_PRESUMIDO, valida);

            return XmlCteUtil.xmlToObject(xml, TRetEvento.class);

        } catch (JAXBException e) {
            throw new CteException(e);
        }

    }

}
