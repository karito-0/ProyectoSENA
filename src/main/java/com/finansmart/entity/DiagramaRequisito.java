package com.finansmart.entity;

import jakarta.persistence.*;
import com.finansmart.entity.DiagramaRequisitoId;

@Entity
@Table(name = "DIAGRAMA_REQUISITOS")
@IdClass(DiagramaRequisitoId.class)
public class DiagramaRequisito {
    @Id
    @Column(name = "documento_id", nullable = false)
    private Long documentoId;

    @Id
    @Column(name = "requisito_codigo", nullable = false, length = 32)
    private String requisitoCodigo;

    public DiagramaRequisito() {}

    public Long getDocumentoId() { return documentoId; }
    public void setDocumentoId(Long documentoId) { this.documentoId = documentoId; }
    public String getRequisitoCodigo() { return requisitoCodigo; }
    public void setRequisitoCodigo(String requisitoCodigo) { this.requisitoCodigo = requisitoCodigo; }
}
