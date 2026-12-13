package com.finansmart.service;

import com.finansmart.dto.PresupuestoRequest;
import com.finansmart.entity.Categoria;
import com.finansmart.entity.Movimiento;
import com.finansmart.entity.Presupuesto;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.CategoriaRepository;
import com.finansmart.repository.MovimientoRepository;
import com.finansmart.repository.PresupuestoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PresupuestoService {
    private final PresupuestoRepository presupuestos;
    private final MovimientoRepository movimientos;
    private final CategoriaRepository categorias;
    public PresupuestoService(PresupuestoRepository presupuestos, MovimientoRepository movimientos, CategoriaRepository categorias) { this.presupuestos=presupuestos; this.movimientos=movimientos; this.categorias=categorias; }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> list(Long userId) { return presupuestos.findAllByUsuarioIdOrderByPeriodoInicioDesc(userId).stream().map(this::summary).toList(); }

    @Transactional
    public Presupuesto create(Long userId, PresupuestoRequest request) { return save(userId,new Presupuesto(),request); }

    @Transactional
    public Presupuesto update(Long userId,Long id,PresupuestoRequest request) { Presupuesto row=owned(userId,id); return save(userId,row,request); }

    @Transactional
    public void delete(Long userId,Long id) { presupuestos.delete(owned(userId,id)); }

    private Presupuesto owned(Long userId,Long id) { return presupuestos.findById(id).filter(x->x.getUsuarioId().equals(userId)).orElseThrow(()->new ResourceNotFoundException("Presupuesto")); }
    private Presupuesto save(Long userId,Presupuesto row,PresupuestoRequest request) {
        if(!request.periodoInicio().isBefore(request.periodoFinExclusivo())) throw new IllegalArgumentException("El periodo del presupuesto no es válido");
        Categoria category=categorias.findById(request.categoriaId()).filter(Categoria::getActiva).orElseThrow(()->new ResourceNotFoundException("Categoría activa"));
        if(!"GASTO".equalsIgnoreCase(category.getTipoMovimiento())) throw new IllegalArgumentException("El presupuesto debe asociarse a una categoría de gasto");
        row.setUsuarioId(userId);row.setCategoriaId(category.getId());row.setMontoLimiteCop(request.montoLimiteCop());row.setPeriodoInicio(request.periodoInicio());row.setPeriodoFinExclusivo(request.periodoFinExclusivo());row.setPeriodoGranularidad(request.periodoGranularidad().trim().toUpperCase());row.setActualizadoEn(LocalDateTime.now(ZoneOffset.UTC));return presupuestos.save(row);
    }
    private Map<String,Object> summary(Presupuesto row) {
        LocalDate endInclusive=row.getPeriodoFinExclusivo().minusDays(1);
        List<Movimiento> rows=movimientos.findAllByUsuarioIdAndCategoriaIdAndFechaBetweenOrderByFechaDesc(row.getUsuarioId(),row.getCategoriaId(),row.getPeriodoInicio(),endInclusive).stream().filter(m->"GASTO".equals(m.getTipo())&&!"ANULADO".equalsIgnoreCase(m.getEstado())).toList();
        BigDecimal spent=rows.stream().map(Movimiento::getMontoCop).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal percent=spent.multiply(BigDecimal.valueOf(100)).divide(row.getMontoLimiteCop(),2,RoundingMode.HALF_UP);
        String status=percent.compareTo(BigDecimal.valueOf(100))>=0?"EXCEDIDO":percent.compareTo(BigDecimal.valueOf(80))>=0?"ALERTA":"OK";
        return Map.of("id",row.getId(),"usuarioId",row.getUsuarioId(),"categoriaId",row.getCategoriaId(),"montoLimiteCop",row.getMontoLimiteCop(),"periodoInicio",row.getPeriodoInicio(),"periodoFinExclusivo",row.getPeriodoFinExclusivo(),"periodoGranularidad",row.getPeriodoGranularidad(),"gastadoCop",spent,"porcentaje",percent,"estado",status);
    }
}
