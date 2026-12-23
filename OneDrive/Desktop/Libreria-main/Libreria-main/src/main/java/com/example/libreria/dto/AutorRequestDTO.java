package com.example.libreria.dto;

import java.util.List;

public record AutorRequestDTO(
    String nombre,
    PerfilDTO perfil,
    List<LibroDTO> libros
) {
    public record PerfilDTO(
        String nacionalidad,
        String sitioWeb,
        String biografia
    ) {}

    public record LibroDTO(
        String titulo,
        Integer anioPublicacion
    ) {}
}