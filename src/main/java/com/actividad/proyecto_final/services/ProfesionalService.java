package com.actividad.proyecto_final.services;

import java.util.List;
import org.springframework.stereotype.Service;
import com.actividad.proyecto_final.entities.Profesional;
import com.actividad.proyecto_final.entities.Servicios;
import com.actividad.proyecto_final.repositories.ProfesionalRepository;
import com.actividad.proyecto_final.repositories.ServicioRepository;

@Service
public class ProfesionalService {
    private final ProfesionalRepository profesionalRepository;
    private final ServicioRepository servicioRepository;

    public ProfesionalService(ProfesionalRepository profesionalRepository, ServicioRepository servicioRepository) {
        this.profesionalRepository = profesionalRepository;
        this.servicioRepository = servicioRepository;
    }

    public List<Profesional> listarTodos() {
        return profesionalRepository.findAll();
    }

    public Profesional guardar(Profesional profesional) {
        // Validación: El nombre no puede ser nulo o vacío
        if (profesional.getNombre() == null || profesional.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre del profesional es obligatorio");
        }

        // Validación: El estado debe ser coherente (ej: ACTIVO o INACTIVO)
        if (profesional.getEstado() == null || (!profesional.getEstado().equalsIgnoreCase("ACTIVO") && !profesional.getEstado().equalsIgnoreCase("INACTIVO"))) {
            throw new RuntimeException("El estado debe ser ACTIVO o INACTIVO");
        }

        // Si estamos actualizando y no se enviaron servicios, 
        // podríamos querer mantener los que ya tenía en lugar de borrarlos.
        // Pero si es una creación, simplemente validamos que la lista no sea nula.
        if (profesional.getServicios() == null) {
            profesional.setServicios(new java.util.ArrayList<>());
        }

        // Si el profesional trae horarios, vinculamos cada horario con este profesional
        if (profesional.getHorarios() != null) {
            profesional.getHorarios().forEach(horario -> horario.setProfesional(profesional));
        }

        return profesionalRepository.save(profesional);
    }

    public void asignarServicio(Long profesionalId, Long servicioId) {
        Profesional profesional = buscarPorId(profesionalId);
        if (profesional == null) throw new RuntimeException("Profesional no encontrado");

        Servicios servicio = servicioRepository.findById(servicioId)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

        // Evitar duplicados en la lista
        if (!profesional.getServicios().contains(servicio)) {
            profesional.getServicios().add(servicio);
            profesionalRepository.save(profesional);
        }
    }

    public Profesional buscarPorId(Long id) {
        return profesionalRepository.findById(id).orElse(null);
    }

    public void eliminar(Long id) {
        if (!profesionalRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar: El profesional con ID " + id + " no existe.");
        }
        profesionalRepository.deleteById(id);
    }
}
