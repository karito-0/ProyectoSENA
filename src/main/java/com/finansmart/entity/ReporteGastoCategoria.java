package com.finansmart.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import com.finansmart.entity.ReporteGastoCategoriaId;

@Entity
@Table(name = "REPORTE_GASTOS_CATEGORIA")
@IdClass(ReporteGastoCategoriaId.class)
public class ReporteGastoCategoria {
    @Id
    @Column(name = "reporte_id", nullable = false)
    private Long reporteId;

    @Id
    @Column(name = "categoria_id", nullable = false)
    private Long categoriaId;

    @Column(name = "gasto_cop", nullable = false, precision = 15, scale = 2)
    private BigDecimal gastoCop;

    public ReporteGastoCategoria() {}

    public Long getReporteId() { return reporteId; }
    public void setReporteId(Long reporteId) { this.reporteId = reporteId; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public BigDecimal getGastoCop() { return gastoCop; }
    public void setGastoCop(BigDecimal gastoCop) { this.gastoCop = gastoCop; }
}
