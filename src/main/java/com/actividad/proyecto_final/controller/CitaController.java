package com.actividad.proyecto_final.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.actividad.proyecto_final.entities.Cita;
import com.actividad.proyecto_final.entities.Usuario;
import com.actividad.proyecto_final.services.SesionService;

import com.actividad.proyecto_final.services.CitaService;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/cita")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")

public class CitaController {
    
    private final CitaService citaService;
    private final SesionService sesionService;

    public CitaController(CitaService citaService, SesionService sesionService){
        this.citaService = citaService;
        this.sesionService = sesionService;
    }

    @GetMapping
    public ResponseEntity<List<Cita>> listar(HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(citaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cita> obtenerPorId(@PathVariable Long id, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Cita cita = citaService.buscarPorId(id);
        return cita != null ? ResponseEntity.ok(cita) : ResponseEntity.notFound().build();
    }

    @GetMapping("/mis-citas")
    public ResponseEntity<List<Cita>> verMisCitas(HttpSession session) {
        Usuario usuarioLogueado = sesionService.obtenerUsuario(session);
        if (usuarioLogueado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(citaService.listarPorUsuario(usuarioLogueado.getId()));
    }

    @PostMapping
    public ResponseEntity<Cita> crear(@RequestBody Cita cita, HttpSession session) {
        if (!sesionService.haySesion(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        cita.setUsuario(sesionService.obtenerUsuario(session));
        return new ResponseEntity<>(citaService.guardar(cita), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cita> actualizar(@PathVariable Long id, @RequestBody Cita cita, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        cita.setId(id);
        return ResponseEntity.ok(citaService.guardar(cita));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        citaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}