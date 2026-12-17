package com.agroalerta.agroalertabackend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "alertas")
public class Alerta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String tipo;
    private String cuartel;
    private String descripcion;
    private String severidad;
    private String hora;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getCuartel() { return cuartel; }
    public void setCuartel(String cuartel) { this.cuartel = cuartel; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getSeveridad() { return severidad; }
    public void setSeveridad(String severidad) { this.severidad = severidad; }
    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }
}