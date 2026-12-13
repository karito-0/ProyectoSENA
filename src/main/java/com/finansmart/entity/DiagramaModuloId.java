package com.finansmart.entity;

import java.io.Serializable;

public class DiagramaModuloId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long documentoId;
    private String modulo;

    public DiagramaModuloId() {}
    public Long getDocumentoId() { return documentoId; }
    public void setDocumentoId(Long documentoId) { this.documentoId = documentoId; }
    public String getModulo() { return modulo; }
    public void setModulo(String modulo) { this.modulo = modulo; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof DiagramaModuloId that)) return false;
        return java.util.Objects.equals(documentoId, that.documentoId) && java.util.Objects.equals(modulo, that.modulo);
    }
    @Override public int hashCode() { return java.util.Objects.hash(documentoId, modulo); }
}
