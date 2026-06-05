package com.animebook.catalogo.api_catalogo.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.animebook.catalogo.api_catalogo.dto.ComicDTO;
import com.animebook.catalogo.api_catalogo.model.Autor;
import com.animebook.catalogo.api_catalogo.model.Comic;
import com.animebook.catalogo.api_catalogo.model.GeneroComic;
import com.animebook.catalogo.api_catalogo.repository.AutorRepository;
import com.animebook.catalogo.api_catalogo.repository.ComicRepository;
import com.animebook.catalogo.api_catalogo.repository.GeneroComicRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComicService {
    private final ComicRepository comicRepository;
    private final AutorRepository autorRepository;
    private final GeneroComicRepository generoComicRepository;
    // MANTENIMIENTO PERFECTIVO: se reemplaza RestTemplate + notifyExternal por EventPublisherService (DRY).
    private final EventPublisherService eventPublisher;

    public ComicDTO save(Comic newComic){
        Comic comic = prepareComic(newComic);
        comic = comicRepository.save(comic);
        ComicDTO dto = toDTO(comic);
        eventPublisher.publish("Comic", "CREATE", comic.getTitulo(), "Registro de nuevo comic", dto);
        return dto;
    }

    public List<ComicDTO> findAll(){
        return comicRepository.findAll()
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    public Optional<ComicDTO> findById(Integer id){
        return comicRepository.findById(id).map(c -> {
            ComicDTO dto = toDTO(c);
            // MANTENIMIENTO CORRECTIVO: "READ" no existe en el contrato del Nest; se usa "QUERY".
            eventPublisher.publish("Comic", "QUERY", c.getTitulo(), "Consulta de comic por id", dto);
            return dto;
        });
    }

    public Optional<ComicDTO> update(Integer id, Comic updated){
        return comicRepository.findById(id).map(existing -> {
            existing.setTitulo(updated.getTitulo());
            existing.setSinopsis(updated.getSinopsis());
            existing.setFechaPublicacion(updated.getFechaPublicacion());
            existing.setAutor(resolveAutor(updated.getAutor()));
            existing.setFranquicia(updated.getFranquicia());
            existing.setGenero(resolveGenero(updated.getGenero()));
            Comic saved = comicRepository.save(existing);
            ComicDTO dto = toDTO(saved);
            eventPublisher.publish("Comic", "UPDATE", saved.getTitulo(), "Actualizacion de comic", dto);
            return dto;
        });
    }

    public void delete(Integer id){
        comicRepository.findById(id).ifPresent(c -> {
            ComicDTO dto = toDTO(c);
            comicRepository.delete(c);
            eventPublisher.publish("Comic", "DELETE", c.getTitulo(), "Eliminación de comic", dto);
        });
    }

    private ComicDTO toDTO(Comic comic){
        ComicDTO dto = new ComicDTO();
        dto.setIdComic(comic.getIdComic());
        dto.setTitulo(comic.getTitulo());
        dto.setSinopsis(comic.getSinopsis());
        dto.setFranquicia(comic.getFranquicia());
        dto.setFechaPublicacion(comic.getFechaPublicacion());
        if (comic.getAutor() != null) dto.setNombreAutor(comic.getAutor().getNombre());
        if (comic.getGenero() != null) dto.setNombreGenero(comic.getGenero().getNombreGenero());
        return dto;
    }

    private Comic prepareComic(Comic comic) {
        comic.setAutor(resolveAutor(comic.getAutor()));
        comic.setGenero(resolveGenero(comic.getGenero()));
        return comic;
    }

    private Autor resolveAutor(Autor autor) {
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

    private GeneroComic resolveGenero(GeneroComic genero) {
        if (genero == null) {
            return null;
        }

        String nombreNormalizado = normalizeName(genero.getNombreGenero());
        genero.setNombreGenero(nombreNormalizado);

        if (genero.getId() != null) {
            return generoComicRepository.findById(genero.getId())
                .map(existing -> {
                    existing.setNombreGenero(nombreNormalizado);
                    return generoComicRepository.save(existing);
                })
                .orElseGet(() -> generoComicRepository.save(genero));
        }

        return generoComicRepository.findByNombreGeneroIgnoreCase(nombreNormalizado)
            .map(existing -> {
                existing.setNombreGenero(nombreNormalizado);
                return generoComicRepository.save(existing);
            })
            .orElseGet(() -> generoComicRepository.save(genero));
    }

    private String normalizeName(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }

}
