package com.agroalerta.agroalertabackend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sensores")
public class Sensor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String cuartel;
    private Double temperatura;

    @Column(name = "humedad_relativa")
    private Double humedadRelativa;

    @Column(name = "humedad_suelo")
    private Double humedadSuelo;

    @Column(name = "radiacion_solar")
    private Double radiacionSolar;

    @Column(name = "nivel_estanque")
    private Double nivelEstanque;

    private Double caudal;
    private String estado;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCuartel() { return cuartel; }
    public void setCuartel(String cuartel) { this.cuartel = cuartel; }
    public Double getTemperatura() { return temperatura; }
    public void setTemperatura(Double temperatura) { this.temperatura = temperatura; }
    public Double getHumedadRelativa() { return humedadRelativa; }
    public void setHumedadRelativa(Double humedadRelativa) { this.humedadRelativa = humedadRelativa; }
    public Double getHumedadSuelo() { return humedadSuelo; }
    public void setHumedadSuelo(Double humedadSuelo) { this.humedadSuelo = humedadSuelo; }
    public Double getRadiacionSolar() { return radiacionSolar; }
    public void setRadiacionSolar(Double radiacionSolar) { this.radiacionSolar = radiacionSolar; }
    public Double getNivelEstanque() { return nivelEstanque; }
    public void setNivelEstanque(Double nivelEstanque) { this.nivelEstanque = nivelEstanque; }
    public Double getCaudal() { return caudal; }
    public void setCaudal(Double caudal) { this.caudal = caudal; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}