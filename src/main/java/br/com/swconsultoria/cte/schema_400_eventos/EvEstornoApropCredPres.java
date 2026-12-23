//
// Este arquivo foi gerado pela Arquitetura JavaTM para Implementação de Referência (JAXB) de Bind XML, v2.2.8-b130911.1802 
// Consulte <a href="http://java.sun.com/xml/jaxb">http://java.sun.com/xml/jaxb</a> 
// Todas as modificações neste arquivo serão perdidas após a recompilação do esquema de origem. 
// Gerado em: 2026.12.22 às 09:21:13 PM BRT 
//


package br.com.swconsultoria.cte.schema_400_eventos;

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
 *               &lt;enumeration value="Estorno da Apropriação do Crédito Presumido"/>
 *               &lt;enumeration value="Estorno da Apropriacao do Credito Presumido"/>
 *             &lt;/restriction>
 *           &lt;/simpleType>
 *         &lt;/element>
 *         &lt;element name="nProt" type="{http://www.portalfiscal.inf.br/cte}TProt"/>
 *         &lt;element name="nProtApropCredPres" type="{http://www.portalfiscal.inf.br/cte}TProt"/>
 *         &lt;element name="idEvento">
 *           &lt;simpleType>
 *             &lt;restriction base="{http://www.portalfiscal.inf.br/cte}TString">
 *               &lt;pattern value="[0-9]{12}[A-Z0-9]{12}[0-9]{29}"/>
 *             &lt;/restriction>
 *           &lt;/simpleType>
 *         &lt;/element>
 *         &lt;element name="vCredPresIBS" type="{http://www.portalfiscal.inf.br/cte}TDec_1302"/>
 *         &lt;element name="vCredPresCBS" type="{http://www.portalfiscal.inf.br/cte}TDec_1302"/>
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
    "nProtApropCredPres",
    "idEvento",
    "vCredPresIBS",
    "vCredPresCBS"
})
@XmlRootElement(name = "evEstornoApropCredPres")
public class EvEstornoApropCredPres {

    @XmlElement(required = true)
    protected String descEvento;
    @XmlElement(required = true)
    protected String nProt;
    @XmlElement(required = true)
    protected String nProtApropCredPres;
    @XmlElement(required = true)
    protected String idEvento;
    @XmlElement(required = true)
    protected String vCredPresIBS;
    @XmlElement(required = true)
    protected String vCredPresCBS;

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
     * Obtém o valor da propriedade nProtApropCredPres.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNProtApropCredPres() {
        return nProtApropCredPres;
    }

    /**
     * Define o valor da propriedade nProtApropCredPres.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNProtApropCredPres(String value) {
        this.nProtApropCredPres = value;
    }

    /**
     * Obtém o valor da propriedade idEvento.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdEvento() {
        return idEvento;
    }

    /**
     * Define o valor da propriedade idEvento.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdEvento(String value) {
        this.idEvento = value;
    }

    /**
     * Obtém o valor da propriedade vCredPresIBS.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVCredPresIBS() {
        return vCredPresIBS;
    }

    /**
     * Define o valor da propriedade vCredPresIBS.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVCredPresIBS(String value) {
        this.vCredPresIBS = value;
    }

    /**
     * Obtém o valor da propriedade vCredPresCBS.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVCredPresCBS() {
        return vCredPresCBS;
    }

    /**
     * Define o valor da propriedade vCredPresCBS.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVCredPresCBS(String value) {
        this.vCredPresCBS = value;
    }

}
