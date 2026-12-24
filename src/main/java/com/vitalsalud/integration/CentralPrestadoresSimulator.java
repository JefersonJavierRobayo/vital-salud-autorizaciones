package com.vitalsalud.integration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

@Component
public class CentralPrestadoresSimulator implements CentralPrestadoresClient {

    private final Map<String, List<Reserva>> reservas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public Resultado reservar(ReservaRequest r) {
        // Simulación determinista: el código RM-ROD-OUT devuelve 422 para probar indisponibilidad.
        if ("RM-ROD-OUT".equals(r.codigoServicio())) {
            return new Resultado(422, null);
        }

        Reserva reserva = new Reserva("RES-" + secuencia.incrementAndGet(), r.referencia());
        reservas
                .computeIfAbsent(r.referencia(), k -> Collections.synchronizedList(new ArrayList<>()))
                .add(reserva);

        return new Resultado(201, reserva);
    }

    @Override
    public List<Reserva> buscarPorReferencia(String referencia) {
        return List.copyOf(reservas.getOrDefault(referencia, List.of()));
    }
}