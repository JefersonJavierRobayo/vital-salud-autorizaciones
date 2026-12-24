package com.vitalsalud;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vitalsalud.dto.CrearAutorizacionRequest;
import com.vitalsalud.integration.CentralPrestadoresClient;
import com.vitalsalud.integration.CentralPrestadoresClient.Reserva;
import com.vitalsalud.integration.CentralPrestadoresClient.ReservaRequest;
import com.vitalsalud.integration.CentralPrestadoresClient.Resultado;
import com.vitalsalud.model.Afiliado;
import com.vitalsalud.model.Autorizacion;
import com.vitalsalud.model.EstadoAutorizacion;
import com.vitalsalud.model.EstadoPoliza;
import com.vitalsalud.model.MotivoRechazo;
import com.vitalsalud.model.Servicio;
import com.vitalsalud.repository.AfiliadoRepository;
import com.vitalsalud.repository.AutorizacionRepository;
import com.vitalsalud.repository.ServicioRepository;
import com.vitalsalud.service.AutorizacionService;
import com.vitalsalud.service.CoberturaService;

@ExtendWith(MockitoExtension.class)
class AutorizacionServiceTest {

    @Mock
    private AfiliadoRepository afiliadoRepository;

    @Mock
    private ServicioRepository servicioRepository;

    @Mock
    private AutorizacionRepository autorizacionRepository;

    @Mock
    private CoberturaService coberturaService;

    @Mock
    private CentralPrestadoresClient centralPrestadoresClient;

    @InjectMocks
    private AutorizacionService autorizacionService;

    private Afiliado afiliado;
    private Servicio servicio;
    private CrearAutorizacionRequest solicitud;

    @BeforeEach
    void configurarDatos() {
        afiliado = new Afiliado(
                "AF-01",
                "123456789",
                LocalDate.of(2025, 1, 1),
                EstadoPoliza.ACTIVA
        );

        servicio = new Servicio(
                "CONS-ESP",
                "Consulta especializada",
                0,
                10
        );

        solicitud = new CrearAutorizacionRequest(
                "AF-01",
                "CONS-ESP",
                LocalDate.of(2026, 12, 23),
                "A123"
        );
    }

    private void configurarMocksParaSolicitudValida() {
        when(autorizacionRepository.findByIdempotencyKey(any()))
                .thenReturn(Optional.empty());

        when(afiliadoRepository.findById("AF-01"))
                .thenReturn(Optional.of(afiliado));

        when(servicioRepository.findById("CONS-ESP"))
                .thenReturn(Optional.of(servicio));

        when(coberturaService.validarCobertura(
                afiliado,
                servicio,
                solicitud.fechaServicio()
        )).thenReturn(null);

        when(autorizacionRepository.saveAndFlush(any(Autorizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(autorizacionRepository.save(any(Autorizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void debeConfirmarAutorizacionCuandoCentralResponde201() {
        configurarMocksParaSolicitudValida();

        when(centralPrestadoresClient.reservar(any(ReservaRequest.class)))
                .thenReturn(new Resultado(201, new Reserva("RES-001", "AUT-null")));

        Autorizacion resultado = autorizacionService.crear(solicitud, "KEY-001");

        assertEquals(EstadoAutorizacion.CONFIRMADA, resultado.getEstado());
        assertEquals("RES-001", resultado.getNumeroReserva());
        verify(centralPrestadoresClient, times(1)).reservar(any(ReservaRequest.class));
    }

    @Test
    void debeRechazarCuandoCentralResponde422() {
        configurarMocksParaSolicitudValida();

        when(centralPrestadoresClient.reservar(any(ReservaRequest.class)))
                .thenReturn(new Resultado(422, null));

        Autorizacion resultado = autorizacionService.crear(solicitud, "KEY-002");

        assertEquals(EstadoAutorizacion.RECHAZADA, resultado.getEstado());
        assertEquals(MotivoRechazo.SIN_DISPONIBILIDAD, resultado.getMotivo());
        verify(centralPrestadoresClient, times(1)).reservar(any(ReservaRequest.class));
    }

    @Test
    void debeConfirmarCuandoReintentoResponde201() {
        configurarMocksParaSolicitudValida();

        when(centralPrestadoresClient.reservar(any(ReservaRequest.class)))
                .thenReturn(
                        new Resultado(503, null),
                        new Resultado(201, new Reserva("RES-002", "AUT-null"))
                );

        Autorizacion resultado = autorizacionService.crear(solicitud, "KEY-003");

        assertEquals(EstadoAutorizacion.CONFIRMADA, resultado.getEstado());
        assertEquals("RES-002", resultado.getNumeroReserva());
        verify(centralPrestadoresClient, times(2)).reservar(any(ReservaRequest.class));
    }

    @Test
    void debeQuedarPendienteCuandoAmbosIntentosResponden503() {
        configurarMocksParaSolicitudValida();

        when(centralPrestadoresClient.reservar(any(ReservaRequest.class)))
                .thenReturn(
                        new Resultado(503, null),
                        new Resultado(503, null)
                );

        Autorizacion resultado = autorizacionService.crear(solicitud, "KEY-004");

        assertEquals(EstadoAutorizacion.PENDIENTE, resultado.getEstado());
        verify(centralPrestadoresClient, times(2)).reservar(any(ReservaRequest.class));
    }

    @Test
    void debeDevolverAutorizacionExistenteConLaMismaClave() {
        Autorizacion existente = new Autorizacion();
        existente.setAfiliado(afiliado);
        existente.setServicio(servicio);
        existente.setFechaServicio(solicitud.fechaServicio());
        existente.setDiagnostico(solicitud.diagnostico());
        existente.setEstado(EstadoAutorizacion.CONFIRMADA);
        existente.setNumeroReserva("RES-EXISTENTE");
        existente.setIdempotencyKey("KEY-005");

        when(autorizacionRepository.findByIdempotencyKey("KEY-005"))
                .thenReturn(Optional.of(existente));

        Autorizacion resultado = autorizacionService.crear(solicitud, "KEY-005");

        assertSame(existente, resultado);
        verify(afiliadoRepository, never()).findById(any());
        verify(servicioRepository, never()).findById(any());
        verify(centralPrestadoresClient, never()).reservar(any(ReservaRequest.class));
        verify(autorizacionRepository, never()).saveAndFlush(any(Autorizacion.class));
    }
}