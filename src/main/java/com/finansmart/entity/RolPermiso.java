package com.finansmart.entity;

import jakarta.persistence.*;
import com.finansmart.entity.RolPermisoId;

@Entity
@Table(name = "ROLES_PERMISOS")
@IdClass(RolPermisoId.class)
public class RolPermiso {
    @Id
    @Column(name = "rol_id", nullable = false)
    private Long rolId;

    @Id
    @Column(name = "permiso_codigo", nullable = false)
    private String permisoCodigo;

    public RolPermiso() {}

    public Long getRolId() { return rolId; }
    public void setRolId(Long rolId) { this.rolId = rolId; }
    public String getPermisoCodigo() { return permisoCodigo; }
    public void setPermisoCodigo(String permisoCodigo) { this.permisoCodigo = permisoCodigo; }
}
