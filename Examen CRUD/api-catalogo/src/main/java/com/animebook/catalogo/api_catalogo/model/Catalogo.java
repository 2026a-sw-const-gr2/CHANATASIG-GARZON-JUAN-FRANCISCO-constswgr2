package com.animebook.catalogo.api_catalogo.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@MappedSuperclass
public abstract class Catalogo {
    
    @NotBlank(message = "El título es obligatorio") // MANTENIMIENTO PREVENTIVO: validación mínima sobre el título
    @Column(name = "titulo", nullable = false, length = 100)
    private String titulo;

    @Column(columnDefinition = "TEXT") // Permite textos largos para la sinopsis
    private String sinopsis;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_autor", nullable = false)
    private Autor autor;
    @Column(name = "fecha_publicacion")
    private LocalDate fechaPublicacion;
}