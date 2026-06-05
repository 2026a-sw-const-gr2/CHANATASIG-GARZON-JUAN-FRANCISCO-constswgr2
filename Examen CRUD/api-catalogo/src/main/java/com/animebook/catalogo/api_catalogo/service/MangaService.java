package com.animebook.catalogo.api_catalogo.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.animebook.catalogo.api_catalogo.dto.MangaDTO;
import com.animebook.catalogo.api_catalogo.model.Autor;
import com.animebook.catalogo.api_catalogo.model.Manga;
import com.animebook.catalogo.api_catalogo.model.GeneroManga;
import com.animebook.catalogo.api_catalogo.repository.AutorRepository;
import com.animebook.catalogo.api_catalogo.repository.MangaRepository;
import com.animebook.catalogo.api_catalogo.repository.GeneroMangaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MangaService {
    private final MangaRepository mangaRepository;
    private final AutorRepository autorRepository;
    private final GeneroMangaRepository generoMangaRepository;
    // MANTENIMIENTO PERFECTIVO: se reemplaza RestTemplate + notifyExternal por EventPublisherService (DRY).
    private final EventPublisherService eventPublisher;

    public MangaDTO save(Manga newManga){
        Manga manga = prepareManga(newManga);
        Manga saved = mangaRepository.save(manga);
        MangaDTO dto = toDTO(saved);
        eventPublisher.publish("Manga", "CREATE", saved.getTitulo(), "Registro de nuevo manga", dto);
        return dto;
    }

    public List<MangaDTO> findAll(){
        return mangaRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Optional<MangaDTO> findById(Integer id){
        return mangaRepository.findById(id).map(m -> {
            MangaDTO dto = toDTO(m);
            // MANTENIMIENTO CORRECTIVO: "READ" no existe en el contrato del Nest; se usa "QUERY".
            eventPublisher.publish("Manga", "QUERY", m.getTitulo(), "Consulta de manga por id", dto);
            return dto;
        });
    }

    public Optional<MangaDTO> update(Integer id, Manga updated){
        return mangaRepository.findById(id).map(existing -> {
            existing.setTitulo(updated.getTitulo());
            existing.setSinopsis(updated.getSinopsis());
            existing.setFechaPublicacion(updated.getFechaPublicacion());
            existing.setAutor(resolveAutor(updated.getAutor()));
            existing.setVolumen(updated.getVolumen());
            existing.setEstado(updated.getEstado());
            existing.setGenero(resolveGenero(updated.getGenero()));
            Manga saved = mangaRepository.save(existing);
            MangaDTO dto = toDTO(saved);
            eventPublisher.publish("Manga", "UPDATE", saved.getTitulo(), "Actualizacion de manga", dto);
            return dto;
        });
    }

    public void delete(Integer id){
        mangaRepository.findById(id).ifPresent(m -> {
            MangaDTO dto = toDTO(m);
            mangaRepository.delete(m);
            eventPublisher.publish("Manga", "DELETE", m.getTitulo(), "Eliminación de manga", dto);
        });
    }

    private MangaDTO toDTO(Manga manga) {
        MangaDTO dto = new MangaDTO();
        dto.setIdManga(manga.getIdManga());
        dto.setTitulo(manga.getTitulo());
        dto.setSinopsis(manga.getSinopsis());
        dto.setFechaPublicacion(manga.getFechaPublicacion());
        dto.setVolumen(manga.getVolumen());
        dto.setEstado(manga.getEstado());
        if (manga.getAutor() != null) {
            dto.setNombreAutor(manga.getAutor().getNombre());
        }
        if (manga.getGenero() != null) {
            dto.setNombreGenero(manga.getGenero().getNombreGenero());
        }
        return dto;
    }

    private Manga prepareManga(Manga manga) {
        manga.setAutor(resolveAutor(manga.getAutor()));
        manga.setGenero(resolveGenero(manga.getGenero()));
        return manga;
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

    private GeneroManga resolveGenero(GeneroManga genero) {
        if (genero == null) {
            return null;
        }

        String nombreNormalizado = normalizeName(genero.getNombreGenero());
        genero.setNombreGenero(nombreNormalizado);

        if (genero.getId() != null) {
            return generoMangaRepository.findById(genero.getId())
                .map(existing -> {
                    existing.setNombreGenero(nombreNormalizado);
                    return generoMangaRepository.save(existing);
                })
                .orElseGet(() -> generoMangaRepository.save(genero));
        }

        return generoMangaRepository.findByNombreGeneroIgnoreCase(nombreNormalizado)
            .map(existing -> {
                existing.setNombreGenero(nombreNormalizado);
                return generoMangaRepository.save(existing);
            })
            .orElseGet(() -> generoMangaRepository.save(genero));
    }

    private String normalizeName(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }
}
