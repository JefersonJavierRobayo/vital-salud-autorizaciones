
package com.vitalsalud.service;

import java.time.LocalDate;
import java.time.Period;

import org.springframework.stereotype.Service;

import com.vitalsalud.model.Afiliado;
import com.vitalsalud.model.Servicio;
import com.vitalsalud.repository.AutorizacionRepository;

@Service
public class CoberturaService {

    private final AutorizacionRepository autorizacionRepository;

    public CoberturaService(
            AutorizacionRepository autorizacionRepository) {
        this.autorizacionRepository = autorizacionRepository;
    }

    public String validarCobertura(
            Afiliado afiliado,
            Servicio servicio,
            LocalDate fechaServicio) {

        // 1. Validar estado de la póliza
        if (afiliado.getEstadoPoliza() == null
                || !afiliado.getEstadoPoliza().name().equals("ACTIVA")) {
            return "POLIZA_NO_ACTIVA";
        }

        // 2. Validar período de carencia
        LocalDate fechaFinCarencia =
                afiliado.getInicioPoliza()
                        .plusDays(servicio.getCarenciaDias());

        if (fechaServicio.isBefore(fechaFinCarencia)) {
            return "CARENCIA";
        }

        // 3. Calcular el inicio y fin de la anualidad
        LocalDate inicioAnualidad =
                afiliado.getInicioPoliza()
                        .plusYears(Period.between(
                                afiliado.getInicioPoliza(),
                                fechaServicio).getYears());

        if (inicioAnualidad.isAfter(fechaServicio)) {
            inicioAnualidad = inicioAnualidad.minusYears(1);
        }

        LocalDate finAnualidad = inicioAnualidad.plusYears(1);

        // 4. Consultar autorizaciones confirmadas
        long autorizacionesUsadas =
                autorizacionRepository
                        .countByAfiliado_IdAndServicio_CodigoAndFechaServicioBetweenAndEstado(
                                afiliado.getId(),
                                servicio.getCodigo(),
                                inicioAnualidad,
                                finAnualidad.minusDays(1),
                                com.vitalsalud.model.EstadoAutorizacion.CONFIRMADA);

        // 5. Validar cupo anual
        if (autorizacionesUsadas >= servicio.getCupoAnual()) {
            return "CUPO_AGOTADO";
        }

        return null;
    }
}
