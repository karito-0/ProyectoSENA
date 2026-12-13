package com.finansmart.repository;

import com.finansmart.entity.DocumentoGenesis;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentoGenesisRepository extends JpaRepository<DocumentoGenesis, Long> {
    java.util.List<DocumentoGenesis> findAllByEstadoIgnoreCaseOrderByTipoDocumentoAscTituloAsc(String estado);
}
