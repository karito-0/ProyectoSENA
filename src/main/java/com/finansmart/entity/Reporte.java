package com.finansmart.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "REPORTES")
public class Reporte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "periodo_inicio", nullable = false)
    private LocalDate periodoInicio;

    @Column(name = "periodo_fin_exclusivo", nullable = false)
    private LocalDate periodoFinExclusivo;

    @Column(name = "periodo_granularidad", nullable = false, length = 32)
    private String periodoGranularidad;

    @Column(name = "generado_en", nullable = false)
    private LocalDateTime generadoEn;

    @Column(name = "ingresos_cop", nullable = false, precision = 15, scale = 2)
    private BigDecimal ingresosCop;

    @Column(name = "gastos_cop", nullable = false, precision = 15, scale = 2)
    private BigDecimal gastosCop;

    @Column(name = "balance_cop", nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceCop;

    @Column(name = "tasa_ahorro", nullable = true, precision = 9, scale = 4)
    private BigDecimal tasaAhorro;

    public Reporte() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public LocalDate getPeriodoInicio() { return periodoInicio; }
    public void setPeriodoInicio(LocalDate periodoInicio) { this.periodoInicio = periodoInicio; }
    public LocalDate getPeriodoFinExclusivo() { return periodoFinExclusivo; }
    public void setPeriodoFinExclusivo(LocalDate periodoFinExclusivo) { this.periodoFinExclusivo = periodoFinExclusivo; }
    public String getPeriodoGranularidad() { return periodoGranularidad; }
    public void setPeriodoGranularidad(String periodoGranularidad) { this.periodoGranularidad = periodoGranularidad; }
    public LocalDateTime getGeneradoEn() { return generadoEn; }
    public void setGeneradoEn(LocalDateTime generadoEn) { this.generadoEn = generadoEn; }
    public BigDecimal getIngresosCop() { return ingresosCop; }
    public void setIngresosCop(BigDecimal ingresosCop) { this.ingresosCop = ingresosCop; }
    public BigDecimal getGastosCop() { return gastosCop; }
    public void setGastosCop(BigDecimal gastosCop) { this.gastosCop = gastosCop; }
    public BigDecimal getBalanceCop() { return balanceCop; }
    public void setBalanceCop(BigDecimal balanceCop) { this.balanceCop = balanceCop; }
    public BigDecimal getTasaAhorro() { return tasaAhorro; }
    public void setTasaAhorro(BigDecimal tasaAhorro) { this.tasaAhorro = tasaAhorro; }
}
