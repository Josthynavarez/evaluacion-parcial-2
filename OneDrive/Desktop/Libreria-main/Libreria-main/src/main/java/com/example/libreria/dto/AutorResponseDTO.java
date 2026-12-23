package com.example.libreria.dto;

import java.util.List;

public record AutorResponseDTO(
    Long id,
    String nombre,
    PerfilResponseDTO perfil,
    List<LibroResponseDTO> libros
) {
    public record PerfilResponseDTO(
        Long id,
        String nacionalidad,
        String sitioWeb,
        String biografia
    ) {}

    public record LibroResponseDTO(
        Long id,
        String titulo,
        Integer anioPublicacion
    ) {}
}