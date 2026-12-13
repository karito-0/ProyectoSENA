package com.finansmart.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import com.finansmart.entity.ReporteSerieId;

@Entity
@Table(name = "REPORTE_SERIES")
@IdClass(ReporteSerieId.class)
public class ReporteSerie {
    @Id
    @Column(name = "reporte_id", nullable = false)
    private Long reporteId;

    @Id
    @Column(name = "serie_codigo", nullable = false, length = 64)
    private String serieCodigo;

    @Id
    @Column(name = "punto_inicio", nullable = false)
    private LocalDate puntoInicio;

    @Column(name = "punto_fin_exclusivo", nullable = false)
    private LocalDate puntoFinExclusivo;

    @Column(name = "valor", precision = 18, scale = 4, nullable = false)
    private BigDecimal valor;

    public ReporteSerie() {}

    public Long getReporteId() { return reporteId; }
    public void setReporteId(Long reporteId) { this.reporteId = reporteId; }
    public String getSerieCodigo() { return serieCodigo; }
    public void setSerieCodigo(String serieCodigo) { this.serieCodigo = serieCodigo; }
    public LocalDate getPuntoInicio() { return puntoInicio; }
    public void setPuntoInicio(LocalDate puntoInicio) { this.puntoInicio = puntoInicio; }
    public LocalDate getPuntoFinExclusivo() { return puntoFinExclusivo; }
    public void setPuntoFinExclusivo(LocalDate puntoFinExclusivo) { this.puntoFinExclusivo = puntoFinExclusivo; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
}
