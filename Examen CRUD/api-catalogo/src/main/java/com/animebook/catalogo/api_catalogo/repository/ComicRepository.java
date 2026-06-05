package com.animebook.catalogo.api_catalogo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.animebook.catalogo.api_catalogo.model.Comic;

@Repository
public interface ComicRepository extends JpaRepository<Comic, Integer> {
    
}
