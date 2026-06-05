package com.animebook.catalogo.api_catalogo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "generos_comics")
public class GeneroComic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_genero_comic") // Primary Key autoincremental
    private Integer id;

    @Column(name = "nombre_genero_comic", nullable = false, length = 50, unique = true)
    private String nombreGenero;

    // Relación inversa: Un género puede estar en muchos cómics
    // El "mappedBy" debe coincidir con el nombre del atributo en Comic.java
    @OneToMany(mappedBy = "genero")
    @JsonIgnore // Evita bucles infinitos al convertir a JSON
    private List<Comic> comics;
}
