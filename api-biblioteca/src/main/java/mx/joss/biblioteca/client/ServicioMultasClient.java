package mx.joss.biblioteca.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ServicioMultasClient {

    private static final Logger logger = LoggerFactory.getLogger(ServicioMultasClient.class);

    private final RestClient restClient;
    private final boolean habilitado;

    public ServicioMultasClient(@Value("${MULTAS_API_URL:}") String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            this.restClient = null;
            this.habilitado = false;
            return;
        }
        String limpia = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(3000);

        this.restClient = RestClient.builder()
                .baseUrl(limpia)
                .requestFactory(factory)
                .build();
        this.habilitado = true;
    }

    // Pregunta al servicio auxiliar la multa diaria; si no responde, regresa null sin tronar.
    public Double consultarTarifaDiaria(String seccion) {
        if (!habilitado || restClient == null) {
            return null;
        }
        try {
            MultaAuxiliarDTO respuesta = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/multas/calcular")
                            .queryParam("seccion", seccion)
                            .queryParam("dias", 1)
                            .build())
                    .retrieve()
                    .body(MultaAuxiliarDTO.class);

            return respuesta != null ? respuesta.multaPorDia() : null;
        } catch (Exception ex) {
            logger.warn("Servicio de multas no disponible temporalmente: {}", ex.getMessage());
            return null;
        }
    }

    public record MultaAuxiliarDTO(String seccion, int diasAtraso, Double multaPorDia, Double multaTotal) {
    }
}
