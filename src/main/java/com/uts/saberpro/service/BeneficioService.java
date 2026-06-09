package com.uts.saberpro.service;

import com.uts.saberpro.model.ResultadoSaberPro;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class BeneficioService {

    /**
     * Calcula y asigna los beneficios académicos según la resolución UTS
     * basada en el puntaje global Saber Pro.
     *
     * Criterios:
     *  > 241        → Superior   → Beca 100% + Nota 5.0
     *  191 - 240    → Nivel 4    → Beca 75%  + Nota 4.5
     *  156 - 190    → Nivel 3    → Beca 50%  + Nota 4.0
     *  126 - 155    → Nivel 2    → Beca 25%  + Nota 3.5
     *    0 - 125    → Nivel 1    → Sin beneficio
     */
    public void calcularBeneficios(ResultadoSaberPro resultado) {
        double puntaje = resultado.getPuntajeGlobal();

        if (puntaje > 241) {
            resultado.setNivelGlobal("Superior");
            resultado.setNivelBeneficio("Superior");
            resultado.setBecaDerechosGrado(100.0);
            resultado.setNotaTrabajoGrado(5.0);
        } else if (puntaje >= 191) {
            resultado.setNivelGlobal("Nivel 4");
            resultado.setNivelBeneficio("Nivel 4");
            resultado.setBecaDerechosGrado(75.0);
            resultado.setNotaTrabajoGrado(4.5);
        } else if (puntaje >= 156) {
            resultado.setNivelGlobal("Nivel 3");
            resultado.setNivelBeneficio("Nivel 3");
            resultado.setBecaDerechosGrado(50.0);
            resultado.setNotaTrabajoGrado(4.0);
        } else if (puntaje >= 126) {
            resultado.setNivelGlobal("Nivel 2");
            resultado.setNivelBeneficio("Nivel 2");
            resultado.setBecaDerechosGrado(25.0);
            resultado.setNotaTrabajoGrado(3.5);
        } else {
            resultado.setNivelGlobal("Nivel 1");
            resultado.setNivelBeneficio("Nivel 1");
            resultado.setBecaDerechosGrado(0.0);
            resultado.setNotaTrabajoGrado(null);
        }

        // Vigencia: 1 año a partir de la fecha del examen
        if (resultado.getFechaExamen() != null) {
            resultado.setVigenciaBeneficio(resultado.getFechaExamen().plusYears(1));
        }

        // Calcular niveles por competencia
        calcularNivelesCompetencias(resultado);
    }

    private void calcularNivelesCompetencias(ResultadoSaberPro r) {
        if (r.getComunicacionEscrita() != null)
            r.setComunicacionEscritaNivel(nivelGenerico(r.getComunicacionEscrita()));
        if (r.getRazonamientoCuantitativo() != null)
            r.setRazonamientoCuantitativoNivel(nivelGenerico(r.getRazonamientoCuantitativo()));
        if (r.getLecturaCritica() != null)
            r.setLecturaCriticaNivel(nivelGenerico(r.getLecturaCritica()));
        if (r.getCompetenciasCiudadanas() != null)
            r.setCompetenciasCiudadanasNivel(nivelGenerico(r.getCompetenciasCiudadanas()));
        if (r.getFormulacionProyectos() != null)
            r.setFormulacionProyectosNivel(nivelGenerico(r.getFormulacionProyectos()));
        if (r.getPensamientoCientifico() != null)
            r.setPensamientoCientificoNivel(nivelGenerico(r.getPensamientoCientifico()));
        if (r.getDisenoSoftware() != null)
            r.setDisenoSoftwareNivel(nivelGenerico(r.getDisenoSoftware()));
    }

    private String nivelGenerico(double puntaje) {
        if (puntaje >= 191) return "Nivel 4";
        if (puntaje >= 156) return "Nivel 3";
        if (puntaje >= 126) return "Nivel 2";
        return "Nivel 1";
    }

    public String getCssClaseNivel(String nivel) {
        if (nivel == null) return "nivel-0";
        return switch (nivel) {
            case "Superior" -> "nivel-superior";
            case "Nivel 4"  -> "nivel-4";
            case "Nivel 3"  -> "nivel-3";
            case "Nivel 2"  -> "nivel-2";
            default          -> "nivel-1";
        };
    }
}
