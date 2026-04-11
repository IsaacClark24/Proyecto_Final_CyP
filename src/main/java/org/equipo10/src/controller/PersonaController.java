package org.equipo10.src.controller;

import jakarta.validation.Valid;
import org.equipo10.src.model.Persona;
import org.equipo10.src.service.PersonaService;
import org.equipo10.src.repository.PersonaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/personas")
public class PersonaController {
    private final PersonaService personaService;
    private final PersonaRepository personaRepository;

    public PersonaController(PersonaService personaService, PersonaRepository personaRepository) {
        this.personaService = personaService;
        this.personaRepository = personaRepository;
    }

    @PostMapping
    public String crear(@Valid @RequestBody Persona persona) throws ExecutionException, InterruptedException {
        Persona procesada = personaService.procesarPersona(persona);
        return personaRepository.guardarPersona(procesada);
    }

    // GET: Read
    @GetMapping
    public List<Persona> listar() throws ExecutionException, InterruptedException {
        return personaRepository.obtenerTodas();
    }

    // PUT: Update (Requiere el ID en el cuerpo o URL)
    @PutMapping("/{id}")
    public String actualizar(@PathVariable String id, @Valid @RequestBody Persona persona) throws ExecutionException, InterruptedException {
        persona.setId(id);
        Persona procesada = personaService.procesarPersona(persona);
        personaRepository.actualizarPersona(procesada);
        return "Actualizado con éxito";
    }

    // DELETE: Delete
    @DeleteMapping("/{id}")
    public String eliminar(@PathVariable String id) throws ExecutionException, InterruptedException {
        return personaRepository.eliminarPersona(id);
    }

}