package com.uts.saberpro.controller;

import com.uts.saberpro.model.*;
import com.uts.saberpro.repository.ResultadoSaberProRepository;
import com.uts.saberpro.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/coordinador")
@RequiredArgsConstructor
public class CoordinadorController {

    private final CoordinadorService coordinadorService;
    private final EstudianteService estudianteService;
    private final ResultadoSaberProRepository resultadoRepository;

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Coordinador getCoordinadorActual(UserDetails ud) {
        return coordinadorService.buscarPorCorreo(ud.getUsername())
                .orElseThrow(() -> new IllegalStateException("Coordinador no encontrado"));
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails ud, Model model) {
        Coordinador coord = getCoordinadorActual(ud);
        model.addAttribute("coordinador", coord);
        model.addAttribute("totalEstudiantes", estudianteService.contarActivos(coord));
        model.addAttribute("conResultados", estudianteService.contarConResultados(coord));
        long total = estudianteService.contarActivos(coord);
        long conRes = estudianteService.contarConResultados(coord);
        model.addAttribute("sinResultados", total - conRes);
        return "coordinador/dashboard";
    }

    // ── Gestión Alumnos ───────────────────────────────────────────────────────

    @GetMapping("/alumnos")
    public String gestionAlumnos(@AuthenticationPrincipal UserDetails ud, Model model) {
        Coordinador coord = getCoordinadorActual(ud);
        model.addAttribute("coordinador", coord);
        model.addAttribute("estudiantes", estudianteService.listarPorCoordinador(coord));
        model.addAttribute("nuevoEstudiante", new Estudiante());
        return "coordinador/alumnos";
    }

