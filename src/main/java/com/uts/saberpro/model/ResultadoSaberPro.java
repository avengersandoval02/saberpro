package com.uts.saberpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "resultados_saber_pro")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ResultadoSaberPro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @Column(nullable = false)
    private LocalDate fechaExamen;

    // ── Puntaje Global ──────────────────────────────────────────────────────
    @Column(nullable = false)
    private Double puntajeGlobal;

    @Column(length = 30)
    private String nivelGlobal;

    // ── Módulos Comunes ─────────────────────────────────────────────────────
    private Double comunicacionEscrita;
    private String comunicacionEscritaNivel;

    private Double razonamientoCuantitativo;
    private String razonamientoCuantitativoNivel;

    private Double lecturaCritica;
    private String lecturaCriticaNivel;

    private Double competenciasCiudadanas;
    private String competenciasCiudadanasNivel;

    private Double ingles;
    private String inglesNivel;   // A0, A1, A2, B1, B2, C1

    // ── Módulos Específicos ─────────────────────────────────────────────────
    private Double formulacionProyectos;
    private String formulacionProyectosNivel;

    private Double pensamientoCientifico;
    private String pensamientoCientificoNivel;

    private Double disenoSoftware;
    private String disenoSoftwareNivel;

    // ── Beneficios calculados ───────────────────────────────────────────────
    @Column(length = 30)
    private String nivelBeneficio;   // Superior / Nivel 4 / Nivel 3 / Nivel 2 / Nivel 1

    private Double notaTrabajoGrado; // 5.0, 4.5, 4.0, 3.5 o null

    private Double becaDerechosGrado; // porcentaje: 100, 75, 50, 25 o 0

    private LocalDate vigenciaBeneficio; // 1 año desde fechaExamen

    private Boolean anulado = false;

    // ── Helpers ─────────────────────────────────────────────────────────────
    @Transient
    public boolean tieneBeneficio() {
        return becaDerechosGrado != null && becaDerechosGrado > 0;
    }

    @Transient
    public String getPuntajeGlobalFormateado() {
        return puntajeGlobal != null ? String.format("%.0f", puntajeGlobal) : "-";
    }
}
