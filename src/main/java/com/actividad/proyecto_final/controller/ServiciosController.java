package com.actividad.proyecto_final.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.actividad.proyecto_final.entities.Servicios;
import com.actividad.proyecto_final.services.SesionService;
import com.actividad.proyecto_final.services.ServicioService;
import jakarta.servlet.http.HttpSession;


@RestController
@RequestMapping("/api/servicios")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class ServiciosController {
    private final ServicioService servicioService;
    private final SesionService sesionService;

    public ServiciosController(ServicioService servicioService, SesionService sesionService){
        this.servicioService = servicioService;
        this.sesionService = sesionService;
    }

    @GetMapping
    public ResponseEntity<List<Servicios>> listar() {
        return ResponseEntity.ok(servicioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Servicios> obtenerPorId(@PathVariable Long id) {
        Servicios servicio = servicioService.buscarPorId(id);
        return servicio != null ? ResponseEntity.ok(servicio) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Servicios servicio, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Se requiere rol de ADMINISTRADOR");
        }
        return new ResponseEntity<>(servicioService.guardar(servicio), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Servicios> actualizar(@PathVariable Long id, @RequestBody Servicios servicio, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        servicio.setId(id);
        return ResponseEntity.ok(servicioService.guardar(servicio));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        servicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
