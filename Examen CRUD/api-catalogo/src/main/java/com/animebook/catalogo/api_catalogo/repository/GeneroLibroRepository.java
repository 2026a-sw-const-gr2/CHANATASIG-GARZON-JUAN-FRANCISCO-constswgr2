package com.animebook.catalogo.api_catalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.animebook.catalogo.api_catalogo.model.GeneroLibro;

@Repository
public interface GeneroLibroRepository extends JpaRepository<GeneroLibro, Integer> {

	java.util.Optional<GeneroLibro> findByNombreGeneroIgnoreCase(String nombreGenero);

}
