package com.hache.demo.topico.dto;

import jakarta.validation.constraints.NotBlank;

public record DatosActualizacionTopico(
        @NotBlank(message = "El titulo es obligatorio")
        String titulo,
        @NotBlank(message = "El mensaje es obligatorio")
        String mensaje,
        @NotBlank(message = "El autor es obligatorio")
        String autor,
        @NotBlank(message = "El curso es obligatorio")
        String curso
) {
}

