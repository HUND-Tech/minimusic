package com.ipn.mx.minimusic.auth.repository;

import com.ipn.mx.minimusic.auth.domain.LoginSys;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoginSysRepository extends JpaRepository<LoginSys, Integer> {

    @EntityGraph(attributePaths = {"persona", "persona.rol"})
    Optional<LoginSys> findByUsuarioIgnoreCase(String usuario);

    @EntityGraph(attributePaths = {"persona"})
    List<LoginSys> findAllByOrderByIdLogin();
}
