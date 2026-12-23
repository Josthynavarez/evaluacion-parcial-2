package com.example.libreria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.libreria.model.Autor;

public interface AutorRepository extends JpaRepository<Autor, Long> {
}