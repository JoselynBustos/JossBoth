package mx.joss.biblioteca.repo;

import mx.joss.biblioteca.entity.AutorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioAutores extends JpaRepository<AutorEntity, Long> {
}
