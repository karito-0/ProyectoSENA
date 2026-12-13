package com.finansmart.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "PRESUPUESTOS")
public class Presupuesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "categoria_id", nullable = false)
    private Long categoriaId;

    @Column(name = "monto_limite_cop", nullable = false, precision = 15, scale = 2)
    private BigDecimal montoLimiteCop;

    @Column(name = "periodo_inicio", nullable = false)
    private LocalDate periodoInicio;

    @Column(name = "periodo_fin_exclusivo", nullable = false)
    private LocalDate periodoFinExclusivo;

    @Column(name = "periodo_granularidad", nullable = false, length = 32)
    private String periodoGranularidad;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    public Presupuesto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public BigDecimal getMontoLimiteCop() { return montoLimiteCop; }
    public void setMontoLimiteCop(BigDecimal montoLimiteCop) { this.montoLimiteCop = montoLimiteCop; }
    public LocalDate getPeriodoInicio() { return periodoInicio; }
    public void setPeriodoInicio(LocalDate periodoInicio) { this.periodoInicio = periodoInicio; }
    public LocalDate getPeriodoFinExclusivo() { return periodoFinExclusivo; }
    public void setPeriodoFinExclusivo(LocalDate periodoFinExclusivo) { this.periodoFinExclusivo = periodoFinExclusivo; }
    public String getPeriodoGranularidad() { return periodoGranularidad; }
    public void setPeriodoGranularidad(String periodoGranularidad) { this.periodoGranularidad = periodoGranularidad; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(LocalDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
