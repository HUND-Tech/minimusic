package com.ipn.mx.minimusic.autorizacion.service;

import com.ipn.mx.minimusic.autorizacion.domain.ArtistApproved;
import com.ipn.mx.minimusic.autorizacion.dto.AutorizacionDTO;
import com.ipn.mx.minimusic.autorizacion.dto.AutorizacionRequest;
import com.ipn.mx.minimusic.autorizacion.repository.ArtistApprovedRepository;
import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import com.ipn.mx.minimusic.comun.ReglaNegocioException;
import com.ipn.mx.minimusic.demo.domain.Demo;
import com.ipn.mx.minimusic.demo.service.DemoService;
import com.ipn.mx.minimusic.persona.domain.Persona;
import com.ipn.mx.minimusic.persona.service.PersonaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AutorizacionService {

    private final ArtistApprovedRepository repository;
    private final DemoService demoService;
    private final PersonaService personaService;

    public AutorizacionService(ArtistApprovedRepository repository, DemoService demoService,
                               PersonaService personaService) {
        this.repository = repository;
        this.demoService = demoService;
        this.personaService = personaService;
    }

    @Transactional(readOnly = true)
    public List<AutorizacionDTO> listar() {
        return repository.findAllByOrderByIdArtistAppr().stream().map(AutorizacionDTO::of).toList();
    }

    @Transactional(readOnly = true)
    public AutorizacionDTO obtener(Integer id) {
        return AutorizacionDTO.of(buscar(id));
    }

    @Transactional(readOnly = true)
    public AutorizacionDTO obtenerPorDemo(Integer idDemo) {
        return repository.findByDemoIdDemo(idDemo).map(AutorizacionDTO::of)
                .orElseThrow(() -> new RecursoNoEncontradoException("El demo " + idDemo + " no tiene autorizacion"));
    }

    /** Cada demo tiene una sola autorizacion (UNIQUE id_demo): una segunda responde 409. */
    @Transactional
    public AutorizacionDTO crear(AutorizacionRequest req) {
        ArtistApproved a = new ArtistApproved();
        copiar(req, a);
        return AutorizacionDTO.of(repository.saveAndFlush(a));
    }

    @Transactional
    public AutorizacionDTO actualizar(Integer id, AutorizacionRequest req) {
        ArtistApproved a = buscar(id);
        copiar(req, a);
        return AutorizacionDTO.of(repository.saveAndFlush(a));
    }

    @Transactional
    public void eliminar(Integer id) {
        repository.delete(buscar(id));
    }

    private ArtistApproved buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Autorizacion", id));
    }

    /** Solo el artista dueno del demo puede autorizarlo. */
    private void copiar(AutorizacionRequest req, ArtistApproved a) {
        Demo demo = demoService.buscar(req.idDemo());
        Persona persona = personaService.buscar(req.idPersona());
        if (!demo.getArtista().getIdPersona().equals(persona.getIdPersona())) {
            throw new ReglaNegocioException("Solo el artista del demo puede registrar su autorizacion");
        }
        a.setDemo(demo);
        a.setPersona(persona);
        a.setAutorizado(req.autorizado());
        a.setFechaAutoriz(req.fechaAutoriz() != null ? req.fechaAutoriz() : LocalDate.now());
    }
}
