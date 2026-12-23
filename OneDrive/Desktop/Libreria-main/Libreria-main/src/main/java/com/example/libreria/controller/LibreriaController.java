package com.example.libreria.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.libreria.model.Autor;
import com.example.libreria.model.Categoria;
import com.example.libreria.model.Libro;
import com.example.libreria.model.Perfil;
import com.example.libreria.repository.AutorRepository;
import com.example.libreria.repository.CategoriaRepository;
import com.example.libreria.repository.LibroRepository;
import com.example.libreria.service.ReportePdfService;

@Controller
public class LibreriaController {

    private final AutorRepository autorRepository;
    private final CategoriaRepository categoriaRepository;
    private final LibroRepository libroRepository;
    private final ReportePdfService reportePdfService;

    public LibreriaController(
            AutorRepository autorRepository,
            CategoriaRepository categoriaRepository,
            LibroRepository libroRepository,
            ReportePdfService reportePdfService) {
        this.autorRepository = autorRepository;
        this.categoriaRepository = categoriaRepository;
        this.libroRepository = libroRepository;
        this.reportePdfService = reportePdfService;
    }

    private void cargarCatalogos(Model model) {
        model.addAttribute("autores", autorRepository.findAll());
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("libros", libroRepository.findAll());
    }

    @GetMapping("/")
    public String inicio(Model model) {
        cargarCatalogos(model);
        return "index";
    }

    @PostMapping("/autores")
    public String guardarAutor(
            @RequestParam String nombre,
            @RequestParam String nacionalidad,
            @RequestParam(required = false) String sitioWeb,
            @RequestParam(required = false) String biografia) {
        Perfil perfil = new Perfil();
        perfil.setNacionalidad(nacionalidad);
        perfil.setSitioWeb(sitioWeb);
        perfil.setBiografia(biografia);

        Autor autor = new Autor();
        autor.setNombre(nombre);
        autor.setPerfil(perfil);
        perfil.setAutor(autor);

        autorRepository.save(autor);
        return "redirect:/";
    }

    @GetMapping("/autores/editar/{id}")
    public String editarAutor(@PathVariable Long id, Model model) {
        cargarCatalogos(model);
        model.addAttribute("autorEditar", autorRepository.findById(id).orElseThrow());
        return "index";
    }

    @PostMapping("/autores/actualizar/{id}")
    public String actualizarAutor(
            @PathVariable Long id,
            @RequestParam String nombre,
            @RequestParam String nacionalidad,
            @RequestParam(required = false) String sitioWeb,
            @RequestParam(required = false) String biografia) {
        Autor autor = autorRepository.findById(id).orElseThrow();
        autor.setNombre(nombre);

        Perfil perfil = autor.getPerfil();
        if (perfil == null) {
            perfil = new Perfil();
            perfil.setAutor(autor);
            autor.setPerfil(perfil);
        }
        perfil.setNacionalidad(nacionalidad);
        perfil.setSitioWeb(sitioWeb);
        perfil.setBiografia(biografia);

        autorRepository.save(autor);
        return "redirect:/";
    }

    @GetMapping("/autores/eliminar/{id}")
    public String eliminarAutor(@PathVariable Long id) {
        autorRepository.deleteById(id);
        return "redirect:/";
    }

    @PostMapping("/categorias")
    public String guardarCategoria(@ModelAttribute Categoria categoria) {
        categoriaRepository.save(categoria);
        return "redirect:/";
    }

    @GetMapping("/categorias/editar/{id}")
    public String editarCategoria(@PathVariable Long id, Model model) {
        cargarCatalogos(model);
        model.addAttribute("categoriaEditar", categoriaRepository.findById(id).orElseThrow());
        return "index";
    }

    @PostMapping("/categorias/actualizar/{id}")
    public String actualizarCategoria(@PathVariable Long id, @RequestParam String nombre) {
        Categoria categoria = categoriaRepository.findById(id).orElseThrow();
        categoria.setNombre(nombre);
        categoriaRepository.save(categoria);
        return "redirect:/";
    }

    @GetMapping("/categorias/eliminar/{id}")
    public String eliminarCategoria(@PathVariable Long id) {
        Categoria categoria = categoriaRepository.findById(id).orElseThrow();
        for (Libro libro : categoria.getLibros()) {
            libro.getCategorias().remove(categoria);
            libroRepository.save(libro);
        }
        categoriaRepository.delete(categoria);
        return "redirect:/";
    }

    @PostMapping("/libros")
    public String guardarLibro(
            @RequestParam String titulo,
            @RequestParam(required = false) Integer anioPublicacion,
            @RequestParam Long autorId,
            @RequestParam(required = false) List<Long> categoriaIds) {
        Autor autor = autorRepository.findById(autorId).orElseThrow();
        Libro libro = new Libro();
        libro.setTitulo(titulo);
        libro.setAnioPublicacion(anioPublicacion);
        libro.setAutor(autor);

        if (categoriaIds != null && !categoriaIds.isEmpty()) {
            Set<Categoria> categorias = new HashSet<>(categoriaRepository.findAllById(categoriaIds));
            libro.setCategorias(categorias);
        }

        libroRepository.save(libro);
        return "redirect:/";
    }

    @GetMapping("/libros/editar/{id}")
    public String editarLibro(@PathVariable Long id, Model model) {
        cargarCatalogos(model);
        model.addAttribute("libroEditar", libroRepository.findById(id).orElseThrow());
        return "index";
    }

    @PostMapping("/libros/actualizar/{id}")
    public String actualizarLibro(
            @PathVariable Long id,
            @RequestParam String titulo,
            @RequestParam(required = false) Integer anioPublicacion,
            @RequestParam Long autorId,
            @RequestParam(required = false) List<Long> categoriaIds) {
        Libro libro = libroRepository.findById(id).orElseThrow();
        Autor autor = autorRepository.findById(autorId).orElseThrow();

        libro.setTitulo(titulo);
        libro.setAnioPublicacion(anioPublicacion);
        libro.setAutor(autor);

        if (categoriaIds != null && !categoriaIds.isEmpty()) {
            Set<Categoria> categorias = new HashSet<>(categoriaRepository.findAllById(categoriaIds));
            libro.setCategorias(categorias);
        } else {
            libro.getCategorias().clear();
        }

        libroRepository.save(libro);
        return "redirect:/";
    }

    @GetMapping("/libros/eliminar/{id}")
    public String eliminarLibro(@PathVariable Long id) {
        libroRepository.deleteById(id);
        return "redirect:/";
    }

    @GetMapping("/reportes/libros.pdf")
    public ResponseEntity<byte[]> descargarReportePdf() {
        List<Libro> libros = libroRepository.listarLibrosConAutorYCategorias();
        byte[] pdf = reportePdfService.generarReporteLibros(libros);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-libros.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}