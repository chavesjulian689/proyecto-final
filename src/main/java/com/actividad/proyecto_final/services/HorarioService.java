package com.actividad.proyecto_final.services;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import com.actividad.proyecto_final.entities.HorarioDisponible;
import com.actividad.proyecto_final.repositories.ProfesionalRepository;
import com.actividad.proyecto_final.repositories.HorarioRepository;

@Service
public class HorarioService {
    private final HorarioRepository horarioRepository;
    private final ProfesionalRepository profesionalRepository;

    public HorarioService(HorarioRepository horarioRepository, ProfesionalRepository profesionalRepository) {
        this.horarioRepository = horarioRepository;
        this.profesionalRepository = profesionalRepository;
    }

    public List<HorarioDisponible> listarTodos() {
        return horarioRepository.findAll();
    }

    public List<HorarioDisponible> listarPorProfesional(Long profesionalId) {
        return horarioRepository.findByProfesionalId(profesionalId);
    }

    public HorarioDisponible guardar(HorarioDisponible horario) {
        // Requisito: un horario pertenece a un profesional
        if (horario.getProfesional() == null || horario.getProfesional().getId() == null) {
            throw new RuntimeException("El horario debe estar asociado a un profesional");
        }

        // Validar que el profesional exista en la DB
        if (!profesionalRepository.existsById(horario.getProfesional().getId())) {
            throw new RuntimeException("El profesional especificado no existe");
        }

        // Requisito: no se pueden registrar horarios en fechas pasadas
        if (horario.getFecha() != null && horario.getFecha().isBefore(LocalDate.now())) {
            throw new RuntimeException("No se pueden registrar horarios en fechas pasadas");
        }

        return horarioRepository.save(horario);
    }

    public HorarioDisponible buscarPorId(Long id) {
        return horarioRepository.findById(id).orElse(null);
    }

    public void eliminar(Long id) {
        if (!horarioRepository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar: El horario con ID " + id + " no existe.");
        }
        horarioRepository.deleteById(id);
    }
}
