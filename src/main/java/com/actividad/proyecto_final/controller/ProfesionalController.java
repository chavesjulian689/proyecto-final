package com.actividad.proyecto_final.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.actividad.proyecto_final.entities.Profesional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.actividad.proyecto_final.services.SesionService;
import com.actividad.proyecto_final.services.ProfesionalService;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/profesional")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")

public class ProfesionalController {
    private final ProfesionalService profesionalService;
    private final SesionService sesionService;

    public ProfesionalController(ProfesionalService profesionalService, SesionService sesionService){
        this.profesionalService = profesionalService;
        this.sesionService = sesionService;
    }

    @GetMapping
    public ResponseEntity<List<Profesional>> listar() {
        return ResponseEntity.ok(profesionalService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Profesional> obtenerPorId(@PathVariable Long id) {
        Profesional profesional = profesionalService.buscarPorId(id);
        return profesional != null ? ResponseEntity.ok(profesional) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Profesional> crear(@RequestBody Profesional profesional, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return new ResponseEntity<>(profesionalService.guardar(profesional), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Profesional> actualizar(@PathVariable Long id, @RequestBody Profesional profesional, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        profesional.setId(id);
        return ResponseEntity.ok(profesionalService.guardar(profesional));
    }

    @PostMapping("/{profesionalId}/servicios/{servicioId}")
    public ResponseEntity<Void> asignarServicio(@PathVariable Long profesionalId, @PathVariable Long servicioId, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        profesionalService.asignarServicio(profesionalId, servicioId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        profesionalService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
