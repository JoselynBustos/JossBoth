package mx.joss.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NuevoLibroDTO(
        @NotBlank(message = "Falta el titulo del libro")
        String titulo,

        @NotBlank(message = "Falta la seccion del libro")
        String seccion,

        String editorial,

        @NotNull(message = "Falta el autorId")
        Long autorId
) {
}
