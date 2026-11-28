//
// Este arquivo foi gerado pela Arquitetura JavaTM para Implementação de Referência (JAXB) de Bind XML, v2.2.8-b130911.1802 
// Consulte <a href="http://java.sun.com/xml/jaxb">http://java.sun.com/xml/jaxb</a> 
// Todas as modificações neste arquivo serão perdidas após a recompilação do esquema de origem. 
// Gerado em: 2026.11.28 às 11:19:49 AM BRT 
//


package br.com.swconsultoria.cte.schema_400_eventos;

import java.util.ArrayList;
import java.util.List;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java de anonymous complex type.
 * 
 * <p>O seguinte fragmento do esquema especifica o conteúdo esperado contido dentro desta classe.
 * 
 * <pre>
 * &lt;complexType>
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="descEvento">
 *           &lt;simpleType>
 *             &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *               &lt;whiteSpace value="preserve"/>
 *               &lt;enumeration value="Tributação do Simples Nacional"/>
 *               &lt;enumeration value="Tributacao do Simples Nacional"/>
 *             &lt;/restriction>
 *           &lt;/simpleType>
 *         &lt;/element>
 *         &lt;element name="nProt" type="{http://www.portalfiscal.inf.br/cte}TProt"/>
 *         &lt;element name="gTribItemSN" type="{http://www.portalfiscal.inf.br/cte}TTribItemSN" maxOccurs="990"/>
 *         &lt;element name="gTotalSN" type="{http://www.portalfiscal.inf.br/cte}TTotalSN"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "descEvento",
    "nProt",
    "gTribItemSN",
    "gTotalSN"
})
@XmlRootElement(name = "evTributacaoSN")
public class EvTributacaoSN {

    @XmlElement(required = true)
    protected String descEvento;
    @XmlElement(required = true)
    protected String nProt;
    @XmlElement(required = true)
    protected List<TTribItemSN> gTribItemSN;
    @XmlElement(required = true)
    protected TTotalSN gTotalSN;

    /**
     * Obtém o valor da propriedade descEvento.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDescEvento() {
        return descEvento;
    }

    /**
     * Define o valor da propriedade descEvento.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDescEvento(String value) {
        this.descEvento = value;
    }

    /**
     * Obtém o valor da propriedade nProt.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNProt() {
        return nProt;
    }

    /**
     * Define o valor da propriedade nProt.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNProt(String value) {
        this.nProt = value;
    }

    /**
     * Gets the value of the gTribItemSN property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the gTribItemSN property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getGTribItemSN().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link TTribItemSN }
     * 
     * 
     */
    public List<TTribItemSN> getGTribItemSN() {
        if (gTribItemSN == null) {
            gTribItemSN = new ArrayList<TTribItemSN>();
        }
        return this.gTribItemSN;
    }

    /**
     * Obtém o valor da propriedade gTotalSN.
     * 
     * @return
     *     possible object is
     *     {@link TTotalSN }
     *     
     */
    public TTotalSN getGTotalSN() {
        return gTotalSN;
    }

    /**
     * Define o valor da propriedade gTotalSN.
     * 
     * @param value
     *     allowed object is
     *     {@link TTotalSN }
     *     
     */
    public void setGTotalSN(TTotalSN value) {
        this.gTotalSN = value;
    }

}
