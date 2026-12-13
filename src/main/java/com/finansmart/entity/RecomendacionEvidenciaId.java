package com.finansmart.entity;

import java.io.Serializable;

public class RecomendacionEvidenciaId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long recomendacionId;
    private Integer orden;

    public RecomendacionEvidenciaId() {}
    public Long getRecomendacionId() { return recomendacionId; }
    public void setRecomendacionId(Long recomendacionId) { this.recomendacionId = recomendacionId; }
    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof RecomendacionEvidenciaId that)) return false;
        return java.util.Objects.equals(recomendacionId, that.recomendacionId) && java.util.Objects.equals(orden, that.orden);
    }
    @Override public int hashCode() { return java.util.Objects.hash(recomendacionId, orden); }
}
