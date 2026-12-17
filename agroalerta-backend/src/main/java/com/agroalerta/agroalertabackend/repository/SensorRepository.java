package com.agroalerta.agroalertabackend.repository;

import com.agroalerta.agroalertabackend.model.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SensorRepository extends JpaRepository<Sensor, Integer> {
}