package com.animebook.catalogo.api_catalogo.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.animebook.catalogo.api_catalogo.dto.GeneroLibroDTO;
import com.animebook.catalogo.api_catalogo.model.GeneroLibro;
import com.animebook.catalogo.api_catalogo.repository.GeneroLibroRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GeneroLibroService {
    private final GeneroLibroRepository generoLibroRepository;

    public GeneroLibroDTO saveGenero(GeneroLibro genero){
        GeneroLibro saved = upsertGenero(genero);

        GeneroLibroDTO dto = new GeneroLibroDTO();
        dto.setId(saved.getId());
        dto.setNombreGenero(saved.getNombreGenero());
        return dto;
    }

    public List<GeneroLibroDTO> listAll(){
        return generoLibroRepository.findAll()
            .stream()
            .map(g -> {
                GeneroLibroDTO dto = new GeneroLibroDTO();
                dto.setId(g.getId());
                dto.setNombreGenero(g.getNombreGenero());
                return dto;
            })
            .collect(Collectors.toList());
    }

    private GeneroLibro upsertGenero(GeneroLibro genero) {
        String nombreNormalizado = normalizeName(genero.getNombreGenero());
        genero.setNombreGenero(nombreNormalizado);

        Optional<GeneroLibro> existente = generoLibroRepository.findByNombreGeneroIgnoreCase(nombreNormalizado);
        if (existente.isPresent()) {
            GeneroLibro saved = existente.get();
            saved.setNombreGenero(nombreNormalizado);
            return generoLibroRepository.save(saved);
        }

        return generoLibroRepository.save(genero);
    }

    private String normalizeName(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }
}
