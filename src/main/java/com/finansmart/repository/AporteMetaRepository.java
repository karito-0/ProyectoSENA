package com.finansmart.repository;

import com.finansmart.entity.AporteMeta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AporteMetaRepository extends JpaRepository<AporteMeta, Long> {
    java.util.List<AporteMeta> findAllByMetaIdOrderByFechaDesc(Long metaId);
    java.util.Optional<AporteMeta> findTopByMetaIdOrderByIdDesc(Long metaId);
}
