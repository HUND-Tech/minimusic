package com.ipn.mx.minimusic.autorizacion.repository;

import com.ipn.mx.minimusic.autorizacion.domain.ArtistApproved;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArtistApprovedRepository extends JpaRepository<ArtistApproved, Integer> {

    @EntityGraph(attributePaths = {"demo", "persona"})
    List<ArtistApproved> findAllByOrderByIdArtistAppr();

    @EntityGraph(attributePaths = {"demo", "persona"})
    Optional<ArtistApproved> findByDemoIdDemo(Integer idDemo);
}
