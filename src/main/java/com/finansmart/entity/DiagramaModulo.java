package com.finansmart.entity;

import jakarta.persistence.*;
import com.finansmart.entity.DiagramaModuloId;

@Entity
@Table(name = "DIAGRAMA_MODULOS")
@IdClass(DiagramaModuloId.class)
public class DiagramaModulo {
    @Id
    @Column(name = "documento_id", nullable = false)
    private Long documentoId;

    @Id
    @Column(name = "modulo", nullable = false, length = 32)
    private String modulo;

    public DiagramaModulo() {}

    public Long getDocumentoId() { return documentoId; }
    public void setDocumentoId(Long documentoId) { this.documentoId = documentoId; }
    public String getModulo() { return modulo; }
    public void setModulo(String modulo) { this.modulo = modulo; }
}
