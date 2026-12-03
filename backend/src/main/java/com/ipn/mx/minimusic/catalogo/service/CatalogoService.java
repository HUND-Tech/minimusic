package com.ipn.mx.minimusic.catalogo.service;

import com.ipn.mx.minimusic.catalogo.domain.Catalogo;
import com.ipn.mx.minimusic.catalogo.dto.CatalogoDTO;
import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Supplier;

/**
 * Logica CRUD compartida por los tres catalogos. Cada catalogo concreto (genero, rol, estado)
 * solo indica su repositorio, como crear una entidad vacia y su nombre para los mensajes.
 */
public abstract class CatalogoService<E extends Catalogo> {

    private final JpaRepository<E, Integer> repository;
    private final Supplier<E> fabrica;
    private final String recurso;

    protected CatalogoService(JpaRepository<E, Integer> repository, Supplier<E> fabrica, String recurso) {
        this.repository = repository;
        this.fabrica = fabrica;
        this.recurso = recurso;
    }

    @Transactional(readOnly = true)
    public List<CatalogoDTO> listar() {
        return repository.findAll(Sort.by("id" + recurso)).stream().map(CatalogoDTO::of).toList();
    }

    @Transactional(readOnly = true)
    public CatalogoDTO obtener(Integer id) {
        return CatalogoDTO.of(buscar(id));
    }

    @Transactional
    public CatalogoDTO crear(String nombre) {
        E entidad = fabrica.get();
        entidad.setNombre(nombre.trim());
        return CatalogoDTO.of(repository.saveAndFlush(entidad));
    }

    @Transactional
    public CatalogoDTO actualizar(Integer id, String nombre) {
        E entidad = buscar(id);
        entidad.setNombre(nombre.trim());
        return CatalogoDTO.of(repository.saveAndFlush(entidad));
    }

    @Transactional
    public void eliminar(Integer id) {
        repository.delete(buscar(id));
        repository.flush(); // fuerza el DELETE aqui para reportar un 409 si hay llaves foraneas
    }

    /** Devuelve la entidad o lanza 404; la usan otros servicios para validar llaves foraneas. */
    @Transactional(readOnly = true)
    public E buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException(recurso, id));
    }
}
