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
 *               &lt;enumeration value="Apropriação Credito Presumido"/>
 *               &lt;enumeration value="Apropriacao Credito Presumido"/>
 *             &lt;/restriction>
 *           &lt;/simpleType>
 *         &lt;/element>
 *         &lt;element name="vBCCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec_1302"/>
 *         &lt;element name="cCredPres">
 *           &lt;simpleType>
 *             &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *               &lt;whiteSpace value="preserve"/>
 *               &lt;pattern value="\d{2}"/>
 *             &lt;/restriction>
 *           &lt;/simpleType>
 *         &lt;/element>
 *         &lt;element name="gIBSCredPres" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="pCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec_0302_04RTC"/>
 *                   &lt;element name="vCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec1302RTC"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *         &lt;element name="gCBSCredPres" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="pCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec_0302_04RTC"/>
 *                   &lt;element name="vCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec1302RTC"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *         &lt;element name="xDecPag" minOccurs="0">
 *           &lt;simpleType>
 *             &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *               &lt;whiteSpace value="preserve"/>
 *               &lt;enumeration value="Declaro, para fins de apropriação do crédito presumido solicitado, relativo à operação registrada no documento fiscal eletrônico a que se refere este evento: I – já ter efetuado o pagamento integral do valor da prestação do serviço ao transportador, nos termos do art. 126, § 5º, II, da Lei Complementar nº 214, de 16 de janeiro de 2025; II – estar ciente de que a prestação de declaração falsa sujeita-me às penalidades administrativas e sanções penais previstas na legislação, sem prejuízo do estorno do crédito indevidamente apropriado com os acréscimos legais."/>
 *               &lt;enumeration value="Declaro, para fins de apropriacao do credito presumido solicitado, relativo a operacao registrada no documento fiscal eletronico a que se refere este evento: I – ja ter efetuado o pagamento integral do valor da prestacao do servico ao transportador, nos termos do art. 126, paragrafo 5o, II, da Lei Complementar no 214, de 16 de janeiro de 2025; II – estar ciente de que a prestacao de declaracao falsa sujeita-me as penalidades administrativas e sancoes penais previstas na legislacao, sem prejuizo do estorno do credito indevidamente apropriado com os acrescimos legais."/>
 *             &lt;/restriction>
 *           &lt;/simpleType>
 *         &lt;/element>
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
    "vbcCredPres",
    "cCredPres",
    "gibsCredPres",
    "gcbsCredPres",
    "xDecPag"
})
@XmlRootElement(name = "evApropriaCredPres")
public class EvApropriaCredPres {

    @XmlElement(required = true)
    protected String descEvento;
    @XmlElement(name = "vBCCredPres", required = true)
    protected String vbcCredPres;
    @XmlElement(required = true)
    protected String cCredPres;
    @XmlElement(name = "gIBSCredPres")
    protected EvApropriaCredPres.GIBSCredPres gibsCredPres;
    @XmlElement(name = "gCBSCredPres")
    protected EvApropriaCredPres.GCBSCredPres gcbsCredPres;
    protected String xDecPag;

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
     * Obtém o valor da propriedade vbcCredPres.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getVBCCredPres() {
        return vbcCredPres;
    }

    /**
     * Define o valor da propriedade vbcCredPres.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setVBCCredPres(String value) {
        this.vbcCredPres = value;
    }

    /**
     * Obtém o valor da propriedade cCredPres.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCCredPres() {
        return cCredPres;
    }

    /**
     * Define o valor da propriedade cCredPres.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCCredPres(String value) {
        this.cCredPres = value;
    }

    /**
     * Obtém o valor da propriedade gibsCredPres.
     * 
     * @return
     *     possible object is
     *     {@link EvApropriaCredPres.GIBSCredPres }
     *     
     */
    public EvApropriaCredPres.GIBSCredPres getGIBSCredPres() {
        return gibsCredPres;
    }

    /**
     * Define o valor da propriedade gibsCredPres.
     * 
     * @param value
     *     allowed object is
     *     {@link EvApropriaCredPres.GIBSCredPres }
     *     
     */
    public void setGIBSCredPres(EvApropriaCredPres.GIBSCredPres value) {
        this.gibsCredPres = value;
    }

    /**
     * Obtém o valor da propriedade gcbsCredPres.
     * 
     * @return
     *     possible object is
     *     {@link EvApropriaCredPres.GCBSCredPres }
     *     
     */
    public EvApropriaCredPres.GCBSCredPres getGCBSCredPres() {
        return gcbsCredPres;
    }

    /**
     * Define o valor da propriedade gcbsCredPres.
     * 
     * @param value
     *     allowed object is
     *     {@link EvApropriaCredPres.GCBSCredPres }
     *     
     */
    public void setGCBSCredPres(EvApropriaCredPres.GCBSCredPres value) {
        this.gcbsCredPres = value;
    }

    /**
     * Obtém o valor da propriedade xDecPag.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getXDecPag() {
        return xDecPag;
    }

    /**
     * Define o valor da propriedade xDecPag.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setXDecPag(String value) {
        this.xDecPag = value;
    }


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
     *         &lt;element name="pCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec_0302_04RTC"/>
     *         &lt;element name="vCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec1302RTC"/>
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
        "pCredPres",
        "vCredPres"
    })
    public static class GCBSCredPres {

        @XmlElement(required = true)
        protected String pCredPres;
        @XmlElement(required = true)
        protected String vCredPres;

        /**
         * Obtém o valor da propriedade pCredPres.
         * 
         * @return
         *     possible object is
         *     {@link String }
         *     
         */
        public String getPCredPres() {
            return pCredPres;
        }

        /**
         * Define o valor da propriedade pCredPres.
         * 
         * @param value
         *     allowed object is
         *     {@link String }
         *     
         */
        public void setPCredPres(String value) {
            this.pCredPres = value;
        }

        /**
         * Obtém o valor da propriedade vCredPres.
         * 
         * @return
         *     possible object is
         *     {@link String }
         *     
         */
        public String getVCredPres() {
            return vCredPres;
        }

        /**
         * Define o valor da propriedade vCredPres.
         * 
         * @param value
         *     allowed object is
         *     {@link String }
         *     
         */
        public void setVCredPres(String value) {
            this.vCredPres = value;
        }

    }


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
     *         &lt;element name="pCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec_0302_04RTC"/>
     *         &lt;element name="vCredPres" type="{http://www.portalfiscal.inf.br/cte}TDec1302RTC"/>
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
        "pCredPres",
        "vCredPres"
    })
    public static class GIBSCredPres {

        @XmlElement(required = true)
        protected String pCredPres;
        @XmlElement(required = true)
        protected String vCredPres;

        /**
         * Obtém o valor da propriedade pCredPres.
         * 
         * @return
         *     possible object is
         *     {@link String }
         *     
         */
        public String getPCredPres() {
            return pCredPres;
        }

        /**
         * Define o valor da propriedade pCredPres.
         * 
         * @param value
         *     allowed object is
         *     {@link String }
         *     
         */
        public void setPCredPres(String value) {
            this.pCredPres = value;
        }

        /**
         * Obtém o valor da propriedade vCredPres.
         * 
         * @return
         *     possible object is
         *     {@link String }
         *     
         */
        public String getVCredPres() {
            return vCredPres;
        }

        /**
         * Define o valor da propriedade vCredPres.
         * 
         * @param value
         *     allowed object is
         *     {@link String }
         *     
         */
        public void setVCredPres(String value) {
            this.vCredPres = value;
        }

    }

}
