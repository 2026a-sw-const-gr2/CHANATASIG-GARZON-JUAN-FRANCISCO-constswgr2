package com.animebook.catalogo.api_catalogo.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
@Data
public class ComicDTO {
    private Integer idComic;
    @NotBlank(message = "El titulo del comic no puede estar vacío")
    private String titulo;

    
    private String sinopsis;

    @NotBlank(message = "La franquicia del comic no puede estar vacía")
    private String franquicia;
    @PastOrPresent(message = "La fecha de publicación no puede ser futura")
    private LocalDate fechaPublicacion;
    @NotBlank(message = "El nombre del autor del comic no puede estar vacío")
    private String nombreAutor;
    @NotBlank(message = "El nombre del genero del comic no puede estar vacío")
    private String nombreGenero;

}
