package mx.joss.biblioteca.dto;

import java.util.List;

public record AutorVistaDTO(
        Long id,
        String nombre,
        String pais,
        List<LibroVistaDTO> libros
) {
}
