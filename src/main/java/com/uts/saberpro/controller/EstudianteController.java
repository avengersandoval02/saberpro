package com.uts.saberpro.controller;

import com.uts.saberpro.model.*;
import com.uts.saberpro.repository.ResultadoSaberProRepository;
import com.uts.saberpro.repository.EstudianteRepository;
import com.uts.saberpro.service.EstudianteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/estudiante")
@RequiredArgsConstructor
public class EstudianteController {

    private final EstudianteService estudianteService;
    private final EstudianteRepository estudianteRepository;
    private final ResultadoSaberProRepository resultadoRepository;

    private Estudiante getEstudianteActual(UserDetails ud) {
        return estudianteRepository.findByCorreo(ud.getUsername())
                .orElseThrow(() -> new IllegalStateException("Estudiante no encontrado"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails ud, Model model) {
        Estudiante est = getEstudianteActual(ud);
        Optional<ResultadoSaberPro> ultimo =
                resultadoRepository.findFirstByEstudianteOrderByFechaExamenDesc(est);
        model.addAttribute("estudiante", est);
        model.addAttribute("ultimoResultado", ultimo.orElse(null));
        return "estudiante/dashboard";
    }

    @GetMapping("/datos")
    public String datosPerfil(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("estudiante", getEstudianteActual(ud));
        return "estudiante/datos";
    }

    @GetMapping("/resultado/ultimo")
    public String ultimoResultado(@AuthenticationPrincipal UserDetails ud, Model model) {
        Estudiante est = getEstudianteActual(ud);
        Optional<ResultadoSaberPro> ultimo =
                resultadoRepository.findFirstByEstudianteOrderByFechaExamenDesc(est);
        model.addAttribute("estudiante", est);
        model.addAttribute("resultado", ultimo.orElse(null));
        return "estudiante/ultimo-resultado";
    }

    @GetMapping("/resultado/todos")
    public String todosResultados(@AuthenticationPrincipal UserDetails ud, Model model) {
        Estudiante est = getEstudianteActual(ud);
        List<ResultadoSaberPro> todos =
                resultadoRepository.findByEstudianteOrderByFechaExamenDesc(est);
        model.addAttribute("estudiante", est);
        model.addAttribute("resultados", todos);
        return "estudiante/todos-resultados";
    }

    @GetMapping("/beneficios")
    public String beneficios(@AuthenticationPrincipal UserDetails ud, Model model) {
        Estudiante est = getEstudianteActual(ud);
        Optional<ResultadoSaberPro> ultimo =
                resultadoRepository.findFirstByEstudianteOrderByFechaExamenDesc(est);
        model.addAttribute("estudiante", est);
        model.addAttribute("resultado", ultimo.orElse(null));
        return "estudiante/beneficios";
    }
}
