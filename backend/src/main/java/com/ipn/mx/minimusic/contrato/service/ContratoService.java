package com.ipn.mx.minimusic.contrato.service;

import com.ipn.mx.minimusic.archivo.domain.CategoriaArchivo;
import com.ipn.mx.minimusic.archivo.dto.ArchivoDTO;
import com.ipn.mx.minimusic.archivo.service.ArchivoService;
import com.ipn.mx.minimusic.bitacora.service.EstadoActualService;
import com.ipn.mx.minimusic.bitacora.service.Estados;
import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import com.ipn.mx.minimusic.comun.ReglaNegocioException;
import com.ipn.mx.minimusic.contrato.domain.Contrato;
import com.ipn.mx.minimusic.contrato.dto.ContratoDTO;
import com.ipn.mx.minimusic.contrato.dto.ContratoRequest;
import com.ipn.mx.minimusic.contrato.repository.ContratoRepository;
import com.ipn.mx.minimusic.correo.dto.Adjunto;
import com.ipn.mx.minimusic.demo.domain.Demo;
import com.ipn.mx.minimusic.demo.repository.DemoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Contratos de los demos aprobados: generacion del PDF, carga de la version firmada y CRUD.
 */
@Service
public class ContratoService {

    private final ContratoRepository repository;
    private final DemoRepository demoRepository;
    private final EstadoActualService estadoActual;
    private final ArchivoService archivoService;
    private final ContratoPdf pdf;

    public ContratoService(ContratoRepository repository, DemoRepository demoRepository,
                           EstadoActualService estadoActual, ArchivoService archivoService, ContratoPdf pdf) {
        this.repository = repository;
        this.demoRepository = demoRepository;
        this.estadoActual = estadoActual;
        this.archivoService = archivoService;
        this.pdf = pdf;
    }

    @Transactional(readOnly = true)
    public List<ContratoDTO> listar() {
        return repository.findAllByOrderByIdContrato().stream().map(ContratoDTO::of).toList();
    }

    @Transactional(readOnly = true)
    public ContratoDTO obtener(Integer id) {
        return ContratoDTO.of(buscar(id));
    }

    @Transactional(readOnly = true)
    public ContratoDTO obtenerPorDemo(Integer idDemo) {
        return repository.findByDemoIdDemo(idDemo).map(ContratoDTO::of)
                .orElseThrow(() -> new RecursoNoEncontradoException("El demo " + idDemo + " no tiene contrato"));
    }

    /**
     * Genera el PDF del contrato de un demo aprobado y lo registra.
     *
     * @return el PDF generado, listo para adjuntarlo a un correo
     */
    @Transactional
    public Adjunto generar(Integer idDemo) {
        Demo demo = demoRepository.buscarConRelaciones(idDemo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Demo", idDemo));
        if (!Estados.APROBADO.equalsIgnoreCase(estadoActual.nombreDe(idDemo))) {
            throw new ReglaNegocioException("Solo se genera contrato para demos en estado Aprobado");
        }
        if (repository.findByDemoIdDemo(idDemo).isPresent()) {
            throw new ReglaNegocioException("El demo " + idDemo + " ya tiene contrato");
        }
        byte[] contenido = pdf.generar(demo, demo.getArtista());
        String nombre = "contrato_demo_" + idDemo + ".pdf";
        ArchivoDTO archivo = archivoService.guardar(contenido, nombre, CategoriaArchivo.CONTRATO);

        Contrato c = new Contrato();
        c.setDemo(demo);
        c.setUrlContratoG(archivo.url());
        repository.save(c);
        return new Adjunto(nombre, "application/pdf", contenido);
    }

    @Transactional
    public ContratoDTO generarYDevolver(Integer idDemo) {
        generar(idDemo);
        return obtenerPorDemo(idDemo);
    }

    /** El artista sube el contrato firmado (PDF); reemplaza al firmado anterior si existia. */
    @Transactional
    public ContratoDTO subirFirmado(Integer idContrato, MultipartFile archivo) {
        Contrato c = buscar(idContrato);
        ArchivoDTO nuevo = archivoService.guardar(archivo, CategoriaArchivo.CONTRATO);
        archivoService.eliminarPorUrl(c.getUrlContratoF());
        c.setUrlContratoF(nuevo.url());
        return ContratoDTO.of(c);
    }

    @Transactional
    public ContratoDTO crear(ContratoRequest req) {
        Contrato c = new Contrato();
        c.setDemo(demoRepository.buscarConRelaciones(req.idDemo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Demo", req.idDemo())));
        copiar(req, c);
        return ContratoDTO.of(repository.saveAndFlush(c));
    }

    @Transactional
    public ContratoDTO actualizar(Integer id, ContratoRequest req) {
        Contrato c = buscar(id);
        if (!c.getDemo().getIdDemo().equals(req.idDemo())) {
            throw new ReglaNegocioException("No se puede cambiar el demo de un contrato");
        }
        copiar(req, c);
        return ContratoDTO.of(repository.saveAndFlush(c));
    }

    @Transactional
    public void eliminar(Integer id) {
        Contrato c = buscar(id);
        archivoService.eliminarPorUrl(c.getUrlContratoG());
        archivoService.eliminarPorUrl(c.getUrlContratoF());
        repository.delete(c);
    }

    private Contrato buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Contrato", id));
    }

    private static void copiar(ContratoRequest req, Contrato c) {
        c.setUrlContratoG(req.urlContratoG().trim());
        c.setUrlContratoF(req.urlContratoF() == null || req.urlContratoF().isBlank() ? null : req.urlContratoF().trim());
    }
}
