package com.ipn.mx.minimusic.bitacora.repository;

import com.ipn.mx.minimusic.bitacora.domain.LogEstado;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LogEstadoRepository extends JpaRepository<LogEstado, Integer> {

    /**
     * Registros mas recientes de cada demo (MAX(fecha_cambio) por id_demo).
     * Si dos registros de un demo comparten fecha, quien llama se queda con el de mayor id.
     */
    @EntityGraph(attributePaths = {"estado"})
    @Query("""
            select l from LogEstado l
            where l.fechaCambio = (select max(l2.fechaCambio) from LogEstado l2 where l2.demo = l.demo)""")
    List<LogEstado> ultimosDeCadaDemo();

    @EntityGraph(attributePaths = {"estado"})
    @Query("""
            select l from LogEstado l
            where l.demo.idDemo = :idDemo
            order by l.fechaCambio desc, l.idLog desc
            limit 1""")
    List<LogEstado> ultimoDelDemo(@Param("idDemo") Integer idDemo);

    @EntityGraph(attributePaths = {"estado", "persona", "demo"})
    @Query("""
            select l from LogEstado l
            where (:idDemo is null or l.demo.idDemo = :idDemo)
            order by l.demo.idDemo, l.fechaCambio, l.idLog""")
    List<LogEstado> historial(@Param("idDemo") Integer idDemo);

    long countByDemoIdDemo(Integer idDemo);
}
