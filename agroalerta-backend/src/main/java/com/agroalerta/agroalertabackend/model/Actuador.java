package com.agroalerta.agroalertabackend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "actuadores")
public class Actuador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nombre;
    private String cuartel;
    private Boolean activo;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCuartel() { return cuartel; }
    public void setCuartel(String cuartel) { this.cuartel = cuartel; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}