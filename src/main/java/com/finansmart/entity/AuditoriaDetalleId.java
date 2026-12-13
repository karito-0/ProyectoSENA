package com.finansmart.entity;

import java.io.Serializable;

public class AuditoriaDetalleId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long auditoriaId;
    private String clave;

    public AuditoriaDetalleId() {}
    public Long getAuditoriaId() { return auditoriaId; }
    public void setAuditoriaId(Long auditoriaId) { this.auditoriaId = auditoriaId; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof AuditoriaDetalleId that)) return false;
        return java.util.Objects.equals(auditoriaId, that.auditoriaId) && java.util.Objects.equals(clave, that.clave);
    }
    @Override public int hashCode() { return java.util.Objects.hash(auditoriaId, clave); }
}
