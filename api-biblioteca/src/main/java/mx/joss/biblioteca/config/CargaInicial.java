package mx.joss.biblioteca.config;

import mx.joss.biblioteca.entity.AutorEntity;
import mx.joss.biblioteca.entity.LibroEntity;
import mx.joss.biblioteca.repo.RepositorioAutores;
import mx.joss.biblioteca.repo.RepositorioLibros;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CargaInicial {

    @Bean
    public ApplicationRunner sembrarCatalogo(RepositorioAutores autores, RepositorioLibros libros) {
        return args -> {
            if (autores.count() > 0) {
                return;
            }
            AutorEntity cortazar = autores.save(new AutorEntity("Julio Cortazar", "Argentina"));
            AutorEntity castellanos = autores.save(new AutorEntity("Rosario Castellanos", "Mexico"));
            AutorEntity borges = autores.save(new AutorEntity("Jorge Luis Borges", "Argentina"));
            AutorEntity sagan = autores.save(new AutorEntity("Carl Sagan", "Estados Unidos"));

            libros.saveAll(List.of(
                    new LibroEntity("Rayuela", "FICCION", "Alfaguara", cortazar),
                    new LibroEntity("Bestiario", "FICCION", "Sudamericana", cortazar),
                    new LibroEntity("Balun Canan", "HISTORIA", "FCE", castellanos),
                    new LibroEntity("Ficciones", "ACADEMICO", "Debolsillo", borges),
                    new LibroEntity("Cosmos", "TECNOLOGIA", "Planeta", sagan)
            ));
        };
    }
}
