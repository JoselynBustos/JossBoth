package mx.joss.bot;

import org.json.JSONArray;
import org.json.JSONObject;

public class ProcesadorMensajes {

    private final ConectorApi conector = new ConectorApi();

    public String procesar(String mensaje) {
        String limpio = mensaje == null ? "" : mensaje.trim();
        if (limpio.startsWith("/")) {
            limpio = limpio.substring(1).trim();
        }
        String cmd = limpio.toLowerCase();

        try {
            if (cmd.equals("start") || cmd.equals("hola") || cmd.equals("menu") || cmd.equals("ayuda")) {
                return mostrarMenu();
            }
            if (cmd.equals("listar")) {
                return listarLibros();
            }
            if (cmd.startsWith("buscar")) {
                return buscarLibro(limpio);
            }
            if (cmd.equals("autores")) {
                return listarAutores();
            }
            if (cmd.startsWith("agregar")) {
                return agregarLibro(limpio);
            }
            return "Comando no reconocido. Escribe 'menu' para ver las opciones disponibles.";
        } catch (Exception e) {
            return "No fue posible comunicarse con la API de la biblioteca. Verifica que el servicio este activo e intenta de nuevo.";
        }
    }

    private String mostrarMenu() {
        return "Biblioteca Joss - Comandos disponibles:\n"
                + "1) listar -> muestra el catalogo de libros y su multa diaria\n"
                + "2) buscar <id> -> consulta un libro por su numero (ej: buscar 1)\n"
                + "3) autores -> muestra cada autor con sus libros\n"
                + "4) agregar Titulo | Seccion | AutorId | Editorial -> registra un nuevo libro";
    }

    private String listarLibros() throws Exception {
        ConectorApi.RespuestaHttp res = conector.consultar("/api/libros");
        if (res.codigo() != 200) {
            return "La API devolvio un error inesperado (HTTP " + res.codigo() + ").";
        }

        JSONArray arreglo = new JSONArray(res.cuerpo());
        if (arreglo.isEmpty()) {
            return "Aun no hay libros dados de alta en el catalogo.";
        }

        StringBuilder texto = new StringBuilder("Catalogo de libros:\n");
        for (int i = 0; i < arreglo.length(); i++) {
            JSONObject libro = arreglo.getJSONObject(i);
            texto.append("[").append(libro.getLong("id")).append("] ")
                    .append(libro.getString("titulo"))
                    .append(" (").append(libro.optString("autorNombre", "Sin autor")).append(")")
                    .append(" | Seccion: ").append(libro.optString("seccion", "HISTORIA"));

            if (libro.has("multaPorDia") && !libro.isNull("multaPorDia")) {
                texto.append(" | Multa: $").append(textoMoneda(libro.getDouble("multaPorDia"))).append("/dia");
            }
            texto.append("\n");
        }
        return texto.toString().trim();
    }

    private String buscarLibro(String entrada) throws Exception {
        String[] partes = entrada.split("\\s+");
        if (partes.length < 2) {
            return "Indica el id del libro, por ejemplo: buscar 1";
        }

        long id;
        try {
            id = Long.parseLong(partes[1]);
        } catch (NumberFormatException e) {
            return "El id debe ser un numero entero, por ejemplo: buscar 2";
        }

        ConectorApi.RespuestaHttp res = conector.consultar("/api/libros/" + id);
        if (res.codigo() == 404) {
            return "No existe ningun libro con el id " + id + ".";
        }
        if (res.codigo() != 200) {
            return "Error al consultar el libro (HTTP " + res.codigo() + ").";
        }

        JSONObject libro = new JSONObject(res.cuerpo());
        StringBuilder sb = new StringBuilder();
        sb.append("Detalle del libro #").append(libro.getLong("id")).append("\n");
        sb.append("Titulo: ").append(libro.getString("titulo")).append("\n");
        sb.append("Autor: ").append(libro.optString("autorNombre", "Sin autor")).append("\n");
        sb.append("Seccion: ").append(libro.optString("seccion", "HISTORIA")).append("\n");
        if (libro.has("editorial") && !libro.isNull("editorial") && !libro.optString("editorial").isBlank()) {
            sb.append("Editorial: ").append(libro.getString("editorial")).append("\n");
        }
        if (libro.has("multaPorDia") && !libro.isNull("multaPorDia")) {
            sb.append("Multa diaria por atraso: $").append(textoMoneda(libro.getDouble("multaPorDia")));
        } else {
            sb.append("Multa diaria por atraso: servicio de multas no disponible");
        }
        return sb.toString().trim();
    }

