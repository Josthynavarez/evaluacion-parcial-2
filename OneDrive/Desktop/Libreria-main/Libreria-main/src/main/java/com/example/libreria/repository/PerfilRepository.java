package com.example.libreria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.libreria.model.Perfil;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
}