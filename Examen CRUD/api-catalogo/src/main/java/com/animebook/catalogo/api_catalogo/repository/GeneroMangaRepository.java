package com.animebook.catalogo.api_catalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.animebook.catalogo.api_catalogo.model.GeneroManga;

@Repository
public interface GeneroMangaRepository extends JpaRepository<GeneroManga, Integer> {

	java.util.Optional<GeneroManga> findByNombreGeneroIgnoreCase(String nombreGenero);

}
