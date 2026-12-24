package com.vitalsalud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "servicio")
public class Servicio {

    @Id
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private int carenciaDias;

    @Column(nullable = false)
    private int cupoAnual;

    public Servicio() {
    }

    public Servicio(String codigo, String nombre,
                    int carenciaDias, int cupoAnual) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.carenciaDias = carenciaDias;
        this.cupoAnual = cupoAnual;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCarenciaDias() {
        return carenciaDias;
    }

    public int getCupoAnual() {
        return cupoAnual;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCarenciaDias(int carenciaDias) {
        this.carenciaDias = carenciaDias;
    }

    public void setCupoAnual(int cupoAnual) {
        this.cupoAnual = cupoAnual;
    }
}