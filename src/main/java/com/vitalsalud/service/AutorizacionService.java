package com.vitalsalud.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vitalsalud.dto.CrearAutorizacionRequest;
import com.vitalsalud.integration.CentralPrestadoresClient;
import com.vitalsalud.integration.CentralPrestadoresClient.ReservaRequest;
import com.vitalsalud.integration.CentralPrestadoresClient.Resultado;
import com.vitalsalud.model.Afiliado;
import com.vitalsalud.model.Autorizacion;
import com.vitalsalud.model.EstadoAutorizacion;
import com.vitalsalud.model.MotivoRechazo;
import com.vitalsalud.model.Servicio;
import com.vitalsalud.repository.AfiliadoRepository;
import com.vitalsalud.repository.AutorizacionRepository;
import com.vitalsalud.repository.ServicioRepository;

@Service
public class AutorizacionService {

    private final AfiliadoRepository afiliadoRepository;
    private final ServicioRepository servicioRepository;
    private final AutorizacionRepository autorizacionRepository;
    private final CoberturaService coberturaService;
    private final CentralPrestadoresClient centralPrestadoresClient;

    public AutorizacionService(
            AfiliadoRepository afiliadoRepository,
            ServicioRepository servicioRepository,
            AutorizacionRepository autorizacionRepository,
            CoberturaService coberturaService,
            CentralPrestadoresClient centralPrestadoresClient) {

        this.afiliadoRepository = afiliadoRepository;
        this.servicioRepository = servicioRepository;
        this.autorizacionRepository = autorizacionRepository;
        this.coberturaService = coberturaService;
        this.centralPrestadoresClient = centralPrestadoresClient;
    }

    @Transactional
    public Autorizacion crear(
            CrearAutorizacionRequest solicitud,
            String idempotencyKey) {

        // 1. Validar clave de idempotencia
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key es obligatoria");
        }

        // 2. Validar solicitud
        String diagnostico = solicitud.diagnostico();
        if (solicitud.idAfiliado() == null
                || solicitud.codigoServicio() == null
                || solicitud.fechaServicio() == null
                || diagnostico == null
                || diagnostico.isBlank()) {

            throw new IllegalArgumentException(
                    "Los datos de la solicitud son obligatorios");
        }

        if (diagnostico.length() > 10) {
            throw new IllegalArgumentException(
                    "El diagnóstico no puede superar 10 caracteres");
        }

        // 3. Verificar idempotencia
        var existente = autorizacionRepository
                .findByIdempotencyKey(idempotencyKey);

        if (existente.isPresent()) {
            Autorizacion anterior = existente.get();

            boolean mismaSolicitud =
                    anterior.getAfiliado().getId()
                            .equals(solicitud.idAfiliado())
                    && anterior.getServicio().getCodigo()
                            .equals(solicitud.codigoServicio())
                    && anterior.getFechaServicio()
                            .equals(solicitud.fechaServicio())
                    && anterior.getDiagnostico()
                            .equals(diagnostico);

            if (!mismaSolicitud) {
                throw new IllegalArgumentException(
                        "La clave de idempotencia ya fue utilizada "
                        + "con datos diferentes");
            }

            return anterior;
        }

        // 4. Consultar afiliado
        Afiliado afiliado = afiliadoRepository
                .findById(solicitud.idAfiliado())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Afiliado no encontrado"));

        // 5. Consultar servicio
        Servicio servicio = servicioRepository
                .findById(solicitud.codigoServicio())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Servicio no encontrado"));

        // 6. Crear autorización
        Autorizacion autorizacion = new Autorizacion();

        autorizacion.setAfiliado(afiliado);
        autorizacion.setServicio(servicio);
        autorizacion.setFechaServicio(solicitud.fechaServicio());
        autorizacion.setDiagnostico(diagnostico);
        autorizacion.setIdempotencyKey(idempotencyKey);
        autorizacion.setEstado(EstadoAutorizacion.PENDIENTE);

        autorizacion =
                autorizacionRepository.saveAndFlush(autorizacion);

        // 7. Validar cobertura
        String motivo = coberturaService.validarCobertura(
                afiliado,
                servicio,
                solicitud.fechaServicio());

        if (motivo != null) {

            try {
                autorizacion.setMotivo(
                        MotivoRechazo.valueOf(motivo));
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException(
                        "Motivo de rechazo no reconocido: " + motivo,
                        e);
            }

            autorizacion.setEstado(EstadoAutorizacion.RECHAZADA);

            return autorizacionRepository.save(autorizacion);
        }

        // 8. Solicitar reserva
        String referencia = "AUT-" + autorizacion.getId();

        ReservaRequest reservaRequest = new ReservaRequest(
                referencia,
                servicio.getCodigo(),
                afiliado.getId(),
                solicitud.fechaServicio()
        );

        Resultado respuesta =
                centralPrestadoresClient.reservar(reservaRequest);

        if (respuesta == null) {
            throw new IllegalStateException(
                    "La central no devolvió respuesta");
        }

        // 9. Reintentar una sola vez ante saturación
        if (respuesta.codigoRespuesta() == 503) {

            respuesta =
                    centralPrestadoresClient.reservar(reservaRequest);

            if (respuesta == null) {
                throw new IllegalStateException(
                        "La central no devolvió respuesta");
            }
        }

        // 10. Procesar respuesta
        switch (respuesta.codigoRespuesta()) {

            case 201 -> {
                autorizacion.setEstado(
                        EstadoAutorizacion.CONFIRMADA);

                if (respuesta.reserva() != null) {
                    autorizacion.setNumeroReserva(
                            respuesta.reserva().numeroReserva());
                }
            }

            case 422 -> {
                autorizacion.setEstado(
                        EstadoAutorizacion.RECHAZADA);

                autorizacion.setMotivo(
                        MotivoRechazo.SIN_DISPONIBILIDAD);
            }

            case 503 ->
                autorizacion.setEstado(
                        EstadoAutorizacion.PENDIENTE);

            default ->
                throw new IllegalStateException(
                        "Respuesta no soportada de Central de Prestadores");
        }

        return autorizacionRepository.save(autorizacion);
    }

    // Consultar autorización
    @Transactional(readOnly = true)
    public Autorizacion obtener(Long id) {

        return autorizacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Autorización no encontrada"));
    }

    // Consultar historial paginado
    @Transactional(readOnly = true)
    public Page<Autorizacion> historial(
            String idAfiliado,
            int pagina,
            int tamano) {

        if (idAfiliado == null || idAfiliado.isBlank()) {
            throw new IllegalArgumentException(
                    "El identificador del afiliado es obligatorio");
        }

        if (pagina < 0 || tamano < 1 || tamano > 100) {
            throw new IllegalArgumentException(
                    "Parámetros de paginación inválidos");
        }

        PageRequest pageRequest = PageRequest.of(
                pagina,
                tamano,
                Sort.by(Sort.Direction.DESC, "fechaServicio")
        );

        return autorizacionRepository
                .findByAfiliado_IdOrderByFechaServicioDesc(
                        idAfiliado,
                        pageRequest);
    }
}