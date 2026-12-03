package com.ipn.mx.minimusic.bitacora.service;

import com.ipn.mx.minimusic.archivo.service.ArchivoService;
import com.ipn.mx.minimusic.bitacora.domain.LogEstado;
import com.ipn.mx.minimusic.bitacora.dto.LogEstadoDTO;
import com.ipn.mx.minimusic.bitacora.dto.LogEstadoRequest;
import com.ipn.mx.minimusic.bitacora.repository.LogEstadoRepository;
import com.ipn.mx.minimusic.catalogo.domain.Estado;
import com.ipn.mx.minimusic.catalogo.service.EstadoService;
import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import com.ipn.mx.minimusic.comun.ReglaNegocioException;
import com.ipn.mx.minimusic.contrato.repository.ContratoRepository;
import com.ipn.mx.minimusic.contrato.service.ContratoService;
import com.ipn.mx.minimusic.correo.dto.Adjunto;
import com.ipn.mx.minimusic.correo.dto.RespuestaCorreoDTO;
import com.ipn.mx.minimusic.correo.service.NotificacionService;
import com.ipn.mx.minimusic.demo.domain.Demo;
import com.ipn.mx.minimusic.demo.service.DemoService;
import com.ipn.mx.minimusic.persona.domain.Persona;
import com.ipn.mx.minimusic.persona.service.PersonaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Bitacora de estados: cada evaluacion de un demo agrega un registro. Al aprobar un demo se genera
 * su contrato y se envia por correo al artista; en cualquier otro cambio se le avisa del nuevo estado.
 */
@Service
public class BitacoraService {

    private final LogEstadoRepository repository;
    private final DemoService demoService;
    private final PersonaService personaService;
    private final EstadoService estadoService;
    private final EstadoActualService estadoActual;
    private final ContratoService contratoService;
    private final ContratoRepository contratoRepository;
    private final NotificacionService notificaciones;
    private final ArchivoService archivoService;

    public BitacoraService(LogEstadoRepository repository, DemoService demoService, PersonaService personaService,
                           EstadoService estadoService, EstadoActualService estadoActual,
                           ContratoService contratoService, ContratoRepository contratoRepository,
                           NotificacionService notificaciones, ArchivoService archivoService) {
        this.repository = repository;
        this.demoService = demoService;
        this.personaService = personaService;
        this.estadoService = estadoService;
        this.estadoActual = estadoActual;
        this.contratoService = contratoService;
        this.contratoRepository = contratoRepository;
        this.notificaciones = notificaciones;
        this.archivoService = archivoService;
    }

    /** Historial completo o el de un demo, en orden cronologico. */
    @Transactional(readOnly = true)
    public List<LogEstadoDTO> listar(Integer idDemo) {
        if (idDemo != null) {
            demoService.buscar(idDemo); // 404 si el demo no existe
        }
        return repository.historial(idDemo).stream().map(LogEstadoDTO::of).toList();
    }

    @Transactional(readOnly = true)
    public LogEstadoDTO obtener(Integer id) {
        return LogEstadoDTO.of(buscar(id));
    }

    /**
     * Registra un cambio de estado.
     * Reglas: solo el personal del sello evalua (no los artistas) y el estado debe ser distinto al actual.
     */
    @Transactional
    public LogEstadoDTO registrar(LogEstadoRequest req) {
        Demo demo = demoService.buscar(req.idDemo());
        Persona responsable = personaService.buscar(req.idPersona());
        Estado estado = estadoService.buscar(req.idEstado());

        if (Estados.ROL_ARTISTA.equalsIgnoreCase(responsable.getRol().getNombreRol())) {
            throw new ReglaNegocioException("Un artista no puede cambiar el estado de un demo");
        }
        String actual = estadoActual.nombreDe(demo.getIdDemo());
        if (estado.getNombreEstado().equalsIgnoreCase(actual)) {
            throw new ReglaNegocioException("El demo ya esta en estado " + actual);
        }

        LogEstado log = new LogEstado();
        log.setDemo(demo);
        log.setPersona(responsable);
        log.setEstado(estado);
        log.setObservaciones(vacioANulo(req.observaciones()));
        log.setFechaCambio(LocalDateTime.now());
        log = repository.save(log);

        // Al aprobar se genera el contrato (si aun no existe) y viaja adjunto en el correo
        Adjunto contrato = null;
        if (Estados.APROBADO.equalsIgnoreCase(estado.getNombreEstado())
                && contratoRepository.findByDemoIdDemo(demo.getIdDemo()).isEmpty()) {
            contrato = contratoService.generar(demo.getIdDemo());
        }

        Persona artista = demo.getArtista();
        notificaciones.cambioDeEstado(artista.getEmail(), artista.getNombreVisible(), demo.getIdDemo(),
                demo.getNombreDemo(), estado.getNombreEstado(), log.getObservaciones(),
                responsable.getNombreCompleto(), contrato);
        return LogEstadoDTO.of(log);
    }

    /** Corrige las observaciones o el estado de un registro (no reenvia notificaciones). */
    @Transactional
    public LogEstadoDTO actualizar(Integer id, LogEstadoRequest req) {
        LogEstado log = buscar(id);
        if (!log.getDemo().getIdDemo().equals(req.idDemo())) {
            throw new ReglaNegocioException("No se puede mover un registro a otro demo");
        }
        log.setPersona(personaService.buscar(req.idPersona()));
        log.setEstado(estadoService.buscar(req.idEstado()));
        log.setObservaciones(vacioANulo(req.observaciones()));
        return LogEstadoDTO.of(log);
    }

    /** Un demo siempre conserva al menos un registro, porque de ahi se obtiene su estado. */
    @Transactional
    public void eliminar(Integer id) {
        LogEstado log = buscar(id);
        if (repository.countByDemoIdDemo(log.getDemo().getIdDemo()) <= 1) {
            throw new ReglaNegocioException("No se puede eliminar el unico registro del demo");
        }
        repository.delete(log);
    }

    /**
     * Vuelve a enviar al artista, de forma sincrona, el aviso del estado actual del demo.
     * Si esta aprobado y tiene contrato generado por el sistema, lo adjunta.
     */
    @Transactional(readOnly = true)
    public RespuestaCorreoDTO reenviarNotificacion(Integer idDemo) {
        Demo demo = demoService.buscar(idDemo);
        LogEstado ultimo = estadoActual.deDemo(idDemo)
                .orElseThrow(() -> new ReglaNegocioException("El demo no tiene registros en la bitacora"));
        LogEstado completo = buscar(ultimo.getIdLog());
        Adjunto contrato = Estados.APROBADO.equalsIgnoreCase(completo.getEstado().getNombreEstado())
                ? contratoRepository.findByDemoIdDemo(idDemo).flatMap(c -> archivoService.leerAdjunto(c.getUrlContratoG())).orElse(null)
                : null;
        Persona artista = demo.getArtista();
        notificaciones.cambioDeEstadoAhora(artista.getEmail(), artista.getNombreVisible(), idDemo,
                demo.getNombreDemo(), completo.getEstado().getNombreEstado(), completo.getObservaciones(),
                completo.getPersona().getNombreCompleto(), contrato);
        return new RespuestaCorreoDTO("Correo enviado correctamente", artista.getEmail(),
                "Tu demo \"" + demo.getNombreDemo() + "\" ahora esta: " + completo.getEstado().getNombreEstado(),
                contrato == null ? null : contrato.nombre(), LocalDateTime.now());
    }

    private LogEstado buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Registro de bitacora", id));
    }

    private static String vacioANulo(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
