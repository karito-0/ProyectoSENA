package com.finansmart.entity;

import java.io.Serializable;

public class RolPermisoId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long rolId;
    private String permisoCodigo;

    public RolPermisoId() {}
    public Long getRolId() { return rolId; }
    public void setRolId(Long rolId) { this.rolId = rolId; }
    public String getPermisoCodigo() { return permisoCodigo; }
    public void setPermisoCodigo(String permisoCodigo) { this.permisoCodigo = permisoCodigo; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof RolPermisoId that)) return false;
        return java.util.Objects.equals(rolId, that.rolId) && java.util.Objects.equals(permisoCodigo, that.permisoCodigo);
    }
    @Override public int hashCode() { return java.util.Objects.hash(rolId, permisoCodigo); }
}
