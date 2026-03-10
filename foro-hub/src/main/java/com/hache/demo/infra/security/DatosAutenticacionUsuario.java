package com.hache.demo.infra.security;

import jakarta.validation.constraints.NotBlank;

public record DatosAutenticacionUsuario(
        @NotBlank(message = "El login es obligatorio")
        String login,
        @NotBlank(message = "La clave es obligatoria")
        String clave
) {
}

