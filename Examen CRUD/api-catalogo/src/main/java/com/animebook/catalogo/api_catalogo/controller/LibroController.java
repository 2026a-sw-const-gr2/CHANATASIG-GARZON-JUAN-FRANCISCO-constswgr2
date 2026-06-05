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

import com.animebook.catalogo.api_catalogo.dto.LibroDTO;
import com.animebook.catalogo.api_catalogo.model.Libro;
import com.animebook.catalogo.api_catalogo.service.LibroService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {
    private final LibroService libroService;

    @PostMapping
    // MANTENIMIENTO CORRECTIVO: se eliminó el envío de evento aquí (estaba duplicado con LibroService.save). El evento se publica SOLO en el Service.
    // MANTENIMIENTO PREVENTIVO: se añadió @Valid para que se ejecuten las validaciones del DTO/entidad.
    public ResponseEntity<LibroDTO> create(@Valid @RequestBody Libro libro){
        LibroDTO saved = libroService.save(libro);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<LibroDTO>> listAll(){
        return new ResponseEntity<>(libroService.findAll(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroDTO> getById(@PathVariable Integer id){
        return libroService.findById(id)
            .map(l -> new ResponseEntity<>(l, HttpStatus.OK))
            .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    // MANTENIMIENTO CORRECTIVO: se eliminó el envío de evento aquí (estaba duplicado con LibroService.update). El evento se publica SOLO en el Service.
    // MANTENIMIENTO PREVENTIVO: se añadió @Valid para que se ejecuten las validaciones del DTO/entidad.
    public ResponseEntity<LibroDTO> update(@PathVariable Integer id, @Valid @RequestBody Libro libro){
        return libroService.update(id, libro)
            .map(l -> new ResponseEntity<>(l, HttpStatus.OK))
            .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id){
        libroService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
