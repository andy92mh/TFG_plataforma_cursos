package com.tfg.cursos.controller;

import com.tfg.cursos.service.DuracionAnalisisService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/cursos")
public class DuracionAnalisisController {

    private final DuracionAnalisisService duracionAnalisisService;

    public DuracionAnalisisController(
            DuracionAnalisisService duracionAnalisisService) {
        this.duracionAnalisisService = duracionAnalisisService;
    }

    @GetMapping("/analisis-duraciones")
    public Map<String, Long> analizarDuraciones() {
        return duracionAnalisisService.analizarDuraciones();
    }
}