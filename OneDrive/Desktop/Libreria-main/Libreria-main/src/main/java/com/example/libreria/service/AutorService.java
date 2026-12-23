package com.example.libreria.service;

import com.example.libreria.dto.AutorRequestDTO;
import com.example.libreria.model.Autor;
import com.example.libreria.model.Libro;
import com.example.libreria.model.Perfil;
import com.example.libreria.repository.AutorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutorService {

    private final AutorRepository autorRepository;

    public AutorService(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    @Transactional
    public Autor crearConLibros(AutorRequestDTO dto) {
        Autor autor = new Autor();
        autor.setNombre(dto.nombre());

        if (dto.perfil() != null) {
            Perfil perfil = new Perfil();
            perfil.setNacionalidad(dto.perfil().nacionalidad());
            perfil.setSitioWeb(dto.perfil().sitioWeb());
            perfil.setBiografia(dto.perfil().biografia());
            perfil.setAutor(autor);
            autor.setPerfil(perfil);
        }

        if (dto.libros() != null) {
            for (AutorRequestDTO.LibroDTO libroDto : dto.libros()) {
                Libro libro = new Libro();
                libro.setTitulo(libroDto.titulo());
                libro.setAnioPublicacion(libroDto.anioPublicacion());
                autor.agregarLibro(libro);
            }
        }

        return autorRepository.save(autor);
    }
}