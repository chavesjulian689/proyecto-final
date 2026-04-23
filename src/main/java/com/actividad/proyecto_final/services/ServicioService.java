package com.actividad.proyecto_final.services;

import java.util.List;
import org.springframework.stereotype.Service;
import com.actividad.proyecto_final.entities.Servicios;
import com.actividad.proyecto_final.repositories.ServicioRepository;

@Service
public class ServicioService {
    private final ServicioRepository servicioRepository;

    public ServicioService(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    public List<Servicios> listarTodos() {
        return servicioRepository.findAll();
    }

    public Servicios guardar(Servicios servicio) {
        // Validación: el nombre es obligatorio
        if (servicio.getNombre() == null || servicio.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre del servicio es obligatorio");
        }

        // Validación: la duración debe ser mayor que cero
        if (servicio.getDuracion() == null || servicio.getDuracion() <= 0) {
            throw new RuntimeException("La duración del servicio debe ser mayor que cero");
        }
        // Validación: el precio debe ser mayor que cero
        if (servicio.getPrecio() == null || servicio.getPrecio() <= 0) {
            throw new RuntimeException("El precio del servicio debe ser mayor que cero");
        }
        return servicioRepository.save(servicio);
    }

    public Servicios buscarPorId(Long id) {
        return servicioRepository.findById(id).orElse(null);
    }

    public void eliminar(Long id) {
        servicioRepository.deleteById(id);
    }
}
