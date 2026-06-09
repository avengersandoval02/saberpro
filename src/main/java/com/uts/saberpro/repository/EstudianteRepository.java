package com.uts.saberpro.repository;

import com.uts.saberpro.model.Coordinador;
import com.uts.saberpro.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    List<Estudiante> findByCoordinador(Coordinador coordinador);

    List<Estudiante> findByCoordinadorAndActivoTrue(Coordinador coordinador);

    Optional<Estudiante> findByNumeroRegistro(String numeroRegistro);

    Optional<Estudiante> findByNumeroDocumento(String numeroDocumento);

    Optional<Estudiante> findByCorreo(String correo);

    @Query("SELECT e FROM Estudiante e WHERE e.coordinador = :coord AND " +
           "SIZE(e.resultados) > 0 AND e.activo = true")
    List<Estudiante> findConResultadosByCoordinador(@Param("coord") Coordinador coordinador);

    @Query("SELECT COUNT(e) FROM Estudiante e WHERE e.coordinador = :coord AND e.activo = true")
    long countActivosByCoordinador(@Param("coord") Coordinador coordinador);

    @Query("SELECT COUNT(e) FROM Estudiante e WHERE e.coordinador = :coord AND SIZE(e.resultados) > 0")
    long countConResultadosByCoordinador(@Param("coord") Coordinador coordinador);
}
