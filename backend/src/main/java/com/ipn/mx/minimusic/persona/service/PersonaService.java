package com.ipn.mx.minimusic.persona.service;

import com.ipn.mx.minimusic.catalogo.service.RolService;
import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import com.ipn.mx.minimusic.persona.domain.Direccion;
import com.ipn.mx.minimusic.persona.domain.Persona;
import com.ipn.mx.minimusic.persona.dto.PersonaDTO;
import com.ipn.mx.minimusic.persona.dto.PersonaRequest;
import com.ipn.mx.minimusic.persona.repository.DireccionRepository;
import com.ipn.mx.minimusic.persona.repository.PersonaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonaService {

    private final PersonaRepository repository;
    private final DireccionRepository direccionRepository;
    private final DireccionService direccionService;
    private final RolService rolService;

    public PersonaService(PersonaRepository repository, DireccionRepository direccionRepository,
                          DireccionService direccionService, RolService rolService) {
        this.repository = repository;
        this.direccionRepository = direccionRepository;
        this.direccionService = direccionService;
        this.rolService = rolService;
    }

    /** @param idRol filtro opcional por rol (1 = Artista en los datos de prueba) */
    @Transactional(readOnly = true)
    public List<PersonaDTO> listar(Integer idRol) {
        return repository.buscar(idRol).stream().map(PersonaDTO::of).toList();
    }

    @Transactional(readOnly = true)
    public PersonaDTO obtener(Integer id) {
        return PersonaDTO.of(buscar(id));
    }

    @Transactional
    public PersonaDTO crear(PersonaRequest req) {
        Persona p = new Persona();
        copiar(req, p);
        return PersonaDTO.of(repository.saveAndFlush(p));
    }

    @Transactional
    public PersonaDTO actualizar(Integer id, PersonaRequest req) {
        Persona p = buscar(id);
        copiar(req, p);
        return PersonaDTO.of(repository.saveAndFlush(p));
    }

    /** Falla con 409 si la persona tiene demos o registros en la bitacora. */
    @Transactional
    public void eliminar(Integer id) {
        repository.delete(buscar(id));
        repository.flush();
    }

    @Transactional(readOnly = true)
    public Persona buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Persona", id));
    }

    private void copiar(PersonaRequest req, Persona p) {
        p.setNombre(req.nombre().trim());
        p.setApellidoP(req.apellidoP().trim());
        p.setApellidoM(vacioANulo(req.apellidoM()));
        p.setNombreArts(vacioANulo(req.nombreArts()));
        p.setEmail(req.email().trim().toLowerCase());
        p.setTelefono(vacioANulo(req.telefono()));
        p.setTelCode(vacioANulo(req.telCode()));
        p.setRol(rolService.buscar(req.idRol()));

        if (req.direccion() != null) {
            // Reutiliza la direccion actual (o la indicada) para no dejar direcciones huerfanas
            Direccion d = req.idDir() != null ? direccionService.buscar(req.idDir())
                    : p.getDireccion() != null ? p.getDireccion() : new Direccion();
            req.direccion().copiarA(d);
            p.setDireccion(direccionRepository.save(d));
        } else {
            p.setDireccion(req.idDir() == null ? null : direccionService.buscar(req.idDir()));
        }
    }

    private static String vacioANulo(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
