package com.ipn.mx.minimusic.archivo.repository;

import com.ipn.mx.minimusic.archivo.domain.Archivo;
import com.ipn.mx.minimusic.archivo.domain.CategoriaArchivo;
import com.ipn.mx.minimusic.archivo.dto.ArchivoDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArchivoRepository extends JpaRepository<Archivo, Integer> {

    /** Lista los metadatos sin leer la columna binaria. */
    @Query("""
            select new com.ipn.mx.minimusic.archivo.dto.ArchivoDTO(
                a.idArchivo, a.nombreOriginal, a.tipoMime, a.tamanioBytes, a.categoria, a.fechaSubida)
            from Archivo a
            where (:categoria is null or a.categoria = :categoria)
            order by a.idArchivo desc""")
    List<ArchivoDTO> listarInfo(@Param("categoria") CategoriaArchivo categoria);
}
