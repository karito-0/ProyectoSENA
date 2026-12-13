package com.finansmart.entity;

import jakarta.persistence.*;
import com.finansmart.entity.SesionContextoId;

@Entity
@Table(name = "SESION_CONTEXTO")
@IdClass(SesionContextoId.class)
public class SesionContexto {
    @Id
    @Column(name = "sesion_id", nullable = false)
    private Long sesionId;

    @Id
    @Column(name = "clave", nullable = false, length = 64)
    private String clave;

    @Column(name = "tipo_valor", nullable = false, length = 32)
    private String tipoValor;

    @Column(name = "valor_escalar", nullable = false, columnDefinition = "TEXT")
    private String valorEscalar;

    public SesionContexto() {}

    public Long getSesionId() { return sesionId; }
    public void setSesionId(Long sesionId) { this.sesionId = sesionId; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getTipoValor() { return tipoValor; }
    public void setTipoValor(String tipoValor) { this.tipoValor = tipoValor; }
    public String getValorEscalar() { return valorEscalar; }
    public void setValorEscalar(String valorEscalar) { this.valorEscalar = valorEscalar; }
}
