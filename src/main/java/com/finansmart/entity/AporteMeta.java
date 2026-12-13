package com.finansmart.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "APORTES_META")
public class AporteMeta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "meta_id", nullable = false)
    private Long metaId;

    @Column(name = "monto_cop", nullable = false, precision = 15, scale = 2)
    private BigDecimal montoCop;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "nota", nullable = true, length = 500)
    private String nota;

    public AporteMeta() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMetaId() { return metaId; }
    public void setMetaId(Long metaId) { this.metaId = metaId; }
    public BigDecimal getMontoCop() { return montoCop; }
    public void setMontoCop(BigDecimal montoCop) { this.montoCop = montoCop; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }
}
