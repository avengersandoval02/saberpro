package com.uts.saberpro.repository;

import com.uts.saberpro.model.Estudiante;
import com.uts.saberpro.model.ResultadoSaberPro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResultadoSaberProRepository extends JpaRepository<ResultadoSaberPro, Long> {

    List<ResultadoSaberPro> findByEstudianteOrderByFechaExamenDesc(Estudiante estudiante);

    Optional<ResultadoSaberPro> findFirstByEstudianteOrderByFechaExamenDesc(Estudiante estudiante);

    @Query("SELECT r FROM ResultadoSaberPro r WHERE r.estudiante.coordinador.id = :coordId " +
           "ORDER BY r.puntajeGlobal DESC")
    List<ResultadoSaberPro> findByCoordinadorId(@Param("coordId") Long coordId);

    @Query("SELECT r FROM ResultadoSaberPro r WHERE r.estudiante.coordinador.id = :coordId " +
           "AND r.estudiante.programa = :programa ORDER BY r.puntajeGlobal DESC")
    List<ResultadoSaberPro> findByCoordinadorIdAndPrograma(@Param("coordId") Long coordId,
                                                           @Param("programa") String programa);

    @Query("SELECT r FROM ResultadoSaberPro r WHERE r.estudiante.coordinador.id = :coordId " +
           "AND r.becaDerechosGrado > 0 ORDER BY r.puntajeGlobal DESC")
    List<ResultadoSaberPro> findBeneficiadosByCoordinador(@Param("coordId") Long coordId);
}
