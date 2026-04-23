package com.actividad.proyecto_final.controller;

import org.springframework.web.bind.annotation.*;
import com.actividad.proyecto_final.entities.Usuario;
import com.actividad.proyecto_final.services.SesionService;
import com.actividad.proyecto_final.repositories.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.servlet.http.HttpSession;


import java.util.Map;
@RestController
@RequestMapping("/api/sesion")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")

public class SesionController {
    
    private final SesionService sesionService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public SesionController(SesionService sesionService, UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.sesionService = sesionService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String correo, @RequestParam String contrasena, HttpSession session) {
        Usuario usuario = usuarioRepository.findByCorreo(correo);
        if (usuario != null && passwordEncoder.matches(contrasena, usuario.getContrasena())) {
            sesionService.guardarUsuario(session, usuario);
            return ResponseEntity.ok("Login exitoso para " + usuario.getNombre());
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales incorrectas");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {
        sesionService.cerrarSesion(session);
        return ResponseEntity.ok("Sesión cerrada");
    }

    @GetMapping("/me")
    public ResponseEntity<?> obtenerUsuarioActual(HttpSession session) {
        Usuario usuario = sesionService.obtenerUsuario(session);
        if (usuario != null) {
            return ResponseEntity.ok(Map.of(
                "id", usuario.getId(),
                "nombre", usuario.getNombre(),
                "correo", usuario.getCorreo(),
                "rol", usuario.getRol()
            ));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}