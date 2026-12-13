package com.finansmart.entity;

import java.io.Serializable;
import java.time.LocalDate;

public class ReporteSerieId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long reporteId;
    private String serieCodigo;
    private LocalDate puntoInicio;

    public ReporteSerieId() {}
    public Long getReporteId() { return reporteId; }
    public void setReporteId(Long reporteId) { this.reporteId = reporteId; }
    public String getSerieCodigo() { return serieCodigo; }
    public void setSerieCodigo(String serieCodigo) { this.serieCodigo = serieCodigo; }
    public LocalDate getPuntoInicio() { return puntoInicio; }
    public void setPuntoInicio(LocalDate puntoInicio) { this.puntoInicio = puntoInicio; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ReporteSerieId that)) return false;
        return java.util.Objects.equals(reporteId, that.reporteId) && java.util.Objects.equals(serieCodigo, that.serieCodigo) && java.util.Objects.equals(puntoInicio, that.puntoInicio);
    }
    @Override public int hashCode() { return java.util.Objects.hash(reporteId, serieCodigo, puntoInicio); }
}
