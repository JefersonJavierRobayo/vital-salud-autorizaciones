package com.vitalsalud.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "afiliado")
public class Afiliado {

    @Id
    private String id;

    @Column(nullable = false, length = 20)
    private String documento;

    @Column(nullable = false)
    private LocalDate inicioPoliza;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPoliza estadoPoliza;

    public Afiliado() {
    }

    public Afiliado(String id, String documento,
                    LocalDate inicioPoliza, EstadoPoliza estadoPoliza) {
        this.id = id;
        this.documento = documento;
        this.inicioPoliza = inicioPoliza;
        this.estadoPoliza = estadoPoliza;
    }

    public String getId() {
        return id;
    }

    public String getDocumento() {
        return documento;
    }

    public LocalDate getInicioPoliza() {
        return inicioPoliza;
    }

    public EstadoPoliza getEstadoPoliza() {
        return estadoPoliza;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public void setInicioPoliza(LocalDate inicioPoliza) {
        this.inicioPoliza = inicioPoliza;
    }

    public void setEstadoPoliza(EstadoPoliza estadoPoliza) {
        this.estadoPoliza = estadoPoliza;
    }
}