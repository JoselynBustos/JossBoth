package mx.joss.bot;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Base64;

public class ConectorApi {

    // URL publica del servicio principal (sin diagonal al final)
    public static final String API_URL = "http://129.146.58.0:8080/joss-api";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public RespuestaHttp consultar(String endpoint) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + endpoint))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        return new RespuestaHttp(res.statusCode(), res.body());
    }

    public RespuestaHttp enviarConAuth(String endpoint, String cuerpoJson) throws IOException, InterruptedException {
        String cred = Files.readString(BotJoss.localizarArchivo("credenciales.txt"), StandardCharsets.UTF_8).trim();
        String codificado = Base64.getEncoder().encodeToString(cred.getBytes(StandardCharsets.UTF_8));

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + endpoint))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic " + codificado)
                .POST(HttpRequest.BodyPublishers.ofString(cuerpoJson, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        return new RespuestaHttp(res.statusCode(), res.body());
    }

    public record RespuestaHttp(int codigo, String cuerpo) {
    }
}
