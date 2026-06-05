package com.animebook.catalogo.api_catalogo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.animebook.catalogo.api_catalogo.dto.MangaDTO;
import com.animebook.catalogo.api_catalogo.model.Manga;
import com.animebook.catalogo.api_catalogo.service.MangaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/mangas")
@RequiredArgsConstructor
public class MangaController {
    private final MangaService mangaService;

    @PostMapping
    // MANTENIMIENTO PREVENTIVO: se añadió @Valid para que se ejecuten las validaciones del DTO/entidad.
    public ResponseEntity<MangaDTO> create(@Valid @RequestBody Manga manga){
        MangaDTO saved = mangaService.save(manga);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<MangaDTO>> listAll(){
        return new ResponseEntity<>(mangaService.findAll(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MangaDTO> getById(@PathVariable Integer id){
        return mangaService.findById(id)
            .map(m -> new ResponseEntity<>(m, HttpStatus.OK))
            .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    // MANTENIMIENTO PREVENTIVO: se añadió @Valid para que se ejecuten las validaciones del DTO/entidad.
    public ResponseEntity<MangaDTO> update(@PathVariable Integer id, @Valid @RequestBody Manga manga){
        return mangaService.update(id, manga)
            .map(m -> new ResponseEntity<>(m, HttpStatus.OK))
            .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id){
        mangaService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
