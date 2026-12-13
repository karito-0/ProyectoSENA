package com.finansmart.entity;

import java.io.Serializable;

public class SesionContextoId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long sesionId;
    private String clave;

    public SesionContextoId() {}
    public Long getSesionId() { return sesionId; }
    public void setSesionId(Long sesionId) { this.sesionId = sesionId; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof SesionContextoId that)) return false;
        return java.util.Objects.equals(sesionId, that.sesionId) && java.util.Objects.equals(clave, that.clave);
    }
    @Override public int hashCode() { return java.util.Objects.hash(sesionId, clave); }
}
