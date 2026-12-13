package com.finansmart.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "PERMISOS")
public class Permiso {
    @Id
    @Column(name = "codigo", nullable = false, length = 64)
    private String codigo;

    @Column(name = "descripcion", nullable = false, length = 255)
    private String descripcion;

    public Permiso() {}

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
