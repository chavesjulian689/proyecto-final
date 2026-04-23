package com.actividad.proyecto_final.services;

import com.actividad.proyecto_final.entities.Usuario;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpSession;

@Service
public class SesionService {
    public void guardarUsuario(HttpSession session, Usuario usuario){
        session.setAttribute("usuario", usuario);
    }

    public Usuario obtenerUsuario(HttpSession session){
        return (Usuario) session.getAttribute("usuario");
    }

    public boolean haySesion(HttpSession session){
        return obtenerUsuario(session) != null;
    }

    public boolean esAdmin(HttpSession session){
        Usuario usuario = obtenerUsuario(session);

        if (usuario == null){
            return false;
        } 
        return usuario.getRol().equalsIgnoreCase("ADMIN");
    }

    public void cerrarSesion(HttpSession session){
        session.invalidate();
    }
}
