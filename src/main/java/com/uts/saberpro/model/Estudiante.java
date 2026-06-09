package com.uts.saberpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "estudiantes")
@PrimaryKeyJoinColumn(name = "usuario_id")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Estudiante extends Usuario {

    @Column(length = 30, unique = true)
    private String numeroRegistro;

    @Column(nullable = false, length = 100)
    private String programa;

    @Column(nullable = false, length = 20)
    private String tipoPrograma; // Profesional / Tecnología

    @Column(nullable = false)
    private Integer semestre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coordinador_id")
    private Coordinador coordinador;

    @OneToMany(mappedBy = "estudiante", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @OrderBy("fechaExamen DESC")
    private List<ResultadoSaberPro> resultados;
}
