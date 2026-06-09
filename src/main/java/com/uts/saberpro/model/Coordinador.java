package com.uts.saberpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "coordinadores")
@PrimaryKeyJoinColumn(name = "usuario_id")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Coordinador extends Usuario {

    @Column(length = 100)
    private String areaAsignada;

    @OneToMany(mappedBy = "coordinador", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Estudiante> estudiantes;
}
