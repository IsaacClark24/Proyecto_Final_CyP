package org.equipo10.src;

import com.google.cloud.firestore.Firestore;
import org.equipo10.src.model.Persona;
import org.equipo10.src.repository.PersonaRepository;
import org.equipo10.src.service.PersonaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*@Configuration
public class TestFirestore {

    @Bean
    CommandLineRunner test(Firestore firestore, PersonaRepository repo, PersonaService service) {
        return args -> {

            Persona p = new Persona();
            p.setNombre("Isaac");
            p.setApellidos("Muciño");
            p.setFechaDeNacimiento("01/01/2000");
            p.setGenero("Masculino");
            p.setEstatusMigratorio("Mexicano");
            p.setEstatura(1.75);
            p.setPeso(70.0);
            p.setTelefono("5512345678");
            p.setEmail("isaac@test.com");

            // Procesar datos
            p = service.procesarPersona(p);

            // Guardar en Firestore
            repo.guardarPersona(p);

            System.out.println("🔥 Persona guardada en Firestore");
        };
    }
}*/