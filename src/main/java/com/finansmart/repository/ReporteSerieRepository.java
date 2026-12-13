package com.finansmart.repository;

import com.finansmart.entity.ReporteSerie;
import com.finansmart.entity.ReporteSerieId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteSerieRepository extends JpaRepository<ReporteSerie, ReporteSerieId> {
}
