package com.actividad.proyecto_final.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.actividad.proyecto_final.entities.HorarioDisponible;
import com.actividad.proyecto_final.services.SesionService;
import com.actividad.proyecto_final.services.HorarioService;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/horario")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")

public class HorarioController {
    private final HorarioService horarioService;
    private final SesionService sesionService;

    public HorarioController(HorarioService horarioService, SesionService sesionService){
        this.horarioService = horarioService;
        this.sesionService = sesionService;
    }

    @GetMapping
    public ResponseEntity<List<HorarioDisponible>> listar() {
        return ResponseEntity.ok(horarioService.listarTodos());
    }

    @GetMapping("/profesional/{id}")
    public ResponseEntity<List<HorarioDisponible>> listarPorProfesional(@PathVariable Long id) {
        return ResponseEntity.ok(horarioService.listarPorProfesional(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HorarioDisponible> obtenerPorId(@PathVariable Long id) {
        HorarioDisponible horario = horarioService.buscarPorId(id);
        return horario != null ? ResponseEntity.ok(horario) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<HorarioDisponible> crear(@RequestBody HorarioDisponible horario, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return new ResponseEntity<>(horarioService.guardar(horario), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HorarioDisponible> actualizar(@PathVariable Long id, @RequestBody HorarioDisponible horario, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        horario.setId(id);
        return ResponseEntity.ok(horarioService.guardar(horario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        if (!sesionService.esAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        horarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
