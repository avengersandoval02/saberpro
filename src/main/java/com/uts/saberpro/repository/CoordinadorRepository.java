package com.uts.saberpro.repository;

import com.uts.saberpro.model.Coordinador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CoordinadorRepository extends JpaRepository<Coordinador, Long> {
    Optional<Coordinador> findByCorreo(String correo);
    List<Coordinador> findByActivoTrue();
    List<Coordinador> findByAreaAsignada(String area);
}
