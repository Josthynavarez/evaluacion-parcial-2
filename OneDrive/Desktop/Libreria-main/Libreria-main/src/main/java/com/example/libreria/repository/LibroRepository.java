package com.example.libreria.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.example.libreria.model.Libro;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    @Query("SELECT DISTINCT l FROM Libro l JOIN FETCH l.autor a LEFT JOIN FETCH l.categorias c ORDER BY a.nombre, l.titulo")
    List<Libro> listarLibrosConAutorYCategorias();
}