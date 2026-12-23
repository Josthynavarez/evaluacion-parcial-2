package com.example.libreria.controller;

import com.example.libreria.dto.AutorRequestDTO;
import com.example.libreria.dto.AutorResponseDTO;
import com.example.libreria.model.Autor;
import com.example.libreria.service.AutorService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/autores")
public class AutorApiController {

    private final AutorService autorService;

    public AutorApiController(AutorService autorService) {
        this.autorService = autorService;
    }

    @PostMapping
    public ResponseEntity<AutorResponseDTO> crear(@RequestBody AutorRequestDTO dto) {
        Autor guardado = autorService.crearConLibros(dto);

        AutorResponseDTO.PerfilResponseDTO perfilDto = guardado.getPerfil() == null ? null
            : new AutorResponseDTO.PerfilResponseDTO(
                guardado.getPerfil().getId(),
                guardado.getPerfil().getNacionalidad(),
                guardado.getPerfil().getSitioWeb(),
                guardado.getPerfil().getBiografia()
            );

        List<AutorResponseDTO.LibroResponseDTO> librosDto = guardado.getLibros().stream()
            .map(l -> new AutorResponseDTO.LibroResponseDTO(
                l.getId(),
                l.getTitulo(),
                l.getAnioPublicacion()
            ))
            .toList();

        AutorResponseDTO respuesta = new AutorResponseDTO(
            guardado.getId(),
            guardado.getNombre(),
            perfilDto,
            librosDto
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
}