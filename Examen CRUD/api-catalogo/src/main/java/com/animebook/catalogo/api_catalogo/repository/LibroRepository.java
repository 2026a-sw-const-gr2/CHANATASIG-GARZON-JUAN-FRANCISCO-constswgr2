package com.animebook.catalogo.api_catalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.animebook.catalogo.api_catalogo.model.Libro;

public interface LibroRepository extends JpaRepository<Libro, Integer> {

}
