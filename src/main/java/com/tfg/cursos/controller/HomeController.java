package com.tfg.cursos.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Tras el login, cada rol va a su propio panel
    @GetMapping("/")
    public String inicio(Authentication autenticacion) {

        if (tieneRol(autenticacion, "ROLE_ADMIN")) {
            return "redirect:/admin";
        }
        if (tieneRol(autenticacion, "ROLE_PROFESOR")) {
            return "redirect:/profesor";
        }
        return "redirect:/alumno";
    }

    private boolean tieneRol(Authentication autenticacion, String rol) {
        return autenticacion.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(rol));
    }
}
