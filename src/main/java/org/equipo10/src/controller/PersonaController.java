package org.equipo10.src.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/personas")
public class PersonaController {

    @GetMapping
    public String obtenerPersonas() {
        return "Aquí irán las personas desde Firestore";
    }

    @PostMapping
    public String guardarPersona(@RequestBody String nombre) {
        return "Persona recibida: " + nombre;
    }
}