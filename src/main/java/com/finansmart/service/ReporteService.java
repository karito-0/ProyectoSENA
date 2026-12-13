package com.finansmart.service;

import com.finansmart.entity.Movimiento;
import com.finansmart.entity.Reporte;
import com.finansmart.entity.ReporteGastoCategoria;
import com.finansmart.entity.ReporteGastoCategoriaId;
import com.finansmart.entity.ReporteSerie;
import com.finansmart.entity.ReporteSerieId;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.MovimientoRepository;
import com.finansmart.repository.ReporteRepository;
import com.finansmart.repository.ReporteGastoCategoriaRepository;
import com.finansmart.repository.ReporteSerieRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {
    private final MovimientoRepository movimientos;private final ReporteRepository reportes;private final ReporteGastoCategoriaRepository gastosCategoria;private final ReporteSerieRepository series;private final JdbcTemplate jdbc;
    public ReporteService(MovimientoRepository movimientos,ReporteRepository reportes,ReporteGastoCategoriaRepository gastosCategoria,ReporteSerieRepository series,JdbcTemplate jdbc){this.movimientos=movimientos;this.reportes=reportes;this.gastosCategoria=gastosCategoria;this.series=series;this.jdbc=jdbc;}
    @Transactional(readOnly=true)
    public Map<String,Object> summary(Long userId,LocalDate desde,LocalDate hasta){return calculate(userId,desde,hasta);}
    @Transactional
    public Reporte createSnapshot(Long userId,LocalDate desde,LocalDate hasta,String granularidad){
        Map<String,Object> data=calculate(userId,desde,hasta);BigDecimal income=(BigDecimal)data.get("ingresosCop"),expense=(BigDecimal)data.get("gastosCop"),balance=(BigDecimal)data.get("balanceCop");
        Reporte row=new Reporte();row.setUsuarioId(userId);row.setPeriodoInicio(desde);row.setPeriodoFinExclusivo(hasta.plusDays(1));row.setPeriodoGranularidad(granularidad);row.setGeneradoEn(LocalDateTime.now(ZoneOffset.UTC));row.setIngresosCop(income);row.setGastosCop(expense);row.setBalanceCop(balance);row.setTasaAhorro(income.signum()==0?null:balance.multiply(BigDecimal.valueOf(100)).divide(income,4,RoundingMode.HALF_UP));row=reportes.save(row);
        @SuppressWarnings("unchecked") Map<String,BigDecimal> categoryTotals=(Map<String,BigDecimal>)data.get("gastosPorCategoria");
        for(var entry:categoryTotals.entrySet()){ReporteGastoCategoria detail=new ReporteGastoCategoria();detail.setReporteId(row.getId());detail.setCategoriaId(Long.valueOf(entry.getKey()));detail.setGastoCop(entry.getValue());gastosCategoria.save(detail);}
        Map<LocalDate,BigDecimal[]> monthly=new java.util.TreeMap<>();
        movimientos.findAllByUsuarioIdAndFechaBetweenOrderByFechaDesc(userId,desde,hasta).stream().filter(m->!"ANULADO".equalsIgnoreCase(m.getEstado())).forEach(m->{LocalDate month=m.getFecha().withDayOfMonth(1);BigDecimal[] sums=monthly.computeIfAbsent(month,key->new BigDecimal[]{BigDecimal.ZERO,BigDecimal.ZERO});int index="INGRESO".equals(m.getTipo())?0:1;sums[index]=sums[index].add(m.getMontoCop());});
        for(var entry:monthly.entrySet())for(int index=0;index<2;index++){ReporteSerie point=new ReporteSerie();point.setReporteId(row.getId());point.setSerieCodigo(index==0?"INGRESOS":"GASTOS");point.setPuntoInicio(entry.getKey());point.setPuntoFinExclusivo(entry.getKey().plusMonths(1));point.setValor(entry.getValue()[index]);series.save(point);}
        return row;
    }
    @Transactional(readOnly=true)
    public List<Reporte> list(Long userId){return reportes.findAllByUsuarioIdOrderByGeneradoEnDesc(userId);}
    private Map<String,Object> calculate(Long userId,LocalDate desde,LocalDate hasta){
        if(desde==null||hasta==null||desde.isAfter(hasta))throw new IllegalArgumentException("El rango del reporte no es válido");
        Map<String,Object> sql=jdbc.queryForMap("CALL sp_resumen_usuario(?,?,?)",userId,desde,hasta);
        BigDecimal ingresos=(BigDecimal)sql.get("ingresos"),gastos=(BigDecimal)sql.get("gastos"),balance=(BigDecimal)sql.get("balance");
        List<Movimiento> rows=movimientos.findAllByUsuarioIdAndFechaBetweenOrderByFechaDesc(userId,desde,hasta).stream().filter(m->!"ANULADO".equalsIgnoreCase(m.getEstado())).toList();
        Map<String,BigDecimal> categories=new LinkedHashMap<>();rows.stream().filter(m->"GASTO".equals(m.getTipo())).forEach(m->categories.merge(String.valueOf(m.getCategoriaId()),m.getMontoCop(),BigDecimal::add));
        Map<String,Object> out=new LinkedHashMap<>();out.put("desde",desde);out.put("hasta",hasta);out.put("ingresosCop",ingresos);out.put("gastosCop",gastos);out.put("balanceCop",balance);out.put("tasaAhorro",ingresos.signum()==0?null:balance.multiply(BigDecimal.valueOf(100)).divide(ingresos,4,RoundingMode.HALF_UP));out.put("gastosPorCategoria",categories);return out;
    }
}
