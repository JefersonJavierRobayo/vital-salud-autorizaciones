package com.vitalsalud.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "autorizacion",
       indexes = {
           @Index(name = "idx_aut_afiliado_fecha",
                  columnList = "afiliado_id, fecha_servicio")
       }
)
public class Autorizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "afiliado_id", nullable = false)
    private Afiliado afiliado;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "servicio_codigo", nullable = false)
    private Servicio servicio;

    @Column(name = "fecha_servicio", nullable = false)
    private LocalDate fechaServicio;

    @Column(length = 10)
    private String diagnostico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoAutorizacion estado;

    @Enumerated(EnumType.STRING)
    private MotivoRechazo motivo;

    private String numeroReserva;

    @Column(unique = true)
    private String idempotencyKey;

    public Autorizacion() {
    }

    public Long getId() {
        return id;
    }

    public Afiliado getAfiliado() {
        return afiliado;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public LocalDate getFechaServicio() {
        return fechaServicio;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public EstadoAutorizacion getEstado() {
        return estado;
    }

    public MotivoRechazo getMotivo() {
        return motivo;
    }

    public String getNumeroReserva() {
        return numeroReserva;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setAfiliado(Afiliado afiliado) {
        this.afiliado = afiliado;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public void setFechaServicio(LocalDate fechaServicio) {
        this.fechaServicio = fechaServicio;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public void setEstado(EstadoAutorizacion estado) {
        this.estado = estado;
    }

    public void setMotivo(MotivoRechazo motivo) {
        this.motivo = motivo;
    }

    public void setNumeroReserva(String numeroReserva) {
        this.numeroReserva = numeroReserva;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}