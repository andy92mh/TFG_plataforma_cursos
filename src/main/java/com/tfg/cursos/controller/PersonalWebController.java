package com.tfg.cursos.controller;

import com.tfg.cursos.service.EstadisticasService;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import org.springframework.web.util.UriComponentsBuilder;

import java.util.LinkedHashMap;
import java.util.Map;

/** Paneles de administrador y profesor, con sus dashboards. */
@Controller
public class PersonalWebController {

    private final UsuarioRepository usuarioRepository;
    private final EstadisticasService estadisticas;

    public PersonalWebController(UsuarioRepository usuarioRepository,
                                 EstadisticasService estadisticas) {
        this.usuarioRepository = usuarioRepository;
        this.estadisticas = estadisticas;
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        model.addAllAttributes(estadisticas.admin());
        return "admin/inicio";
    }

    @GetMapping("/admin/estadisticas.json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> adminJson() {
        return ResponseEntity.ok(estadisticas.admin());
    }

    @GetMapping("/profesor")
    public String profesor(@RequestParam(required = false) String buscar,
                           @RequestParam(defaultValue = "0") int pagina,
                           Authentication autenticacion, Model model) {
        Usuario profesor = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();
        model.addAllAttributes(estadisticas.profesor(profesor.getId(), buscar, pagina));

        // Prefijo de los enlaces de paginacion, conservando la busqueda.
        UriComponentsBuilder b = UriComponentsBuilder.fromPath("/profesor");
        Map<String, Object> valores = new LinkedHashMap<>();
        if (buscar != null && !buscar.isBlank()) {
            b.queryParam("buscar", "{buscar}");
            valores.put("buscar", buscar);
        }
        String url = b.encode().buildAndExpand(valores).toUriString();
        model.addAttribute("base", url + (url.contains("?") ? "&" : "?"));
        return "profesor/inicio";
    }

    @GetMapping("/profesor/estadisticas.json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> profesorJson(Authentication autenticacion) {
        Usuario profesor = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();
        return ResponseEntity.ok(estadisticas.profesor(profesor.getId(), null));
    }
}
