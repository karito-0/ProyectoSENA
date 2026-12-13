package com.finansmart.entity;

import java.io.Serializable;

public class DiagramaRequisitoId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long documentoId;
    private String requisitoCodigo;

    public DiagramaRequisitoId() {}
    public Long getDocumentoId() { return documentoId; }
    public void setDocumentoId(Long documentoId) { this.documentoId = documentoId; }
    public String getRequisitoCodigo() { return requisitoCodigo; }
    public void setRequisitoCodigo(String requisitoCodigo) { this.requisitoCodigo = requisitoCodigo; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof DiagramaRequisitoId that)) return false;
        return java.util.Objects.equals(documentoId, that.documentoId) && java.util.Objects.equals(requisitoCodigo, that.requisitoCodigo);
    }
    @Override public int hashCode() { return java.util.Objects.hash(documentoId, requisitoCodigo); }
}
