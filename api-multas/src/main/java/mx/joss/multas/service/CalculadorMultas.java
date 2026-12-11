package mx.joss.multas.service;

import mx.joss.multas.model.ResultadoMulta;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class CalculadorMultas {

    public ResultadoMulta calcular(String seccionEntrada, int dias) {
        String clave = normalizarSeccion(seccionEntrada);
        double tarifaDiaria = obtenerTarifaPorSeccion(clave);
        double total = tarifaDiaria * dias;
        return new ResultadoMulta(clave, dias, tarifaDiaria, total);
    }

    public double obtenerTarifaPorSeccion(String seccion) {
        return switch (seccion) {
            case "INFANTIL" -> 6.0;
            case "FICCION" -> 8.0;
            case "HISTORIA" -> 10.0;
            case "ARTE" -> 14.0;
            case "TECNOLOGIA" -> 18.0;
            case "ACADEMICO" -> 22.0;
            default -> 10.0;
        };
    }

    public Map<String, Double> catalogoTarifas() {
        Map<String, Double> tabla = new LinkedHashMap<>();
        tabla.put("INFANTIL", 6.0);
        tabla.put("FICCION", 8.0);
        tabla.put("HISTORIA", 10.0);
        tabla.put("ARTE", 14.0);
        tabla.put("TECNOLOGIA", 18.0);
        tabla.put("ACADEMICO", 22.0);
        return tabla;
    }

    private String normalizarSeccion(String seccion) {
        if (seccion == null || seccion.isBlank()) {
            return "HISTORIA";
        }
        return seccion.trim().toUpperCase(Locale.ROOT);
    }
}
