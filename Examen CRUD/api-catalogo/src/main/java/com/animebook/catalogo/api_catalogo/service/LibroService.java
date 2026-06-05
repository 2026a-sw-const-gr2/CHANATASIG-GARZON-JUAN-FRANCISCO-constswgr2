package com.animebook.catalogo.api_catalogo.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.animebook.catalogo.api_catalogo.dto.LibroDTO;
import com.animebook.catalogo.api_catalogo.model.Autor;
import com.animebook.catalogo.api_catalogo.model.Libro;
import com.animebook.catalogo.api_catalogo.model.GeneroLibro;
import com.animebook.catalogo.api_catalogo.repository.AutorRepository;
import com.animebook.catalogo.api_catalogo.repository.LibroRepository;
import com.animebook.catalogo.api_catalogo.repository.GeneroLibroRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LibroService {
    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final GeneroLibroRepository generoLibroRepository;
    // MANTENIMIENTO PERFECTIVO: se reemplaza RestTemplate + notifyExternal por EventPublisherService (DRY).
    private final EventPublisherService eventPublisher;

    public LibroDTO save(Libro newLibro){
        Libro libro = prepareLibro(newLibro);
        Libro saved = libroRepository.save(libro);
        LibroDTO dto = toDTO(saved);
        eventPublisher.publish("Libro", "CREATE", saved.getTitulo(), "Registro de nuevo libro", dto);
        return dto;
    }

    public List<LibroDTO> findAll(){
        return libroRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Optional<LibroDTO> findById(Integer id){
        return libroRepository.findById(id).map(l -> {
            LibroDTO dto = toDTO(l);
            // MANTENIMIENTO CORRECTIVO: "READ" no existe en el contrato del Nest; se usa "QUERY".
            eventPublisher.publish("Libro", "QUERY", l.getTitulo(), "Consulta de libro por id", dto);
            return dto;
        });
    }

    public Optional<LibroDTO> update(Integer id, Libro updated){
        return libroRepository.findById(id).map(existing -> {
            existing.setTitulo(updated.getTitulo());
            existing.setSinopsis(updated.getSinopsis());
            existing.setFechaPublicacion(updated.getFechaPublicacion());
            existing.setAutor(resolveAutor(updated.getAutor()));
            existing.setGenero(resolveGenero(updated.getGenero()));
            Libro saved = libroRepository.save(existing);
            LibroDTO dto = toDTO(saved);
            eventPublisher.publish("Libro", "UPDATE", saved.getTitulo(), "Actualizacion de libro", dto);
            return dto;
        });
    }

    public void delete(Integer id){
        libroRepository.findById(id).ifPresent(l -> {
            LibroDTO dto = toDTO(l);
            libroRepository.delete(l);
            eventPublisher.publish("Libro", "DELETE", l.getTitulo(), "Eliminación de libro", dto);
        });
    }

    private LibroDTO toDTO(Libro libro) {
        LibroDTO dto = new LibroDTO();
        dto.setIdLibro(libro.getIdLibro());
        dto.setTitulo(libro.getTitulo());
        dto.setSinopsis(libro.getSinopsis());
        dto.setFechaPublicacion(libro.getFechaPublicacion());
        if (libro.getAutor() != null) {
            dto.setNombreAutor(libro.getAutor().getNombre());
        }
        if (libro.getGenero() != null) {
            dto.setNombreGenero(libro.getGenero().getNombreGenero());
        }
        return dto;
    }

    private Libro prepareLibro(Libro libro) {
        libro.setAutor(resolveAutor(libro.getAutor()));
        libro.setGenero(resolveGenero(libro.getGenero()));
        return libro;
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

    private GeneroLibro resolveGenero(GeneroLibro genero) {
        if (genero == null) {
            return null;
        }

        String nombreNormalizado = normalizeName(genero.getNombreGenero());
        genero.setNombreGenero(nombreNormalizado);

        if (genero.getId() != null) {
            return generoLibroRepository.findById(genero.getId())
                .map(existing -> {
                    existing.setNombreGenero(nombreNormalizado);
                    return generoLibroRepository.save(existing);
                })
                .orElseGet(() -> generoLibroRepository.save(genero));
        }

        return generoLibroRepository.findByNombreGeneroIgnoreCase(nombreNormalizado)
            .map(existing -> {
                existing.setNombreGenero(nombreNormalizado);
                return generoLibroRepository.save(existing);
            })
            .orElseGet(() -> generoLibroRepository.save(genero));
    }

    private String normalizeName(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }
}
