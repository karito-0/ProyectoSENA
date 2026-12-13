package com.finansmart.entity;

import jakarta.persistence.*;
import com.finansmart.entity.AuditoriaDetalleId;

@Entity
@Table(name = "AUDITORIA_DETALLES")
@IdClass(AuditoriaDetalleId.class)
public class AuditoriaDetalle {
    @Id
    @Column(name = "auditoria_id", nullable = false)
    private Long auditoriaId;

    @Id
    @Column(name = "clave", nullable = false, length = 64)
    private String clave;

    @Column(name = "tipo_valor", nullable = false, length = 32)
    private String tipoValor;

    @Column(name = "valor_escalar", nullable = false, columnDefinition = "TEXT")
    private String valorEscalar;

    public AuditoriaDetalle() {}

    public Long getAuditoriaId() { return auditoriaId; }
    public void setAuditoriaId(Long auditoriaId) { this.auditoriaId = auditoriaId; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getTipoValor() { return tipoValor; }
    public void setTipoValor(String tipoValor) { this.tipoValor = tipoValor; }
    public String getValorEscalar() { return valorEscalar; }
    public void setValorEscalar(String valorEscalar) { this.valorEscalar = valorEscalar; }
}
