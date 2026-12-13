package com.finansmart.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "DOCUMENTOS_GENESIS")
public class DocumentoGenesis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "tipo_documento", nullable = false, length = 32)
    private String tipoDocumento;

    @Column(name = "version", nullable = false, length = 32)
    private String version;

    @Column(name = "uri_fuente", nullable = false, length = 2048)
    private String uriFuente;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    @Column(name = "estado", nullable = false, length = 32)
    private String estado;

    public DocumentoGenesis() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getUriFuente() { return uriFuente; }
    public void setUriFuente(String uriFuente) { this.uriFuente = uriFuente; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(LocalDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
