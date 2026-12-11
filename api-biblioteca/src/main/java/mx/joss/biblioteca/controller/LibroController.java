package mx.joss.biblioteca.controller;

import jakarta.validation.Valid;
import mx.joss.biblioteca.dto.LibroVistaDTO;
import mx.joss.biblioteca.dto.NuevoLibroDTO;
import mx.joss.biblioteca.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping
    public List<LibroVistaDTO> listar() {
        return libroService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public LibroVistaDTO detalle(@PathVariable Long id) {
        return libroService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<LibroVistaDTO> crear(@Valid @RequestBody NuevoLibroDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.registrar(dto));
    }
}
