package com.hache.demo.topico.service;

import com.hache.demo.topico.domain.Topico;
import com.hache.demo.topico.dto.DatosActualizacionTopico;
import com.hache.demo.topico.dto.DatosRegistroTopico;
import com.hache.demo.topico.exception.TopicoDuplicadoException;
import com.hache.demo.topico.exception.TopicoNoEncontradoException;
import com.hache.demo.topico.repository.TopicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TopicoService {

    private final TopicoRepository repository;

    public TopicoService(TopicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Topico registrar(DatosRegistroTopico datos) {
        if (repository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje())) {
            throw new TopicoDuplicadoException("Ya existe un topico con el mismo titulo y mensaje");
        }
        return repository.save(new Topico(datos.titulo(), datos.mensaje(), datos.autor(), datos.curso()));
    }

    @Transactional(readOnly = true)
    public Topico obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TopicoNoEncontradoException("No existe un topico con id " + id));
    }

    @Transactional
    public Topico actualizar(Long id, DatosActualizacionTopico datos) {
        Optional<Topico> optional = repository.findById(id);
        if (!optional.isPresent()) {
            throw new TopicoNoEncontradoException("No existe un topico con id " + id);
        }

        if (repository.existsByTituloAndMensajeAndIdNot(datos.titulo(), datos.mensaje(), id)) {
            throw new TopicoDuplicadoException("Ya existe un topico con el mismo titulo y mensaje");
        }

        Topico topico = optional.get();
        topico.actualizar(datos.titulo(), datos.mensaje(), datos.autor(), datos.curso());
        return topico;
    }

    @Transactional
    public void eliminar(Long id) {
        Optional<Topico> optional = repository.findById(id);
        if (!optional.isPresent()) {
            throw new TopicoNoEncontradoException("No existe un topico con id " + id);
        }
        repository.deleteById(id);
    }
}
