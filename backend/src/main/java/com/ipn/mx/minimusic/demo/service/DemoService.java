package com.ipn.mx.minimusic.demo.service;

import com.ipn.mx.minimusic.archivo.domain.CategoriaArchivo;
import com.ipn.mx.minimusic.archivo.dto.ArchivoDTO;
import com.ipn.mx.minimusic.archivo.service.ArchivoService;
import com.ipn.mx.minimusic.bitacora.domain.LogEstado;
import com.ipn.mx.minimusic.bitacora.repository.LogEstadoRepository;
import com.ipn.mx.minimusic.bitacora.service.EstadoActualService;
import com.ipn.mx.minimusic.bitacora.service.Estados;
import com.ipn.mx.minimusic.catalogo.repository.EstadoRepository;
import com.ipn.mx.minimusic.catalogo.service.GeneroService;
import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import com.ipn.mx.minimusic.comun.ReglaNegocioException;
import com.ipn.mx.minimusic.contrato.repository.ContratoRepository;
import com.ipn.mx.minimusic.correo.service.NotificacionService;
import com.ipn.mx.minimusic.demo.domain.Demo;
import com.ipn.mx.minimusic.demo.dto.DemoDTO;
import com.ipn.mx.minimusic.demo.dto.DemoFormulario;
import com.ipn.mx.minimusic.demo.dto.DemoRequest;
import com.ipn.mx.minimusic.demo.repository.DemoRepository;
import com.ipn.mx.minimusic.persona.domain.Persona;
import com.ipn.mx.minimusic.persona.service.PersonaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Logica de negocio de los demos: alta (con su registro inicial "Pendiente" en la bitacora),
 * consulta con su estado actual, reemplazo de audio y portada, y baja con sus archivos.
 */
@Service
public class DemoService {

    private final DemoRepository repository;
    private final LogEstadoRepository logRepository;
    private final EstadoRepository estadoRepository;
    private final ContratoRepository contratoRepository;
    private final EstadoActualService estadoActual;
    private final GeneroService generoService;
    private final PersonaService personaService;
    private final ArchivoService archivoService;
    private final NotificacionService notificaciones;

    public DemoService(DemoRepository repository, LogEstadoRepository logRepository,
                       EstadoRepository estadoRepository, ContratoRepository contratoRepository,
                       EstadoActualService estadoActual, GeneroService generoService,
                       PersonaService personaService, ArchivoService archivoService,
                       NotificacionService notificaciones) {
        this.repository = repository;
        this.logRepository = logRepository;
        this.estadoRepository = estadoRepository;
        this.contratoRepository = contratoRepository;
        this.estadoActual = estadoActual;
        this.generoService = generoService;
        this.personaService = personaService;
        this.archivoService = archivoService;
        this.notificaciones = notificaciones;
    }

    /**
     * Lista los demos con su estado actual. Todos los filtros son opcionales.
     *
     * @param estado    nombre del estado actual (Pendiente, En revision, Aprobado, Rechazado)
     * @param idGenero  genero musical
     * @param idPersona artista
     */
    @Transactional(readOnly = true)
    public List<DemoDTO> listar(String estado, Integer idGenero, Integer idPersona) {
        Map<Integer, LogEstado> ultimos = estadoActual.deTodos();
        return repository.listarConRelaciones().stream()
                .filter(d -> idGenero == null || d.getGenero().getIdGenero().equals(idGenero))
                .filter(d -> idPersona == null || d.getArtista().getIdPersona().equals(idPersona))
                .map(d -> DemoDTO.of(d, ultimos.get(d.getIdDemo())))
                .filter(d -> estado == null || estado.isBlank() || estado.equalsIgnoreCase(d.estadoActual()))
                .toList();
    }

    @Transactional(readOnly = true)
    public DemoDTO obtener(Integer id) {
        Demo d = buscar(id);
        return DemoDTO.of(d, estadoActual.deDemo(id).orElse(null));
    }

    /**
     * Registra el demo, crea su primer registro en la bitacora (Pendiente) y avisa al artista por correo.
     */
    @Transactional
    public DemoDTO crear(DemoRequest req) {
        Demo d = new Demo();
        copiar(req, d);
        if (d.getFechaSubida() == null) {
            d.setFechaSubida(LocalDate.now());
        }
        d = repository.save(d);

        LogEstado log = new LogEstado();
        log.setDemo(d);
        log.setPersona(d.getArtista());
        log.setEstado(estadoRepository.findByNombreEstadoIgnoreCase(Estados.PENDIENTE)
                .orElseThrow(() -> new IllegalStateException("Falta el estado 'Pendiente' en el catalogo")));
        log.setFechaCambio(LocalDateTime.now());
        log.setObservaciones("Demo recibido, en espera de asignacion");
        logRepository.save(log);

        Persona artista = d.getArtista();
        notificaciones.demoRecibido(artista.getEmail(), artista.getNombreVisible(), d.getIdDemo(), d.getNombreDemo());
        return DemoDTO.of(d, log);
    }

