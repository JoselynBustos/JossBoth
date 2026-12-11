package mx.joss.multas.model;

public record ResultadoMulta(
        String seccion,
        int diasAtraso,
        double multaPorDia,
        double multaTotal
) {
}
