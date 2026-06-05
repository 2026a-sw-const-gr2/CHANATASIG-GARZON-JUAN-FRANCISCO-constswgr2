package com.animebook.catalogo.api_catalogo.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.animebook.catalogo.api_catalogo.model.Autor;

@Repository

public interface AutorRepository extends JpaRepository<Autor, Integer> {

	java.util.Optional<Autor> findByNombreIgnoreCase(String nombre);

}
