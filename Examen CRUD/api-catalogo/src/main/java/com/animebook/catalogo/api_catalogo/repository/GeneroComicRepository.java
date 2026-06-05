package com.animebook.catalogo.api_catalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.animebook.catalogo.api_catalogo.model.GeneroComic;

@Repository
public interface GeneroComicRepository extends JpaRepository<GeneroComic, Integer> {

	java.util.Optional<GeneroComic> findByNombreGeneroIgnoreCase(String nombreGenero);

}
