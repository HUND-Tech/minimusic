package com.ipn.mx.minimusic.archivo.service;

import com.ipn.mx.minimusic.archivo.domain.Archivo;
import com.ipn.mx.minimusic.archivo.domain.CategoriaArchivo;
import com.ipn.mx.minimusic.archivo.dto.ArchivoDTO;
import com.ipn.mx.minimusic.archivo.repository.ArchivoRepository;
import com.ipn.mx.minimusic.comun.RecursoNoEncontradoException;
import com.ipn.mx.minimusic.correo.dto.Adjunto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Procesa, valida, guarda y recupera archivos.
 * <p>
 * El tipo se comprueba leyendo los primeros bytes del contenido ("numero magico"), asi un archivo
 * renombrado a .mp3 o .jpg que en realidad es otra cosa se rechaza.
 */
@Service
public class ArchivoService {

    private static final long MB = 1024 * 1024;
    private static final Pattern URL_ARCHIVO = Pattern.compile("^/api/archivos/(\\d+)$");

    private final ArchivoRepository repository;

    public ArchivoService(ArchivoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ArchivoDTO guardar(MultipartFile multipart, CategoriaArchivo categoria) {
        if (multipart == null || multipart.isEmpty()) {
            throw new IllegalArgumentException("El archivo es obligatorio y no puede estar vacio");
        }
        byte[] datos;
        try {
            datos = multipart.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo recibido", e);
        }
        return guardar(datos, nombreSeguro(multipart.getOriginalFilename()), categoria);
    }

    /** Guarda contenido generado por el propio sistema (por ejemplo, el PDF de un contrato). */
    @Transactional
    public ArchivoDTO guardar(byte[] datos, String nombre, CategoriaArchivo categoria) {
        String tipo = validar(datos, nombre, categoria);
        Archivo a = new Archivo();
        a.setNombreOriginal(nombre);
        a.setTipoMime(tipo);
        a.setTamanioBytes((long) datos.length);
        a.setCategoria(categoria);
        a.setDatos(datos);
        a.setFechaSubida(LocalDateTime.now());
        a = repository.save(a);
        return new ArchivoDTO(a.getIdArchivo(), a.getNombreOriginal(), a.getTipoMime(), a.getTamanioBytes(),
                a.getCategoria(), a.getFechaSubida());
    }

    @Transactional(readOnly = true)
    public List<ArchivoDTO> listar(CategoriaArchivo categoria) {
        return repository.listarInfo(categoria);
    }

    @Transactional(readOnly = true)
    public Archivo obtener(Integer id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Archivo", id));
    }

    @Transactional
    public void eliminar(Integer id) {
        repository.delete(obtener(id));
    }

    /**
     * Borra el archivo al que apunta una URL "/api/archivos/{id}" (si es de ese tipo y existe).
     * Se usa al reemplazar la pista o la portada de un demo, para no dejar binarios huerfanos.
     */
    @Transactional
    public void eliminarPorUrl(String url) {
        idDesdeUrl(url).ifPresent(id -> repository.findById(id).ifPresent(repository::delete));
    }

    /** Carga un archivo guardado, a partir de su URL, para adjuntarlo a un correo. */
    @Transactional(readOnly = true)
    public Optional<Adjunto> leerAdjunto(String url) {
        return idDesdeUrl(url).flatMap(repository::findById)
                .map(a -> new Adjunto(a.getNombreOriginal(), a.getTipoMime(), a.getDatos()));
    }

    public static Optional<Integer> idDesdeUrl(String url) {
        if (url == null) {
            return Optional.empty();
        }
        Matcher m = URL_ARCHIVO.matcher(url);
        return m.matches() ? Optional.of(Integer.valueOf(m.group(1))) : Optional.empty();
    }

    /** Valida tamano y formato segun la categoria y devuelve el tipo MIME detectado. */
    private static String validar(byte[] d, String nombre, CategoriaArchivo categoria) {
        String ext = extension(nombre);
        return switch (categoria) {
            case AUDIO -> {
                limite(d, 20, "La pista de audio");
                if (!"mp3".equals(ext) || !esMp3(d)) {
                    throw new IllegalArgumentException("La pista debe ser un archivo de audio .mp3 valido");
                }
                yield "audio/mpeg";
            }
            case PORTADA -> {
                limite(d, 5, "La portada");
                String tipo = tipoImagen(d);
                if (tipo == null) {
                    throw new IllegalArgumentException("La portada debe ser una imagen JPG, PNG o WEBP");
                }
                yield tipo;
            }
            case CONTRATO -> {
                limite(d, 10, "El contrato");
                if (!empiezaCon(d, 0, "%PDF".getBytes())) {
                    throw new IllegalArgumentException("El contrato debe ser un documento PDF");
                }
                yield "application/pdf";
            }
            case OTRO -> {
                limite(d, 10, "El archivo");
                if (empiezaCon(d, 0, "%PDF".getBytes())) {
                    yield "application/pdf";
                }
                String img = tipoImagen(d);
                yield img != null ? img : esMp3(d) ? "audio/mpeg" : "application/octet-stream";
            }
        };
    }

    private static void limite(byte[] d, long megas, String que) {
        if (d.length > megas * MB) {
            throw new IllegalArgumentException(que + " no puede superar " + megas + " MB");
        }
    }

    /** MP3: etiqueta ID3 al inicio o una cabecera de trama MPEG (11 bits de sincronia en 1). */
    static boolean esMp3(byte[] d) {
        if (empiezaCon(d, 0, "ID3".getBytes())) {
            return true;
        }
        return d.length > 2 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xE0) == 0xE0;
    }

    static String tipoImagen(byte[] d) {
        if (d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (empiezaCon(d, 0, new byte[]{(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'})) {
            return "image/png";
        }
        if (empiezaCon(d, 0, "RIFF".getBytes()) && empiezaCon(d, 8, "WEBP".getBytes())) {
            return "image/webp";
        }
        return null;
    }

    private static boolean empiezaCon(byte[] d, int desde, byte[] firma) {
        if (d.length < desde + firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if (d[desde + i] != firma[i]) {
                return false;
            }
        }
        return true;
    }

    private static String extension(String nombre) {
        String ext = StringUtils.getFilenameExtension(nombre);
        return ext == null ? "" : ext.toLowerCase();
    }

    /** Quita rutas y caracteres conflictivos del nombre que envia el cliente. */
    static String nombreSeguro(String original) {
        String nombre = StringUtils.getFilename(original == null ? "" : original.replace('\\', '/'));
        nombre = nombre == null ? "" : nombre.replaceAll("[^\\w.\\- ()]", "_").trim();
        if (nombre.isEmpty()) {
            nombre = "archivo";
        }
        return nombre.length() > 200 ? nombre.substring(nombre.length() - 200) : nombre;
    }
}
