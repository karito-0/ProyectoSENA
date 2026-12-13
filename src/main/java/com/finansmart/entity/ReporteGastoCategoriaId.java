package com.finansmart.entity;

import java.io.Serializable;

public class ReporteGastoCategoriaId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long reporteId;
    private Long categoriaId;

    public ReporteGastoCategoriaId() {}
    public Long getReporteId() { return reporteId; }
    public void setReporteId(Long reporteId) { this.reporteId = reporteId; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ReporteGastoCategoriaId that)) return false;
        return java.util.Objects.equals(reporteId, that.reporteId) && java.util.Objects.equals(categoriaId, that.categoriaId);
    }
    @Override public int hashCode() { return java.util.Objects.hash(reporteId, categoriaId); }
}
