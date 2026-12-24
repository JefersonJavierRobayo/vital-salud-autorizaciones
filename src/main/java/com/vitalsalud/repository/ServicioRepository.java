package com.vitalsalud.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vitalsalud.model.Servicio;

public interface ServicioRepository
        extends JpaRepository<Servicio, String> {
}