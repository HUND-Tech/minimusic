package com.ipn.mx.minimusic.catalogo.repository;

import com.ipn.mx.minimusic.catalogo.domain.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    Optional<Rol> findByNombreRolIgnoreCase(String nombre);
}
