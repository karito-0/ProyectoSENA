package com.finansmart.repository;

import com.finansmart.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Long> {
    java.util.Optional<Rol> findByNombreIgnoreCaseAndActivoTrue(String nombre);
}
