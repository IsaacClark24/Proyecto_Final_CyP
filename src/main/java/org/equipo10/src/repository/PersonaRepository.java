package org.equipo10.src.repository;

import com.google.cloud.firestore.Firestore;
import org.equipo10.src.model.Persona;
import org.springframework.stereotype.Repository;

import java.util.concurrent.ExecutionException;

@Repository
public class PersonaRepository {

    private final Firestore firestore;

    public PersonaRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public void guardarPersona(Persona persona) throws ExecutionException, InterruptedException {
        firestore.collection("personas")
                .document()
                .set(persona)
                .get();
    }
}