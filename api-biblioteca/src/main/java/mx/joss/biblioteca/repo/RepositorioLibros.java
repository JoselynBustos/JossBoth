package mx.joss.biblioteca.repo;

import mx.joss.biblioteca.entity.LibroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepositorioLibros extends JpaRepository<LibroEntity, Long> {
    List<LibroEntity> findByAutor_Id(Long autorId);
}
