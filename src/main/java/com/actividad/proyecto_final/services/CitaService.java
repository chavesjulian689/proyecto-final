package com.actividad.proyecto_final.services;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

import com.actividad.proyecto_final.entities.Cita;
import com.actividad.proyecto_final.entities.HorarioDisponible;
import com.actividad.proyecto_final.entities.Profesional;
import com.actividad.proyecto_final.repositories.CitaRepository;
import com.actividad.proyecto_final.repositories.HorarioRepository;
import com.actividad.proyecto_final.repositories.ProfesionalRepository;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final ProfesionalRepository profesionalRepository;
    private final HorarioRepository horarioRepository;

    public CitaService(CitaRepository citaRepository, ProfesionalRepository profesionalRepository, HorarioRepository horarioRepository) {
        this.citaRepository = citaRepository;
        this.profesionalRepository = profesionalRepository;
        this.horarioRepository = horarioRepository;
    }

    public List<Cita> listarTodas() {
        return citaRepository.findAll();
    }

    public List<Cita> listarPorUsuario(Long usuarioId) {
        return citaRepository.findByUsuarioId(usuarioId);
    }

    public Cita guardar(Cita cita) {
        // Requisito: una cita debe estar asociada a un usuario, un profesional y un servicio
        if (cita.getUsuario() == null || cita.getProfesional() == null || cita.getServicio() == null) {
            throw new RuntimeException("La cita debe estar asociada a un usuario, un profesional y un servicio");
        }

        // Requisito: no se puede crear una cita en una fecha pasada
        if (cita.getFecha() != null && cita.getFecha().isBefore(LocalDate.now())) {
            throw new RuntimeException("No se puede crear una cita en una fecha pasada");
        }

        // Validamos que el profesional realmente ofrezca el servicio antes de guardar
        // Requisito: no se puede crear una cita con un profesional que no ofrezca el servicio seleccionado
        validarProfesionalYServicio(cita.getProfesional().getId(), cita.getServicio().getId());

        // Buscamos el horario real en la base de datos usando el ID que viene en el JSON
        if (cita.getHorario() == null || cita.getHorario().getId() == null) {
            throw new RuntimeException("Debe seleccionar un horario válido");
        }

        HorarioDisponible horarioReal = horarioRepository.findById(cita.getHorario().getId())
            .orElseThrow(() -> new RuntimeException("Horario no encontrado en la base de datos"));

        // Si es una actualización, verificamos si el horario es el mismo que ya tenía la cita
        boolean esMismoHorario = false;
        if (cita.getId() != null) {
            Cita citaExistente = buscarPorId(cita.getId());
            if (citaExistente != null && citaExistente.getHorario().getId().equals(horarioReal.getId())) {
                esMismoHorario = true;
            }
        }

        // Solo validamos disponibilidad si es un horario nuevo o una cita nueva
        if (!esMismoHorario && !"DISPONIBLE".equalsIgnoreCase(horarioReal.getDisponible())) {
            throw new RuntimeException("El horario seleccionado ya no está disponible");
        }

        // Requisito: al crear una cita, el horario correspondiente debe dejar de estar disponible
        horarioReal.setDisponible("OCUPADO");
        horarioRepository.save(horarioReal);

        // Aseguramos que la cita use el objeto completo cargado de la DB
        cita.setHorario(horarioReal);

        return citaRepository.save(cita);
    }

    public Cita buscarPorId(Long id) {
        return citaRepository.findById(id).orElse(null);
    }

    public void eliminar(Long id) {
        // Primero buscamos la cita para poder modificar el horario
        Cita cita = citaRepository.findById(id).orElse(null);
        if (cita != null) {
            HorarioDisponible horario = cita.getHorario();
            if (horario != null) {
                // Devolvemos el horario a disponible
                horario.setDisponible("DISPONIBLE");
                horario.setCita(null);
                horarioRepository.save(horario);
            }
            // Finalmente borramos la cita
            citaRepository.delete(cita);
        }
    }

    public void validarProfesionalYServicio(Long profesionalId, Long servicioId) {
        Profesional profesional = profesionalRepository.findById(profesionalId)
            .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));

        // Validación: El profesional debe estar activo para recibir citas
        if (!"ACTIVO".equalsIgnoreCase(profesional.getEstado())) {
            throw new RuntimeException("No se pueden asignar citas a un profesional inactivo");
        }

        // Ahora que añadimos el getter, esto funcionará consultando la tabla profesional_servicio
        boolean ofreceServicio = profesional.getServicios().stream()
                .anyMatch(s -> s.getId().equals(servicioId));

        if (!ofreceServicio) {
            throw new RuntimeException("El profesional no ofrece el servicio seleccionado");
        }
    }
}