    private String listarAutores() throws Exception {
        ConectorApi.RespuestaHttp res = conector.consultar("/api/autores");
        if (res.codigo() != 200) {
            return "No se pudo consultar la lista de autores (HTTP " + res.codigo() + ").";
        }

        JSONArray autores = new JSONArray(res.cuerpo());
        if (autores.isEmpty()) {
            return "No hay autores registrados.";
        }

        StringBuilder sb = new StringBuilder("Autores y sus libros:\n");
        for (int i = 0; i < autores.length(); i++) {
            JSONObject autor = autores.getJSONObject(i);
            sb.append(autor.getLong("id")).append(") ").append(autor.getString("nombre"));
            if (autor.has("pais") && !autor.isNull("pais")) {
                sb.append(" (").append(autor.getString("pais")).append(")");
            }
            sb.append("\n");

            JSONArray libros = autor.optJSONArray("libros");
            if (libros == null || libros.isEmpty()) {
                sb.append("   * Sin libros registrados\n");
            } else {
                for (int j = 0; j < libros.length(); j++) {
                    JSONObject l = libros.getJSONObject(j);
                    sb.append("   * ").append(l.getString("titulo"))
                            .append(" [").append(l.getString("seccion")).append("]");
                    if (l.has("multaPorDia") && !l.isNull("multaPorDia")) {
                        sb.append(" - $").append(textoMoneda(l.getDouble("multaPorDia"))).append("/dia");
                    }
                    sb.append("\n");
                }
            }
        }
        return sb.toString().trim();
    }

    private String agregarLibro(String entrada) throws Exception {
        String contenido = entrada.substring("agregar".length()).trim();
        String separador = contenido.contains("|") ? "\\|" : ",";
        String[] campos = contenido.split(separador);

        if (contenido.isEmpty() || campos.length < 3) {
            return "Formato correcto:\nagregar Titulo | Seccion | AutorId | Editorial\n"
                    + "Ejemplo: agregar El Aleph | ACADEMICO | 3 | Debolsillo";
        }

        String titulo = campos[0].trim();
        String seccion = campos[1].trim().toUpperCase();
        long autorId;
        try {
            autorId = Long.parseLong(campos[2].trim());
        } catch (NumberFormatException e) {
            return "El AutorId debe ser numerico. Escribe 'autores' para consultar los ids disponibles.";
        }

        JSONObject payload = new JSONObject();
        payload.put("titulo", titulo);
        payload.put("seccion", seccion);
        payload.put("autorId", autorId);
        if (campos.length >= 4 && !campos[3].trim().isEmpty()) {
            payload.put("editorial", campos[3].trim());
        }

        ConectorApi.RespuestaHttp res = conector.enviarConAuth("/api/libros", payload.toString());
        return switch (res.codigo()) {
            case 201 -> "Registro exitoso. Se guardo el libro: " + titulo;
            case 401 -> "Acceso denegado (401): verifica usuario y contrasena en credenciales.txt.";
            case 404 -> "No se encontro ningun autor con el id " + autorId + ".";
            case 400 -> "Faltan datos obligatorios para guardar el libro.";
            default -> "La API respondio con codigo " + res.codigo() + ".";
        };
    }

    private String textoMoneda(double valor) {
        return valor == (long) valor ? String.valueOf((long) valor) : String.valueOf(valor);
    }
}
