
package com.vitalsalud.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearAutorizacionRequest(

        @NotBlank
        String idAfiliado,

        @NotBlank
        String codigoServicio,

        @NotNull
        LocalDate fechaServicio,

        @NotBlank
        @Size(max = 10)
        String diagnostico

) {}
