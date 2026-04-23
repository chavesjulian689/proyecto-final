package com.actividad.proyecto_final.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.actividad.proyecto_final.entities.HorarioDisponible;

@Repository
public interface HorarioRepository extends JpaRepository<HorarioDisponible, Long> {
    List<HorarioDisponible> findByProfesionalId(Long profesionalId);
}