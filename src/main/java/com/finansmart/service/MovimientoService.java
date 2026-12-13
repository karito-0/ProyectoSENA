package com.finansmart.service;

import com.finansmart.dto.MovimientoRequest;
import com.finansmart.entity.Categoria;
import com.finansmart.entity.Movimiento;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.CategoriaRepository;
import com.finansmart.repository.MovimientoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimientoService {
    private final MovimientoRepository movimientos;
    private final CategoriaRepository categorias;

    public MovimientoService(MovimientoRepository movimientos, CategoriaRepository categorias) { this.movimientos = movimientos; this.categorias = categorias; }

    @Transactional(readOnly = true)
    public List<Movimiento> list(Long userId, LocalDate desde, LocalDate hasta, String tipo, Long categoriaId) {
        LocalDate start = desde == null ? LocalDate.of(1000, 1, 1) : desde;
        LocalDate end = hasta == null ? LocalDate.of(9999, 12, 31) : hasta;
        if (start.isAfter(end)) throw new IllegalArgumentException("El inicio del periodo no puede superar el final");
        if (tipo != null && categoriaId != null) return movimientos.findAllByUsuarioIdAndTipoAndFechaBetweenOrderByFechaDesc(userId, normalizeTipo(tipo), start, end).stream().filter(m -> m.getCategoriaId().equals(categoriaId)).toList();
        if (tipo != null) return movimientos.findAllByUsuarioIdAndTipoAndFechaBetweenOrderByFechaDesc(userId, normalizeTipo(tipo), start, end);
        if (categoriaId != null) return movimientos.findAllByUsuarioIdAndCategoriaIdAndFechaBetweenOrderByFechaDesc(userId, categoriaId, start, end);
        return movimientos.findAllByUsuarioIdAndFechaBetweenOrderByFechaDesc(userId, start, end);
    }

    @Transactional
    public Movimiento create(Long userId, MovimientoRequest request) { return save(userId, new Movimiento(), request, true); }

    @Transactional
    public Movimiento update(Long userId, Long id, MovimientoRequest request) {
        Movimiento movement = movimientos.findById(id).filter(row -> row.getUsuarioId().equals(userId))
            .orElseThrow(() -> new ResourceNotFoundException("Movimiento"));
        return save(userId, movement, request, false);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Movimiento movement = movimientos.findById(id).filter(row -> row.getUsuarioId().equals(userId))
            .orElseThrow(() -> new ResourceNotFoundException("Movimiento"));
        movimientos.delete(movement);
    }

    private Movimiento save(Long userId, Movimiento movement, MovimientoRequest request, boolean creating) {
        String type = normalizeTipo(request.tipo());
        Categoria category = categorias.findById(request.categoriaId()).filter(Categoria::getActiva)
            .orElseThrow(() -> new ResourceNotFoundException("Categoría activa"));
        if (!category.getTipoMovimiento().equalsIgnoreCase(type)) throw new IllegalArgumentException("La categoría no corresponde al tipo de movimiento");
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        movement.setUsuarioId(userId); movement.setCategoriaId(category.getId()); movement.setTipo(type);
        movement.setFecha(request.fecha()); movement.setMontoCop(request.montoCop()); movement.setDescripcion(request.descripcion().trim());
        if (creating) movement.setCreadoEn(now);
        movement.setActualizadoEn(now); movement.setEstado("REGISTRADO");
        return movimientos.save(movement);
    }

    private String normalizeTipo(String type) {
        String normalized = type.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("INGRESO") && !normalized.equals("GASTO")) throw new IllegalArgumentException("Tipo de movimiento inválido");
        return normalized;
    }
}
