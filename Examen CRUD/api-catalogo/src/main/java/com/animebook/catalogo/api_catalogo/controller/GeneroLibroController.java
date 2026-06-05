package com.animebook.catalogo.api_catalogo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.animebook.catalogo.api_catalogo.dto.GeneroLibroDTO;
import com.animebook.catalogo.api_catalogo.model.GeneroLibro;
import com.animebook.catalogo.api_catalogo.service.GeneroLibroService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/generos-libros")
@RequiredArgsConstructor
public class GeneroLibroController {
    private final GeneroLibroService generoLibroService;

    @PostMapping
    public ResponseEntity<GeneroLibroDTO> createGenero(@RequestBody GeneroLibro genero){
        GeneroLibroDTO dto = generoLibroService.saveGenero(genero);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<GeneroLibroDTO>> listAll(){
        return new ResponseEntity<>(generoLibroService.listAll(), HttpStatus.OK);
    }
}
