package mx.joss.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;

public record NuevoAutorDTO(
        @NotBlank(message = "Falta el nombre del autor")
        String nombre,

        String pais
) {
}
