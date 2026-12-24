package com.vitalsalud.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vitalsalud.model.Afiliado;

public interface AfiliadoRepository
        extends JpaRepository<Afiliado, String> {
}