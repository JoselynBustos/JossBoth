package mx.joss.biblioteca.controller;

import jakarta.validation.Valid;
import mx.joss.biblioteca.dto.AutorVistaDTO;
import mx.joss.biblioteca.dto.LibroVistaDTO;
import mx.joss.biblioteca.dto.NuevoAutorDTO;
import mx.joss.biblioteca.service.AutorService;
import mx.joss.biblioteca.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final AutorService autorService;
    private final LibroService libroService;

    public AutorController(AutorService autorService, LibroService libroService) {
        this.autorService = autorService;
        this.libroService = libroService;
    }

    @GetMapping
    public List<AutorVistaDTO> listar() {
        return autorService.obtenerTodosConLibros();
    }

    @GetMapping("/{id}/libros")
    public List<LibroVistaDTO> librosDelAutor(@PathVariable Long id) {
        return libroService.buscarPorAutor(id);
    }

    @PostMapping
    public ResponseEntity<AutorVistaDTO> crear(@Valid @RequestBody NuevoAutorDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(autorService.registrar(dto));
    }
}
