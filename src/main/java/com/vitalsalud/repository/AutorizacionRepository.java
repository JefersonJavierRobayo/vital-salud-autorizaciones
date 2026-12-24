
package com.vitalsalud.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vitalsalud.model.Autorizacion;
import com.vitalsalud.model.EstadoAutorizacion;

public interface AutorizacionRepository
        extends JpaRepository<Autorizacion, Long> {

    Optional<Autorizacion> findByIdempotencyKey(
            String idempotencyKey);

    Page<Autorizacion> findByAfiliado_IdOrderByFechaServicioDesc(
            String idAfiliado,
            Pageable pageable);

    long countByAfiliado_IdAndServicio_CodigoAndFechaServicioBetweenAndEstado(
            String idAfiliado,
            String codigoServicio,
            LocalDate inicio,
            LocalDate fin,
            EstadoAutorizacion estado);
}
