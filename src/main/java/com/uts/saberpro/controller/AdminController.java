package com.uts.saberpro.controller;

import com.uts.saberpro.model.Coordinador;
import com.uts.saberpro.service.CoordinadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CoordinadorService coordinadorService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("coordinadores", coordinadorService.listarTodos());
        model.addAttribute("nuevoCoordinador", new Coordinador());
        return "admin/dashboard";
    }

    @PostMapping("/coordinador/crear")
    public String crearCoordinador(@ModelAttribute Coordinador coordinador,
                                   RedirectAttributes ra) {
        try {
            coordinadorService.crear(coordinador);
            ra.addFlashAttribute("success", "Coordinador creado correctamente.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/coordinador/desactivar/{id}")
    public String desactivar(@PathVariable Long id, RedirectAttributes ra) {
        coordinadorService.desactivar(id);
        ra.addFlashAttribute("success", "Coordinador desactivado.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/coordinador/activar/{id}")
    public String activar(@PathVariable Long id, RedirectAttributes ra) {
        coordinadorService.activar(id);
        ra.addFlashAttribute("success", "Coordinador activado.");
        return "redirect:/admin/dashboard";
    }
}
