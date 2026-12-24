package com.vitalsalud.integration;

import java.time.LocalDate;
import java.util.List;

public interface CentralPrestadoresClient {

    record ReservaRequest(
            String referencia,
            String codigoServicio,
            String idAfiliado,
            LocalDate fechaServicio
    ) {}

    record Reserva(
            String numeroReserva,
            String referencia
    ) {}

    record Resultado(
            int codigoRespuesta,
            Reserva reserva
    ) {}

    Resultado reservar(ReservaRequest request);

    List<Reserva> buscarPorReferencia(String referencia);
}