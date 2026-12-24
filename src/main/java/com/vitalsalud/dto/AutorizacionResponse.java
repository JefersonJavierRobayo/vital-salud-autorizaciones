package com.vitalsalud.dto;

import java.time.LocalDate;

import com.vitalsalud.model.Afiliado;
import com.vitalsalud.model.Autorizacion;
import com.vitalsalud.model.EstadoAutorizacion;
import com.vitalsalud.model.MotivoRechazo;
import com.vitalsalud.model.Servicio;

public record AutorizacionResponse(
        Long id,
        String idAfiliado,
        Servicio servicio,
        LocalDate fechaServicio,
        EstadoAutorizacion estado,
        MotivoRechazo motivo,
        String numeroReserva,
        String diagnostico
) {
    public static AutorizacionResponse from(Autorizacion autorizacion, boolean esClinica) {
        Afiliado afiliado = autorizacion.getAfiliado();
        String idAfiliado = afiliado != null ? afiliado.getId() : null;
        String diagnosticoVisible = esClinica ? autorizacion.getDiagnostico() : null;

        return new AutorizacionResponse(
                autorizacion.getId(),
                idAfiliado,
                autorizacion.getServicio(),
                autorizacion.getFechaServicio(),
                autorizacion.getEstado(),
                autorizacion.getMotivo(),
                autorizacion.getNumeroReserva(),
                diagnosticoVisible
        );
    }
}