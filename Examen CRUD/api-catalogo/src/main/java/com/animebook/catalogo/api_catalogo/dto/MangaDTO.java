package com.animebook.catalogo.api_catalogo.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

@Data
public class MangaDTO {
    private Integer idManga;
    private String titulo;
    private String sinopsis;
    @PastOrPresent
    private LocalDate fechaPublicacion;
    private String nombreAutor;
    private String nombreGenero;
    private Integer volumen;
    private String estado;
}
