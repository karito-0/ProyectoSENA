package com.finansmart.repository;

import com.finansmart.entity.RolPermiso;
import com.finansmart.entity.RolPermisoId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolPermisoRepository extends JpaRepository<RolPermiso, RolPermisoId> {
}