    /**
     * Alta completa desde un formulario: guarda la pista .mp3 y la portada y despues el demo.
     * Todo ocurre en una transaccion: si algo falla no quedan archivos sueltos.
     */
    @Transactional
    public DemoDTO subir(DemoFormulario form, MultipartFile audio, MultipartFile portada) {
        ArchivoDTO a = archivoService.guardar(audio, CategoriaArchivo.AUDIO);
        String portadaUrl = portada == null || portada.isEmpty() ? null
                : archivoService.guardar(portada, CategoriaArchivo.PORTADA).url();
        return crear(form.conArchivos(a.url(), portadaUrl));
    }

    @Transactional
    public DemoDTO actualizar(Integer id, DemoRequest req) {
        Demo d = buscar(id);
        String audioAnterior = d.getDirLink();
        String portadaAnterior = d.getPortadaLink();
        copiar(req, d);
        if (d.getFechaSubida() == null) {
            d.setFechaSubida(LocalDate.now());
        }
        if (!d.getDirLink().equals(audioAnterior)) {
            archivoService.eliminarPorUrl(audioAnterior);
        }
        if (portadaAnterior != null && !portadaAnterior.equals(d.getPortadaLink())) {
            archivoService.eliminarPorUrl(portadaAnterior);
        }
        return DemoDTO.of(d, estadoActual.deDemo(id).orElse(null));
    }

    /** Reemplaza la pista de audio del demo y borra la anterior. */
    @Transactional
    public DemoDTO cambiarAudio(Integer id, MultipartFile audio) {
        Demo d = buscar(id);
        ArchivoDTO nuevo = archivoService.guardar(audio, CategoriaArchivo.AUDIO);
        archivoService.eliminarPorUrl(d.getDirLink());
        d.setDirLink(nuevo.url());
        return DemoDTO.of(d, estadoActual.deDemo(id).orElse(null));
    }

    /** Pone o reemplaza la portada del demo y borra la anterior. */
    @Transactional
    public DemoDTO cambiarPortada(Integer id, MultipartFile portada) {
        Demo d = buscar(id);
        ArchivoDTO nueva = archivoService.guardar(portada, CategoriaArchivo.PORTADA);
        archivoService.eliminarPorUrl(d.getPortadaLink());
        d.setPortadaLink(nueva.url());
        return DemoDTO.of(d, estadoActual.deDemo(id).orElse(null));
    }

    /**
     * Elimina el demo. La base de datos borra en cascada su bitacora, autorizacion y contrato;
     * aqui se borran tambien sus archivos (audio, portada y PDFs del contrato).
     */
    @Transactional
    public void eliminar(Integer id) {
        Demo d = buscar(id);
        contratoRepository.findByDemoIdDemo(id).ifPresent(c -> {
            archivoService.eliminarPorUrl(c.getUrlContratoG());
            archivoService.eliminarPorUrl(c.getUrlContratoF());
            contratoRepository.delete(c); // el contrato quedo cargado en la sesion: se borra antes que el demo
        });
        archivoService.eliminarPorUrl(d.getDirLink());
        archivoService.eliminarPorUrl(d.getPortadaLink());
        repository.delete(d);
        repository.flush();
    }

    @Transactional(readOnly = true)
    public Demo buscar(Integer id) {
        return repository.buscarConRelaciones(id).orElseThrow(() -> new RecursoNoEncontradoException("Demo", id));
    }

    private void copiar(DemoRequest req, Demo d) {
        Persona artista = personaService.buscar(req.idPersona());
        if (!Estados.ROL_ARTISTA.equalsIgnoreCase(artista.getRol().getNombreRol())) {
            throw new ReglaNegocioException("La persona " + req.idPersona() + " no tiene el rol de Artista");
        }
        d.setNombreDemo(req.nombreDemo().trim());
        d.setAlbum(req.album() == null || req.album().isBlank() ? null : req.album().trim());
        d.setNPista(req.nPista());
        d.setNDisco(req.nDisco());
        d.setAnio(req.anio());
        d.setFechaSubida(req.fechaSubida() != null ? req.fechaSubida() : d.getFechaSubida());
        d.setBpm(req.bpm());
        d.setDirLink(req.dirLink().trim());
        d.setPortadaLink(req.portadaLink() == null || req.portadaLink().isBlank() ? null : req.portadaLink().trim());
        d.setCompartir(Boolean.TRUE.equals(req.compartir()));
        d.setGenero(generoService.buscar(req.idGenero()));
        d.setArtista(artista);
    }
}
