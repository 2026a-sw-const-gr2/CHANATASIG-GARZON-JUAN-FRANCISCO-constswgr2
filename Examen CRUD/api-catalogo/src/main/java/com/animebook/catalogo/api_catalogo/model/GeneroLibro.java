package com.animebook.catalogo.api_catalogo.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "generos_libros")
public class GeneroLibro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_genero_libro") // Primary Key autoincremental
    private Integer id;

    @Column(name = "nombre_genero_libro", nullable = false, length = 50, unique = true)
    private String nombreGenero;


    @OneToMany(mappedBy = "genero")
    @JsonIgnore // Evita bucles infinitos al convertir a JSON
    private List<Libro> libros;

}
