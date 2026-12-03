package com.ipn.mx.minimusic.contrato.repository;

import com.ipn.mx.minimusic.contrato.domain.Contrato;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContratoRepository extends JpaRepository<Contrato, Integer> {

    @EntityGraph(attributePaths = {"demo", "demo.artista"})
    Optional<Contrato> findByDemoIdDemo(Integer idDemo);

    @EntityGraph(attributePaths = {"demo", "demo.artista"})
    List<Contrato> findAllByOrderByIdContrato();
}
