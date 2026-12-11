package mx.joss.biblioteca.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

public record LibroVistaDTO(
        Long id,
        String titulo,
        String seccion,
        String editorial,
        Long autorId,
        String autorNombre,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        Double multaPorDia
) {
}
