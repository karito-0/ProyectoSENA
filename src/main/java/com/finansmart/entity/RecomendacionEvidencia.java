package com.finansmart.entity;

import jakarta.persistence.*;
import com.finansmart.entity.RecomendacionEvidenciaId;

@Entity
@Table(name = "RECOMENDACION_EVIDENCIAS")
@IdClass(RecomendacionEvidenciaId.class)
public class RecomendacionEvidencia {
    @Id
    @Column(name = "recomendacion_id", nullable = false)
    private Long recomendacionId;

    @Id
    @Column(name = "orden", nullable = false)
    private Integer orden;

    @Column(name = "indicador_codigo", nullable = false, length = 64)
    private String indicadorCodigo;

    @Column(name = "tipo_valor", nullable = false, length = 32)
    private String tipoValor;

    @Column(name = "valor_escalar", nullable = false, columnDefinition = "TEXT")
    private String valorEscalar;

    @Column(name = "unidad", nullable = true, length = 32)
    private String unidad;

    @Column(name = "descripcion", nullable = true, length = 500)
    private String descripcion;

    public RecomendacionEvidencia() {}

    public Long getRecomendacionId() { return recomendacionId; }
    public void setRecomendacionId(Long recomendacionId) { this.recomendacionId = recomendacionId; }
    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }
    public String getIndicadorCodigo() { return indicadorCodigo; }
    public void setIndicadorCodigo(String indicadorCodigo) { this.indicadorCodigo = indicadorCodigo; }
    public String getTipoValor() { return tipoValor; }
    public void setTipoValor(String tipoValor) { this.tipoValor = tipoValor; }
    public String getValorEscalar() { return valorEscalar; }
    public void setValorEscalar(String valorEscalar) { this.valorEscalar = valorEscalar; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
