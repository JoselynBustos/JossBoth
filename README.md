# Sistema de Biblioteca - Proyecto Integrador

Aplicacion distribuida en Java y Spring Boot formada por tres componentes conectados mediante HTTP:

- **`api-biblioteca/`**: Servicio principal en Spring Boot con base de datos MySQL 8, relacion 1 a muchos (`Autor -> Libros`), consultas `GET` publicas y escrituras `POST` protegidas con Basic Auth.
- **`api-multas/`**: Servicio auxiliar en Spring Boot sin base de datos dedicado exclusivamente al calculo de multas por atraso segun la seccion del libro y los dias de retraso.
- **`bot-joss/`**: Bot de Telegram en Java que corre localmente y consume unicamente la API del servicio principal.

---

## Datos del despliegue en la nube

- **Repositorio GitHub:** `https://github.com/JoselynBustos/JossBoth`
- **URL Servicio Principal:** `http://129.146.58.0:8080/joss-api`
- **URL Servicio Auxiliar (multas):** `http://129.146.58.0:8080/joss-multas`
- **Username del Bot de Telegram:** `@biblioteca_joss_bot`
- **Credenciales de prueba (Basic Auth):**
  - Usuario (`BIBLIOTECA_USER`): `joss`
  - Contrasena (`BIBLIOTECA_PASS`): `biblio2026`

---

## Tarifas de multa por seccion (`api-multas`)

| Seccion | Multa diaria (MXN) |
| :--- | :---: |
| `INFANTIL` | $6.00 |
| `FICCION` | $8.00 |
| `HISTORIA` | $10.00 |
| `ARTE` | $14.00 |
| `TECNOLOGIA` | $18.00 |
| `ACADEMICO` | $22.00 |
| Otra seccion (default) | $10.00 |

### Endpoints del servicio auxiliar (maximo 2)
- `GET /multas/calcular?seccion=FICCION&dias=3` → regresa `seccion`, `diasAtraso`, `multaPorDia` y `multaTotal`.
- `GET /multas/tarifas` → devuelve el catalogo completo de tarifas por seccion.

---

## Endpoints del servicio principal (`api-biblioteca`)

| Metodo | Ruta | Acceso | Respuestas |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/libros` | Publico | `200` listado de libros (incluye `multaPorDia` desde el auxiliar) |
| `GET` | `/api/libros/{id}` | Publico | `200` detalle del libro, o `404` si no existe |
| `GET` | `/api/autores` | Publico | `200` listado de autores con sus libros (relacion 1:N) |
| `GET` | `/api/autores/{id}/libros` | Publico | `200` libros de un autor, o `404` si el autor no existe |
| `POST` | `/api/libros` | Basic Auth | `201` creado, `400` datos faltantes, `401` sin/malas credenciales |
| `POST` | `/api/autores` | Basic Auth | `201` creado, `400` datos faltantes, `401` sin/malas credenciales |

> Si el servicio auxiliar no responde o se encuentra apagado, `ServicioMultasClient` captura la excepcion (timeout de 3 segundos) y regresa `null`. El servicio principal responde `200` normalmente omitiendo el campo `multaPorDia` del JSON.

### Variables de entorno del servicio principal
- `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DB`, `MYSQL_USER`, `MYSQL_PASS`
- `BIBLIOTECA_USER`, `BIBLIOTECA_PASS`
- `MULTAS_API_URL` (URL del servicio auxiliar)
- `PORT`

---

## Como ejecutar el bot de Telegram

1. Dentro de la carpeta `bot-joss/` (al lado de `pom.xml`), crea dos archivos locales que **no se suben a GitHub** (ya estan ignorados en `.gitignore`):
   - `token.txt`: pega el token de `@BotFather` en una sola linea.
   - `credenciales.txt`: escribe `joss:biblio2026` (formato `usuario:contrasena`) en una sola linea.
2. Verifica que `BotJoss.java` tenga `biblioteca_joss_bot` y que `ConectorApi.java` apunte a `http://129.146.58.0:8080/joss-api`.
3. Abre `bot-joss/` en IntelliJ IDEA y ejecuta `mx.joss.bot.AplicacionBot` (o `mx.joss.bot.ConsolaLocal` para probar en terminal).

### Comandos del bot
- `menu` → muestra los comandos disponibles
- `listar` → lista los libros del catalogo con su multa diaria
- `buscar <id>` → muestra el detalle de un libro por id (ejemplo: `buscar 1`)
- `autores` → muestra los autores junto con los libros de cada uno
- `agregar Titulo | Seccion | AutorId | Editorial` → registra un libro nuevo usando Basic Auth (ejemplo: `agregar El Aleph | ACADEMICO | 3 | Debolsillo`)