    @PostMapping("/alumnos/crear")
    public String crearAlumno(@AuthenticationPrincipal UserDetails ud,
                              @ModelAttribute Estudiante estudiante,
                              RedirectAttributes ra) {
        try {
            Coordinador coord = getCoordinadorActual(ud);
            estudianteService.crear(estudiante, coord);
            ra.addFlashAttribute("success", "Estudiante creado correctamente.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/coordinador/alumnos";
    }

    @GetMapping("/alumnos/editar/{id}")
    public String editarForm(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud, Model model) {
        Coordinador coord = getCoordinadorActual(ud);
        Estudiante est = estudianteService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado"));
        model.addAttribute("coordinador", coord);
        model.addAttribute("estudiante", est);
        return "coordinador/editar-alumno";
    }

    @PostMapping("/alumnos/editar/{id}")
    public String editarGuardar(@PathVariable Long id,
                                @ModelAttribute Estudiante datosNuevos,
                                RedirectAttributes ra) {
        estudianteService.buscarPorId(id).ifPresent(est -> {
            est.setPrimerNombre(datosNuevos.getPrimerNombre());
            est.setSegundoNombre(datosNuevos.getSegundoNombre());
            est.setPrimerApellido(datosNuevos.getPrimerApellido());
            est.setSegundoApellido(datosNuevos.getSegundoApellido());
            est.setCorreo(datosNuevos.getCorreo());
            est.setTelefono(datosNuevos.getTelefono());
            est.setNumeroRegistro(datosNuevos.getNumeroRegistro());
            est.setSemestre(datosNuevos.getSemestre());
            est.setPrograma(datosNuevos.getPrograma());
            est.setTipoPrograma(datosNuevos.getTipoPrograma());
            estudianteService.actualizar(est);
        });
        ra.addFlashAttribute("success", "Estudiante actualizado.");
        return "redirect:/coordinador/alumnos";
    }

    @PostMapping("/alumnos/desactivar/{id}")
    public String desactivar(@PathVariable Long id, RedirectAttributes ra) {
        estudianteService.desactivar(id);
        ra.addFlashAttribute("success", "Estudiante desactivado.");
        return "redirect:/coordinador/alumnos";
    }

    @PostMapping("/alumnos/activar/{id}")
    public String activar(@PathVariable Long id, RedirectAttributes ra) {
        estudianteService.activar(id);
        ra.addFlashAttribute("success", "Estudiante activado.");
        return "redirect:/coordinador/alumnos";
    }

    // ── Calificar ─────────────────────────────────────────────────────────────

    @GetMapping("/alumnos/calificar/{id}")
    public String calificarForm(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud, Model model) {
        Coordinador coord = getCoordinadorActual(ud);
        Estudiante est = estudianteService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado"));
        model.addAttribute("coordinador", coord);
        model.addAttribute("estudiante", est);
        model.addAttribute("resultado", new ResultadoSaberPro());
        return "coordinador/calificar";
    }

    @PostMapping("/alumnos/calificar/{id}")
    public String calificarGuardar(@PathVariable Long id,
                                   @ModelAttribute ResultadoSaberPro resultado,
                                   RedirectAttributes ra) {
        try {
            estudianteService.calificar(id, resultado);
            ra.addFlashAttribute("success", "Resultado registrado y beneficios calculados.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/coordinador/alumnos";
    }

    // ── Importar Excel ────────────────────────────────────────────────────────

    @PostMapping("/alumnos/importar")
    public String importarExcel(@AuthenticationPrincipal UserDetails ud,
                                @RequestParam("archivo") MultipartFile archivo,
                                @RequestParam String programa,
                                @RequestParam String tipoPrograma,
                                @RequestParam Integer semestre,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaExamen,
                                RedirectAttributes ra) {
        try {
            Coordinador coord = getCoordinadorActual(ud);
            List<String> errores = estudianteService.importarDesdeExcel(
                    archivo, coord, programa, tipoPrograma, semestre, fechaExamen);
            if (errores.isEmpty()) {
                ra.addFlashAttribute("success", "Importación completada sin errores.");
            } else {
                ra.addFlashAttribute("success", "Importación completada con " + errores.size() + " avisos.");
                ra.addFlashAttribute("avisos", errores);
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al importar: " + e.getMessage());
        }
        return "redirect:/coordinador/alumnos";
    }

    // ── Informes ──────────────────────────────────────────────────────────────

    @GetMapping("/informe/general")
    public String informeGeneral(@AuthenticationPrincipal UserDetails ud, Model model) {
        Coordinador coord = getCoordinadorActual(ud);
        model.addAttribute("coordinador", coord);
        model.addAttribute("estudiantes", estudianteService.listarPorCoordinador(coord));
        model.addAttribute("fechaHoy", LocalDate.now());
        return "coordinador/informe-general";
    }

    @GetMapping("/informe/detallado")
    public String informeDetallado(@AuthenticationPrincipal UserDetails ud,
                                   @RequestParam(required = false) String programa,
                                   Model model) {
        Coordinador coord = getCoordinadorActual(ud);
        List<ResultadoSaberPro> resultados;
        if (programa != null && !programa.isBlank()) {
            resultados = resultadoRepository.findByCoordinadorIdAndPrograma(coord.getId(), programa);
        } else {
            resultados = resultadoRepository.findByCoordinadorId(coord.getId());
        }
        model.addAttribute("coordinador", coord);
        model.addAttribute("resultados", resultados);
        model.addAttribute("programaFiltro", programa);
        model.addAttribute("fechaHoy", LocalDate.now());
        return "coordinador/informe-detallado";
    }

    @GetMapping("/informe/beneficios")
    public String informeBeneficios(@AuthenticationPrincipal UserDetails ud, Model model) {
        Coordinador coord = getCoordinadorActual(ud);
        List<ResultadoSaberPro> beneficiados = resultadoRepository.findBeneficiadosByCoordinador(coord.getId());
        model.addAttribute("coordinador", coord);
        model.addAttribute("beneficiados", beneficiados);
        model.addAttribute("fechaHoy", LocalDate.now());
        return "coordinador/informe-beneficios";
    }
}
