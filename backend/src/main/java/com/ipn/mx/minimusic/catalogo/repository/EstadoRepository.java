package com.ipn.mx.minimusic.catalogo.repository;

import com.ipn.mx.minimusic.catalogo.domain.Estado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoRepository extends JpaRepository<Estado, Integer> {

    Optional<Estado> findByNombreEstadoIgnoreCase(String nombre);
}
