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

import com.animebook.catalogo.api_catalogo.dto.ComicDTO;
import com.animebook.catalogo.api_catalogo.model.Comic;
import com.animebook.catalogo.api_catalogo.service.ComicService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/comics")
@RequiredArgsConstructor
public class ComicController {
    private final ComicService comicService;

    @PostMapping
    // MANTENIMIENTO CORRECTIVO: se eliminó el envío de evento aquí (estaba duplicado con ComicService.save). El evento se publica SOLO en el Service.
    // MANTENIMIENTO PREVENTIVO: se añadió @Valid para que se ejecuten las validaciones del DTO/entidad.
    public ResponseEntity<ComicDTO> create(@Valid @RequestBody Comic comic){
        ComicDTO dto = comicService.save(comic);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ComicDTO>> listAll(){
        return new ResponseEntity<>(comicService.findAll(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComicDTO> getById(@PathVariable Integer id){
        return comicService.findById(id)
            .map(dto -> new ResponseEntity<>(dto, HttpStatus.OK))
            .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    // MANTENIMIENTO CORRECTIVO: se eliminó el envío de evento aquí (estaba duplicado con ComicService.update). El evento se publica SOLO en el Service.
    // MANTENIMIENTO PREVENTIVO: se añadió @Valid para que se ejecuten las validaciones del DTO/entidad.
    public ResponseEntity<ComicDTO> update(@PathVariable Integer id, @Valid @RequestBody Comic comic){
        return comicService.update(id, comic)
            .map(dto -> new ResponseEntity<>(dto, HttpStatus.OK))
            .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id){
        comicService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
