package com.animebook.catalogo.api_catalogo.model;

// IMPORTANTE: Cambiamos el import aquí
import jakarta.persistence.Id; 
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "mangas")
public class Manga extends Catalogo {
    @Id // Ahora este @Id sí es de Jakarta Persistence
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_manga")
    private Integer idManga;

    @Column(name = "volumen")
    private Integer volumen;

    @Column(name = "estado", length = 20)
    private String estado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_genero_manga", nullable = false)
    private GeneroManga genero;
}