package com.ipn.mx.minimusic.demo.repository;

import com.ipn.mx.minimusic.demo.domain.Demo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DemoRepository extends JpaRepository<Demo, Integer> {

    @EntityGraph(attributePaths = {"genero", "artista"})
    @Query("select d from Demo d order by d.idDemo")
    List<Demo> listarConRelaciones();

    @EntityGraph(attributePaths = {"genero", "artista", "artista.rol"})
    @Query("select d from Demo d where d.idDemo = :id")
    Optional<Demo> buscarConRelaciones(Integer id);
}
