package com.hache.demo.topico.dto;

import com.hache.demo.topico.domain.EstadoTopico;

import java.time.LocalDateTime;

public record DatosDetalleTopico(
        Long id,
        String titulo,
        String mensaje,
        LocalDateTime fechaCreacion,
        EstadoTopico status,
        String autor,
        String curso
) {
}

