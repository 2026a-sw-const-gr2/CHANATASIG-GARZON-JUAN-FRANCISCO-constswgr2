package com.animebook.catalogo.api_catalogo.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.animebook.catalogo.api_catalogo.dto.GeneroComicDTO;
import com.animebook.catalogo.api_catalogo.model.GeneroComic;
import com.animebook.catalogo.api_catalogo.repository.GeneroComicRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GeneroComicService {
    private final GeneroComicRepository generoComicRepository;

    public GeneroComicDTO saveGenero(GeneroComic genero){
        GeneroComic saved = upsertGenero(genero);

        GeneroComicDTO dto = new GeneroComicDTO();
        dto.setId(saved.getId());
        dto.setNombreGenero(saved.getNombreGenero());
        return dto;
    }

    public List<GeneroComicDTO> listAll(){
        return generoComicRepository.findAll()
            .stream()
            .map(g -> {
                GeneroComicDTO dto = new GeneroComicDTO();
                dto.setId(g.getId());
                dto.setNombreGenero(g.getNombreGenero());
                return dto;
            })
            .collect(Collectors.toList());
    }

    private GeneroComic upsertGenero(GeneroComic genero) {
        String nombreNormalizado = normalizeName(genero.getNombreGenero());
        genero.setNombreGenero(nombreNormalizado);

        Optional<GeneroComic> existente = generoComicRepository.findByNombreGeneroIgnoreCase(nombreNormalizado);
        if (existente.isPresent()) {
            GeneroComic saved = existente.get();
            saved.setNombreGenero(nombreNormalizado);
            return generoComicRepository.save(saved);
        }

        return generoComicRepository.save(genero);
    }

    private String normalizeName(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }
}
