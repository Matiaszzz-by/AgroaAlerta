package com.agroalerta.agroalertabackend.repository;

import com.agroalerta.agroalertabackend.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertaRepository extends JpaRepository<Alerta, Integer> {
}