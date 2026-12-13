package com.finansmart.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "AUDITORIAS")
public class Auditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "actor_usuario_id", nullable = true)
    private Long actorUsuarioId;

    @Column(name = "accion", nullable = false, length = 32)
    private String accion;

    @Column(name = "tipo_recurso", nullable = false, length = 64)
    private String tipoRecurso;

    @Column(name = "id_recurso", nullable = true, length = 128)
    private String idRecurso;

    @Column(name = "instante", nullable = false)
    private LocalDateTime instante;

    @Column(name = "resultado", nullable = false, length = 32)
    private String resultado;

    @Column(name = "correlacion_id", nullable = false, length = 64)
    private String correlacionId;

    public Auditoria() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getActorUsuarioId() { return actorUsuarioId; }
    public void setActorUsuarioId(Long actorUsuarioId) { this.actorUsuarioId = actorUsuarioId; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public String getTipoRecurso() { return tipoRecurso; }
    public void setTipoRecurso(String tipoRecurso) { this.tipoRecurso = tipoRecurso; }
    public String getIdRecurso() { return idRecurso; }
    public void setIdRecurso(String idRecurso) { this.idRecurso = idRecurso; }
    public LocalDateTime getInstante() { return instante; }
    public void setInstante(LocalDateTime instante) { this.instante = instante; }
    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
    public String getCorrelacionId() { return correlacionId; }
    public void setCorrelacionId(String correlacionId) { this.correlacionId = correlacionId; }
}
