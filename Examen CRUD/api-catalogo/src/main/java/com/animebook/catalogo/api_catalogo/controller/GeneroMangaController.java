package com.animebook.catalogo.api_catalogo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.animebook.catalogo.api_catalogo.dto.GeneroMangaDTO;
import com.animebook.catalogo.api_catalogo.model.GeneroManga;
import com.animebook.catalogo.api_catalogo.service.GeneroMangaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/generos-mangas")
@RequiredArgsConstructor
public class GeneroMangaController {
    private final GeneroMangaService generoMangaService;

    @PostMapping
    public ResponseEntity<GeneroMangaDTO> createGenero(@RequestBody GeneroManga genero){
        GeneroMangaDTO dto = generoMangaService.saveGenero(genero);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<GeneroMangaDTO>> listAll(){
        return new ResponseEntity<>(generoMangaService.listAll(), HttpStatus.OK);
    }
}
