package com.animebook.catalogo.api_catalogo.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.animebook.catalogo.api_catalogo.dto.AutorDTO;
import com.animebook.catalogo.api_catalogo.model.Autor;
import com.animebook.catalogo.api_catalogo.repository.AutorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AutorService {
    private final AutorRepository autorRepository;
    // MANTENIMIENTO PERFECTIVO: se reemplaza RestTemplate + notifyExternal por EventPublisherService (DRY).
    private final EventPublisherService eventPublisher;

    public AutorDTO save(Autor newAutor) {
        Autor autor = upsertAutor(newAutor);
        AutorDTO dto = toDTO(autor);
        eventPublisher.publish("Autor", "CREATE", autor.getNombre(), "Registro de nuevo autor", dto);
        return dto;
    }

    public List<AutorDTO> findAll() {
        return autorRepository.findAll()
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public Optional<AutorDTO> findById(Integer id) {
        return autorRepository.findById(id).map(this::toDTO);
    }

    public Optional<AutorDTO> update(Integer id, Autor updated) {
        return autorRepository.findById(id).map(existing -> {
            existing.setNombre(normalizeName(updated.getNombre()));
            Autor saved = autorRepository.save(existing);
            AutorDTO dto = toDTO(saved);
            eventPublisher.publish("Autor", "UPDATE", saved.getNombre(), "Actualizacion de autor", dto);
            return dto;
        });
    }

    public void delete(Integer id) {
        autorRepository.deleteById(id);
    }

    private AutorDTO toDTO(Autor autor) {
        AutorDTO dto = new AutorDTO();
        dto.setId(autor.getIdAutorComic());
        dto.setNombre(autor.getNombre());
        return dto;
    }

    private Autor upsertAutor(Autor autor) {
        if (autor == null) {
            return null;
        }

        String nombreNormalizado = normalizeName(autor.getNombre());
        autor.setNombre(nombreNormalizado);

        if (autor.getIdAutorComic() != null) {
            return autorRepository.findById(autor.getIdAutorComic())
                .map(existing -> {
                    existing.setNombre(nombreNormalizado);
                    return autorRepository.save(existing);
                })
                .orElseGet(() -> autorRepository.save(autor));
        }

        return autorRepository.findByNombreIgnoreCase(nombreNormalizado)
            .map(existing -> {
                existing.setNombre(nombreNormalizado);
                return autorRepository.save(existing);
            })
            .orElseGet(() -> autorRepository.save(autor));
    }

    private String normalizeName(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }
}
