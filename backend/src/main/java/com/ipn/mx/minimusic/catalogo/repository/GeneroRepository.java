package com.ipn.mx.minimusic.catalogo.repository;

import com.ipn.mx.minimusic.catalogo.domain.Genero;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GeneroRepository extends JpaRepository<Genero, Integer> {

    Optional<Genero> findByNombreGeneroIgnoreCase(String nombre);
}
