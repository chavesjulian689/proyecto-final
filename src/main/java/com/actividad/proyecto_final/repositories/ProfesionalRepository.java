package com.actividad.proyecto_final.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.actividad.proyecto_final.entities.Profesional;

@Repository
public interface ProfesionalRepository extends JpaRepository<Profesional, Long> {

}
