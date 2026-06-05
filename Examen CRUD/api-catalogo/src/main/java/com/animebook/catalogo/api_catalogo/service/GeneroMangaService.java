package com.animebook.catalogo.api_catalogo.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.animebook.catalogo.api_catalogo.dto.GeneroMangaDTO;
import com.animebook.catalogo.api_catalogo.model.GeneroManga;
import com.animebook.catalogo.api_catalogo.repository.GeneroMangaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GeneroMangaService {
    private final GeneroMangaRepository generoMangaRepository;

    public GeneroMangaDTO saveGenero(GeneroManga genero){
        GeneroManga saved = upsertGenero(genero);

        GeneroMangaDTO dto = new GeneroMangaDTO();
        dto.setId(saved.getId());
        dto.setNombreGenero(saved.getNombreGenero());
        return dto;
    }

    public List<GeneroMangaDTO> listAll(){
        return generoMangaRepository.findAll()
            .stream()
            .map(g -> {
                GeneroMangaDTO dto = new GeneroMangaDTO();
                dto.setId(g.getId());
                dto.setNombreGenero(g.getNombreGenero());
                return dto;
            })
            .collect(Collectors.toList());
    }

    private GeneroManga upsertGenero(GeneroManga genero) {
        String nombreNormalizado = normalizeName(genero.getNombreGenero());
        genero.setNombreGenero(nombreNormalizado);

        Optional<GeneroManga> existente = generoMangaRepository.findByNombreGeneroIgnoreCase(nombreNormalizado);
        if (existente.isPresent()) {
            GeneroManga saved = existente.get();
            saved.setNombreGenero(nombreNormalizado);
            return generoMangaRepository.save(saved);
        }

        return generoMangaRepository.save(genero);
    }

    private String normalizeName(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }
}
