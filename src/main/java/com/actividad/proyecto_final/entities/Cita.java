package com.actividad.proyecto_final.entities;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "citas")
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Column(length = 500)
    private String observacion;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    @JsonBackReference (value = "usuario-citas")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "profesional_id", nullable = false)
    @JsonBackReference (value = "profesional-citas")
    private Profesional profesional;

    @ManyToOne
    @JoinColumn(name = "servicio_id", nullable = false)
    @JsonBackReference (value = "servicio-citas")
    private Servicios servicio;

    @OneToOne
    @JoinColumn(name = "horario_id")
    private HorarioDisponible horario;

    public Cita() {
    }

    public Cita(Long id, LocalDate fecha, LocalTime hora, String observacion){
        this. id = id ;
        this. fecha = fecha ;
        this.hora = hora;
        this.observacion = observacion;
        
    }

    public Long getId() {
    return id;
    }

    public void setId(Long id) {
    this.id = id;
    }

    public LocalDate getFecha() {
    return fecha;
    }

    public void setFecha(LocalDate fecha) {
    this.fecha = fecha;
    }

    public LocalTime getHora() {
    return hora;
    }

    public void setHora(LocalTime hora) {
    this.hora = hora;
    }

    public String getObservacion() {
    return observacion;
    }

    public void setObservacion(String observacion) {
    this.observacion = observacion;
    }

    public Usuario getUsuario() {
    return usuario;
    }

    public void setUsuario(Usuario usuario) {
    this.usuario = usuario;
    }

    public Profesional getProfesional() {
    return profesional;
    }

    public void setProfesional(Profesional profesional) {
    this.profesional = profesional;
    }

    public Servicios getServicio() {
    return servicio;
    }

    public void setServicio(Servicios servicio) {
    this.servicio = servicio;
    }

    public HorarioDisponible getHorario() {
        return horario;
    }

    public void setHorario(HorarioDisponible horario) {
        this.horario = horario;
    }
}
