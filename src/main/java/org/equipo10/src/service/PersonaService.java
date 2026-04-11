package org.equipo10.src.service;

import org.equipo10.src.model.Persona;
import org.equipo10.src.repository.PersonaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutionException;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

@Service
public class PersonaService {

    // 1. Declarar el repositorio
    private final PersonaRepository personaRepository;

    // 2. Inyectar el repositorio mediante el constructor
    public PersonaService(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    public double calcularIMC(double peso, double estatura) {
        return peso / (estatura * estatura);
    }

    public String generarRFC(Persona persona) {
        String nombre = persona.getNombre().substring(0, 2).toUpperCase();
        String apellido = persona.getApellidos().substring(0, 2).toUpperCase();
        String fecha = persona.getFechaDeNacimiento().replace("/", "");

        return apellido + nombre + fecha;
    }

    public String generarCURP(Persona persona) {
        String base = generarRFC(persona);
        Random random = new Random();

        int extra1 = random.nextInt(10);
        int extra2 = random.nextInt(10);

        return base + extra1 + extra2;
    }

    public List<Persona> listarPersonas() {
        return personaRepository.obtenerTodas();
    }

    public String borrarPersona(String id) throws ExecutionException, InterruptedException {
        return personaRepository.eliminarPersona(id);
    }

    public void validarMayoriaDeEdad(String fechaNacimiento) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fechaNac = LocalDate.parse(fechaNacimiento, formatter);
        LocalDate ahora = LocalDate.now();

        int edad = Period.between(fechaNac, ahora).getYears();

        if (edad < 18) {
            throw new RuntimeException("La persona debe ser mayor de 18 años (Edad actual: " + edad + ")");
        }
    }

    public Persona procesarPersona(Persona persona) {
        validarMayoriaDeEdad(persona.getFechaDeNacimiento());

        double imc = calcularIMC(persona.getPeso(), persona.getEstatura());
        persona.setImc(imc);

        String rfc = generarRFC(persona);
        persona.setRfc(rfc);

        String curp = generarCURP(persona);
        persona.setCurp(curp);

        return persona;
    }
}