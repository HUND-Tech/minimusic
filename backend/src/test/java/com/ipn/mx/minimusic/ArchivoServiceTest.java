package com.ipn.mx.minimusic;

import com.ipn.mx.minimusic.archivo.domain.Archivo;
import com.ipn.mx.minimusic.archivo.domain.CategoriaArchivo;
import com.ipn.mx.minimusic.archivo.dto.ArchivoDTO;
import com.ipn.mx.minimusic.archivo.repository.ArchivoRepository;
import com.ipn.mx.minimusic.archivo.service.ArchivoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de la validacion de archivos (formato por contenido y tamano).
 */
class ArchivoServiceTest {

    private static final byte[] MP3 = concat("ID3".getBytes(), new byte[64]);
    private static final byte[] PNG = concat(new byte[]{(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'}, new byte[32]);

    private ArchivoRepository repository;
    private ArchivoService service;

    @BeforeEach
    void preparar() {
        repository = mock(ArchivoRepository.class);
        when(repository.save(any(Archivo.class))).thenAnswer(inv -> {
            Archivo a = inv.getArgument(0);
            a.setIdArchivo(10);
            return a;
        });
        service = new ArchivoService(repository);
    }

    @Test
    void aceptaMp3YDevuelveSuUrl() {
        ArchivoDTO dto = service.guardar(new MockMultipartFile("audio", "pista.mp3", "audio/mpeg", MP3),
                CategoriaArchivo.AUDIO);

        assertThat(dto.tipoMime()).isEqualTo("audio/mpeg");
        assertThat(dto.url()).isEqualTo("/api/archivos/10");
        assertThat(dto.tamanioBytes()).isEqualTo(MP3.length);
    }

    @Test
    void rechazaTextoRenombradoComoMp3() {
        var falso = new MockMultipartFile("audio", "pista.mp3", "audio/mpeg", "no soy audio".getBytes());

        assertThatThrownBy(() -> service.guardar(falso, CategoriaArchivo.AUDIO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(".mp3");
        verify(repository, never()).save(any());
    }

    @Test
    void detectaElTipoDeImagenPorSuContenido() {
        // El cliente dice que es JPEG, pero el contenido es PNG: se guarda como PNG
        ArchivoDTO dto = service.guardar(new MockMultipartFile("portada", "cover.jpg", "image/jpeg", PNG),
                CategoriaArchivo.PORTADA);

        assertThat(dto.tipoMime()).isEqualTo("image/png");
    }

    @Test
    void rechazaPortadaDeMasDe5Mb() {
        byte[] grande = concat(PNG, new byte[5 * 1024 * 1024]);

        assertThatThrownBy(() -> service.guardar(grande, "cover.png", CategoriaArchivo.PORTADA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("5 MB");
    }

    @Test
    void limpiaRutasDelNombreOriginal() {
        ArchivoDTO dto = service.guardar(new MockMultipartFile("audio", "..\\..\\etc/pista<1>.mp3", "audio/mpeg", MP3),
                CategoriaArchivo.AUDIO);

        assertThat(dto.nombreOriginal()).isEqualTo("pista_1_.mp3");
    }

    @Test
    void obtieneElIdDeUnaUrlDelApi() {
        assertThat(ArchivoService.idDesdeUrl("/api/archivos/42")).contains(42);
        assertThat(ArchivoService.idDesdeUrl("/demos/luz_neon.mp3")).isEmpty();
        assertThat(ArchivoService.idDesdeUrl(null)).isEqualTo(Optional.empty());
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] r = new byte[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }
}
