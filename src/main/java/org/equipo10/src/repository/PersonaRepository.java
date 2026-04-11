package org.equipo10.src.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.equipo10.src.model.Persona;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Repository
public class PersonaRepository {

    private final Firestore firestore;
    private final String COLLECTION_NAME = "personas";

    public PersonaRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    // CREATE
    public String guardarPersona(Persona persona) throws ExecutionException, InterruptedException {
        if (existeNombreCompleto(persona.getNombre(), persona.getApellidos())) {
            throw new RuntimeException("El nombre ya existe.");
        }
        if (existeCurp(persona.getCurp())) {
            throw new RuntimeException("La CURP ya existe.");
        }
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document();
        persona.setId(docRef.getId());
        docRef.set(persona).get();
        return persona.getId();
    }

    // UPDATE: Solo para personas que ya tienen ID
    public void actualizarPersona(Persona persona) throws ExecutionException, InterruptedException {
        if (persona.getId() == null || persona.getId().isEmpty()) {
            throw new RuntimeException("No se puede actualizar sin un ID válido.");
        }
        firestore.collection(COLLECTION_NAME).document(persona.getId()).set(persona).get();
    }

    public boolean existeNombreCompleto(String nombre, String apellidos) throws ExecutionException, InterruptedException {
        Query query = firestore.collection(COLLECTION_NAME)
                .whereEqualTo("nombre", nombre)
                .whereEqualTo("apellidos", apellidos);

        ApiFuture<QuerySnapshot> querySnapshot = query.get();
        return !querySnapshot.get().isEmpty();
    }

    public boolean existeCurp(String curp) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> query = firestore.collection(COLLECTION_NAME)
                .whereEqualTo("curp", curp)
                .get();
        return !query.get().isEmpty();
    }

    // READ ALL (Obtener todos)
    public List<Persona> obtenerTodas() {
        try {
            ApiFuture<QuerySnapshot> query = firestore.collection(COLLECTION_NAME).get();
            QuerySnapshot querySnapshot = query.get();

            return querySnapshot.getDocuments().stream()
                    .map(doc -> {
                        Persona p = doc.toObject(Persona.class);
                        p.setId(doc.getId()); // Aseguramos que el ID del documento se asigne al objeto
                        return p;
                    })
                    .collect(Collectors.toList());
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error al obtener personas de Firestore: " + e.getMessage());
            return List.of(); // Devuelve una lista vacía para evitar NullPointerException en la GUI
        }
    }

    // DELETE (Eliminar por ID)
    public String eliminarPersona(String id) throws ExecutionException, InterruptedException {
        firestore.collection(COLLECTION_NAME).document(id).delete().get();
        return "ID " + id + " eliminado correctamente";
    }
}