package com.ipn.mx.minimusic.persona.service;

import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import com.ipn.mx.minimusic.persona.domain.Direccion;
import com.ipn.mx.minimusic.persona.dto.DireccionDTO;
import com.ipn.mx.minimusic.persona.repository.DireccionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DireccionService {

    private final DireccionRepository repository;

    public DireccionService(DireccionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<DireccionDTO> listar() {
        return repository.findAll(Sort.by("idDir")).stream().map(DireccionDTO::of).toList();
    }

    @Transactional(readOnly = true)
    public DireccionDTO obtener(Integer id) {
        return DireccionDTO.of(buscar(id));
    }

    @Transactional
    public DireccionDTO crear(DireccionDTO dto) {
        Direccion d = new Direccion();
        dto.copiarA(d);
        return DireccionDTO.of(repository.save(d));
    }

    @Transactional
    public DireccionDTO actualizar(Integer id, DireccionDTO dto) {
        Direccion d = buscar(id);
        dto.copiarA(d);
        return DireccionDTO.of(d);
    }

    /** Al borrar una direccion, las personas que la usaban quedan sin direccion (ON DELETE SET NULL). */
    @Transactional
    public void eliminar(Integer id) {
        repository.delete(buscar(id));
        repository.flush();
    }

    @Transactional(readOnly = true)
    public Direccion buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Direccion", id));
    }
}
