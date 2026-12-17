package com.agroalerta.agroalertabackend.repository;

import com.agroalerta.agroalertabackend.model.Actuador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActuadorRepository extends JpaRepository<Actuador, Integer> {
}