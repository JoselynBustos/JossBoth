package mx.joss.biblioteca.service;

import mx.joss.biblioteca.dto.AutorVistaDTO;
import mx.joss.biblioteca.dto.LibroVistaDTO;
import mx.joss.biblioteca.dto.NuevoAutorDTO;
import mx.joss.biblioteca.entity.AutorEntity;
import mx.joss.biblioteca.repo.RepositorioAutores;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AutorService {

    private final RepositorioAutores repositorioAutores;
    private final LibroService libroService;

    public AutorService(RepositorioAutores repositorioAutores, LibroService libroService) {
        this.repositorioAutores = repositorioAutores;
        this.libroService = libroService;
    }

    @Transactional(readOnly = true)
    public List<AutorVistaDTO> obtenerTodosConLibros() {
        return repositorioAutores.findAll().stream()
                .map(this::convertirAVista)
                .toList();
    }

    @Transactional
    public AutorVistaDTO registrar(NuevoAutorDTO datos) {
        String paisLimpio = (datos.pais() != null && !datos.pais().isBlank())
                ? datos.pais().trim()
                : null;
        AutorEntity guardado = repositorioAutores.save(new AutorEntity(datos.nombre().trim(), paisLimpio));
        return convertirAVista(guardado);
    }

    private AutorVistaDTO convertirAVista(AutorEntity autor) {
        List<LibroVistaDTO> libros = autor.getLibros().stream()
                .map(libroService::convertirAVista)
                .toList();
        return new AutorVistaDTO(autor.getId(), autor.getNombre(), autor.getPais(), libros);
    }
}
