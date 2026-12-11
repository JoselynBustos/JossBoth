package mx.joss.biblioteca.service;

import mx.joss.biblioteca.client.ServicioMultasClient;
import mx.joss.biblioteca.dto.LibroVistaDTO;
import mx.joss.biblioteca.dto.NuevoLibroDTO;
import mx.joss.biblioteca.entity.AutorEntity;
import mx.joss.biblioteca.entity.LibroEntity;
import mx.joss.biblioteca.repo.RepositorioAutores;
import mx.joss.biblioteca.repo.RepositorioLibros;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class LibroService {

    private final RepositorioLibros repositorioLibros;
    private final RepositorioAutores repositorioAutores;
    private final ServicioMultasClient multasClient;

    public LibroService(RepositorioLibros repositorioLibros,
                        RepositorioAutores repositorioAutores,
                        ServicioMultasClient multasClient) {
        this.repositorioLibros = repositorioLibros;
        this.repositorioAutores = repositorioAutores;
        this.multasClient = multasClient;
    }

    @Transactional(readOnly = true)
    public List<LibroVistaDTO> obtenerTodos() {
        return repositorioLibros.findAll().stream()
                .map(this::convertirAVista)
                .toList();
    }

    @Transactional(readOnly = true)
    public LibroVistaDTO buscarPorId(Long id) {
        LibroEntity libro = repositorioLibros.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontro el libro con id " + id));
        return convertirAVista(libro);
    }

    @Transactional(readOnly = true)
    public List<LibroVistaDTO> buscarPorAutor(Long autorId) {
        if (!repositorioAutores.existsById(autorId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No se encontro el autor con id " + autorId);
        }
        return repositorioLibros.findByAutor_Id(autorId).stream()
                .map(this::convertirAVista)
                .toList();
    }

    @Transactional
    public LibroVistaDTO registrar(NuevoLibroDTO datos) {
        AutorEntity autor = repositorioAutores.findById(datos.autorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el autor con id " + datos.autorId()));

        String editorialLimpia = (datos.editorial() != null && !datos.editorial().isBlank())
                ? datos.editorial().trim()
                : null;

        LibroEntity nuevo = new LibroEntity(
                datos.titulo().trim(),
                datos.seccion().trim().toUpperCase(Locale.ROOT),
                editorialLimpia,
                autor
        );
        return convertirAVista(repositorioLibros.save(nuevo));
    }

    public LibroVistaDTO convertirAVista(LibroEntity libro) {
        Double multaDiaria = multasClient.consultarTarifaDiaria(libro.getSeccion());
        return new LibroVistaDTO(
                libro.getId(),
                libro.getTitulo(),
                libro.getSeccion(),
                libro.getEditorial(),
                libro.getAutor().getId(),
                libro.getAutor().getNombre(),
                multaDiaria
        );
    }
}
