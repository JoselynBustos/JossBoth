package mx.joss.multas.controller;

import mx.joss.multas.model.ResultadoMulta;
import mx.joss.multas.service.CalculadorMultas;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/multas")
public class ControladorMultas {

    private final CalculadorMultas calculador;

    public ControladorMultas(CalculadorMultas calculador) {
        this.calculador = calculador;
    }

    // Endpoint 1: calcula multa por dia y multa total
    // Ejemplo: GET /multas/calcular?seccion=FICCION&dias=3
    @GetMapping("/calcular")
    public ResultadoMulta calcularMulta(
            @RequestParam(defaultValue = "HISTORIA") String seccion,
            @RequestParam(defaultValue = "1") int dias) {
        if (dias < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los dias de atraso deben ser 0 o mayores");
        }
        return calculador.calcular(seccion, dias);
    }

    // Endpoint 2: devuelve el listado de tarifas vigentes por seccion
    @GetMapping("/tarifas")
    public Map<String, Double> verTarifas() {
        return calculador.catalogoTarifas();
    }
}
