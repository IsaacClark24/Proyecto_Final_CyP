package org.equipo10.src.service;

import org.equipo10.src.model.Persona;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class PersonaService {

    public double calcularIMC(double peso, double estatura) {
        return peso / (estatura * estatura);
    }

    public String generarRFC(Persona persona) {
        // Supersimplificado (luego lo mejoramos si quieres)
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

    public Persona procesarPersona(Persona persona) {

        double imc = calcularIMC(persona.getPeso(), persona.getEstatura());
        persona.setImc(imc);

        String rfc = generarRFC(persona);
        persona.setRfc(rfc);

        String curp = generarCURP(persona);
        persona.setCurp(curp);

        return persona;
    }
}