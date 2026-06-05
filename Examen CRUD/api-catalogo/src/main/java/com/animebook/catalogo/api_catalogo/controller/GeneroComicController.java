package com.animebook.catalogo.api_catalogo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.animebook.catalogo.api_catalogo.dto.GeneroComicDTO;
import com.animebook.catalogo.api_catalogo.model.GeneroComic;
import com.animebook.catalogo.api_catalogo.service.GeneroComicService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/generos-comics")
@RequiredArgsConstructor
public class GeneroComicController {
    private final GeneroComicService generoComicService;

    @PostMapping
    public ResponseEntity<GeneroComicDTO> createGenero(@RequestBody GeneroComic genero){
        GeneroComicDTO dto = generoComicService.saveGenero(genero);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<GeneroComicDTO>> listAll(){
        return new ResponseEntity<>(generoComicService.listAll(), HttpStatus.OK);
    }
}
