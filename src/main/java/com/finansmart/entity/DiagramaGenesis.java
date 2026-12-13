package com.finansmart.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "DIAGRAMAS_GENESIS")
public class DiagramaGenesis {
    @Id
    @Column(name = "documento_id", nullable = false)
    private Long documentoId;

    @Column(name = "tipo_diagrama", nullable = false, length = 32)
    private String tipoDiagrama;

    @Column(name = "formato_fuente", nullable = false, length = 16)
    private String formatoFuente;

    @Column(name = "uri_fuente_editable", nullable = false, length = 2048)
    private String uriFuenteEditable;

    @Column(name = "uri_render", nullable = true, length = 2048)
    private String uriRender;

    public DiagramaGenesis() {}

    public Long getDocumentoId() { return documentoId; }
    public void setDocumentoId(Long documentoId) { this.documentoId = documentoId; }
    public String getTipoDiagrama() { return tipoDiagrama; }
    public void setTipoDiagrama(String tipoDiagrama) { this.tipoDiagrama = tipoDiagrama; }
    public String getFormatoFuente() { return formatoFuente; }
    public void setFormatoFuente(String formatoFuente) { this.formatoFuente = formatoFuente; }
    public String getUriFuenteEditable() { return uriFuenteEditable; }
    public void setUriFuenteEditable(String uriFuenteEditable) { this.uriFuenteEditable = uriFuenteEditable; }
    public String getUriRender() { return uriRender; }
    public void setUriRender(String uriRender) { this.uriRender = uriRender; }
}
