package com.ipn.mx.minimusic.persona.repository;

import com.ipn.mx.minimusic.persona.domain.Persona;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PersonaRepository extends JpaRepository<Persona, Integer> {

    /** Lista personas con su rol cargado; si idRol es null devuelve todas. */
    @EntityGraph(attributePaths = {"rol", "direccion"})
    @Query("select p from Persona p where (:idRol is null or p.rol.idRol = :idRol) order by p.idPersona")
    List<Persona> buscar(@Param("idRol") Integer idRol);
}
