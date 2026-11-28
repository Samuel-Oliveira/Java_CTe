//
// Este arquivo foi gerado pela Arquitetura JavaTM para Implementação de Referência (JAXB) de Bind XML, v2.2.8-b130911.1802 
// Consulte <a href="http://java.sun.com/xml/jaxb">http://java.sun.com/xml/jaxb</a> 
// Todas as modificações neste arquivo serão perdidas após a recompilação do esquema de origem. 
// Gerado em: 2026.11.28 às 11:19:49 AM BRT 
//


package br.com.swconsultoria.cte.schema_400_eventos;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * Grupo de informações da Tributação da NFCom
 * 
 * <p>Classe Java de TTribNFCom complex type.
 * 
 * <p>O seguinte fragmento do esquema especifica o conteúdo esperado contido dentro desta classe.
 * 
 * <pre>
 * &lt;complexType name="TTribNFCom">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="CST" type="{http://www.portalfiscal.inf.br/cte}TCST"/>
 *         &lt;element name="cClassTrib" type="{http://www.portalfiscal.inf.br/cte}TcClassTrib"/>
 *         &lt;element name="indDoacao" type="{http://www.portalfiscal.inf.br/cte}TIndDoacao" minOccurs="0"/>
 *         &lt;element name="gIBSCBS" type="{http://www.portalfiscal.inf.br/cte}TCIBS" minOccurs="0"/>
 *         &lt;element name="gTribSN" type="{http://www.portalfiscal.inf.br/cte}TTribSN" minOccurs="0"/>
 *         &lt;element name="gEstornoCred" type="{http://www.portalfiscal.inf.br/cte}TEstornoCred" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TTribNFCom", propOrder = {
    "cst",
    "cClassTrib",
    "indDoacao",
    "gibscbs",
    "gTribSN",
    "gEstornoCred"
})
public class TTribNFCom {

    @XmlElement(name = "CST", required = true)
    protected String cst;
    @XmlElement(required = true)
    protected String cClassTrib;
    protected String indDoacao;
    @XmlElement(name = "gIBSCBS")
    protected TCIBS gibscbs;
    protected TTribSN gTribSN;
    protected TEstornoCred gEstornoCred;

    /**
     * Obtém o valor da propriedade cst.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCST() {
        return cst;
    }

    /**
     * Define o valor da propriedade cst.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCST(String value) {
        this.cst = value;
    }

    /**
     * Obtém o valor da propriedade cClassTrib.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCClassTrib() {
        return cClassTrib;
    }

    /**
     * Define o valor da propriedade cClassTrib.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCClassTrib(String value) {
        this.cClassTrib = value;
    }

    /**
     * Obtém o valor da propriedade indDoacao.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIndDoacao() {
        return indDoacao;
    }

    /**
     * Define o valor da propriedade indDoacao.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIndDoacao(String value) {
        this.indDoacao = value;
    }

    /**
     * Obtém o valor da propriedade gibscbs.
     * 
     * @return
     *     possible object is
     *     {@link TCIBS }
     *     
     */
    public TCIBS getGIBSCBS() {
        return gibscbs;
    }

    /**
     * Define o valor da propriedade gibscbs.
     * 
     * @param value
     *     allowed object is
     *     {@link TCIBS }
     *     
     */
    public void setGIBSCBS(TCIBS value) {
        this.gibscbs = value;
    }

    /**
     * Obtém o valor da propriedade gTribSN.
     * 
     * @return
     *     possible object is
     *     {@link TTribSN }
     *     
     */
    public TTribSN getGTribSN() {
        return gTribSN;
    }

    /**
     * Define o valor da propriedade gTribSN.
     * 
     * @param value
     *     allowed object is
     *     {@link TTribSN }
     *     
     */
    public void setGTribSN(TTribSN value) {
        this.gTribSN = value;
    }

    /**
     * Obtém o valor da propriedade gEstornoCred.
     * 
     * @return
     *     possible object is
     *     {@link TEstornoCred }
     *     
     */
    public TEstornoCred getGEstornoCred() {
        return gEstornoCred;
    }

    /**
     * Define o valor da propriedade gEstornoCred.
     * 
     * @param value
     *     allowed object is
     *     {@link TEstornoCred }
     *     
     */
    public void setGEstornoCred(TEstornoCred value) {
        this.gEstornoCred = value;
    }

}
