package com.animebook.catalogo.api_catalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.animebook.catalogo.api_catalogo.model.Manga;

public interface MangaRepository extends JpaRepository<Manga, Integer> {

}
