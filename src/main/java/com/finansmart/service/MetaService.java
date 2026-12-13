package com.finansmart.service;

import com.finansmart.dto.AporteRequest;
import com.finansmart.dto.MetaRequest;
import com.finansmart.entity.AporteMeta;
import com.finansmart.entity.Meta;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.AporteMetaRepository;
import com.finansmart.repository.MetaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MetaService {
    private final MetaRepository metas;
    private final AporteMetaRepository aportes;
    private final JdbcTemplate jdbc;
    public MetaService(MetaRepository metas,AporteMetaRepository aportes,JdbcTemplate jdbc){this.metas=metas;this.aportes=aportes;this.jdbc=jdbc;}

    @Transactional(readOnly=true)
    public List<Map<String,Object>> list(Long userId){return metas.findAllByUsuarioIdOrderByFechaObjetivoAsc(userId).stream().filter(m->!"ELIMINADA".equalsIgnoreCase(m.getEstado())).map(this::summary).toList();}
    @Transactional
    public Meta create(Long userId,MetaRequest request){Meta row=new Meta();row.setUsuarioId(userId);return save(row,request);}
    @Transactional
    public Meta update(Long userId,Long id,MetaRequest request){Meta row=owned(userId,id);return save(row,request);}
    @Transactional
    public void delete(Long userId,Long id){Meta row=owned(userId,id);row.setEstado("ELIMINADA");metas.save(row);}
    @Transactional(readOnly=true)
    public List<AporteMeta> contributions(Long userId,Long metaId){owned(userId,metaId);return aportes.findAllByMetaIdOrderByFechaDesc(metaId);}
    @Transactional
    public void contribute(Long userId,Long metaId,AporteRequest request){
        jdbc.update("CALL sp_aportar_meta(?,?,?,?)",userId,metaId,request.montoCop(),request.fecha());
        if(request.nota()!=null&&!request.nota().isBlank()){
            AporteMeta last=aportes.findTopByMetaIdOrderByIdDesc(metaId).orElseThrow();
            last.setNota(request.nota().trim());aportes.save(last);
        }
    }
    private Meta save(Meta row,MetaRequest request){row.setNombre(request.nombre().trim());row.setObjetivoCop(request.objetivoCop());row.setFechaObjetivo(request.fechaObjetivo());row.setEstado(request.estado().trim().toUpperCase());return metas.save(row);}
    private Meta owned(Long userId,Long id){return metas.findByIdAndUsuarioId(id,userId).orElseThrow(()->new ResourceNotFoundException("Meta"));}
    private Map<String,Object> summary(Meta row){BigDecimal saved=aportes.findAllByMetaIdOrderByFechaDesc(row.getId()).stream().map(AporteMeta::getMontoCop).reduce(BigDecimal.ZERO,BigDecimal::add);BigDecimal pct=saved.multiply(BigDecimal.valueOf(100)).divide(row.getObjetivoCop(),2,RoundingMode.HALF_UP);Map<String,Object> out=new LinkedHashMap<>();out.put("id",row.getId());out.put("nombre",row.getNombre());out.put("objetivoCop",row.getObjetivoCop());out.put("fechaObjetivo",row.getFechaObjetivo());out.put("estado",row.getEstado());out.put("ahorradoCop",saved);out.put("porcentaje",pct);return out;}
}
