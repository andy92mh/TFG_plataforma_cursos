package com.tfg.cursos.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Añade a todas las páginas los datos de la sesión que necesita
 * la cabecera: quién ha entrado y con qué rol.
 */
@ControllerAdvice
public class PlantillaAdvice {

    @ModelAttribute
    public void datosDeSesion(Authentication autenticacion, Model model) {

        if (autenticacion == null
                || autenticacion instanceof AnonymousAuthenticationToken
                || !autenticacion.isAuthenticated()) {
            return;
        }

        String rol = autenticacion.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .findFirst()
                .orElse("");

        model.addAttribute("correoActual", autenticacion.getName());
        model.addAttribute("rolActual", rol);
    }
}
