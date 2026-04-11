package org.equipo10.src.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.equipo10.src.model.Persona;
import org.equipo10.src.service.PersonaService;
import org.equipo10.src.repository.PersonaRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PersonaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PersonaService personaService;

    @MockBean
    private PersonaRepository personaRepository;

    @Autowired
    private PersonaController personaController;

    private Persona personaValida;

    @BeforeEach
    void setUp() {
        personaValida = new Persona();
        personaValida.setNombre("Isaac");
        personaValida.setApellidos("Mucino");
        personaValida.setFechaDeNacimiento("01/01/1990");
        personaValida.setGenero("Masculino");
        personaValida.setEstatusMigratorio("Mexicano");
        personaValida.setPeso(70.0);
        personaValida.setEstatura(1.70);
        personaValida.setTelefono("5512345678");
        personaValida.setEmail("test@correo.com");
    }

    // 1. @Test: Prueba unitaria básica (Crear Persona)
    @Test
    @DisplayName("Guardar una persona exitosamente")
    void guardarPersonaTest() throws ExecutionException, InterruptedException {
        when(personaService.procesarPersona(any(Persona.class))).thenReturn(personaValida);
        when(personaRepository.guardarPersona(any(Persona.class))).thenReturn("ID123");

        String respuesta = personaController.crear(personaValida);

        assertEquals("ID123", respuesta);
        verify(personaService, times(1)).procesarPersona(any());
    }

    // PRUEBA DE INTEGRACIÓN: Validación de Bean Validation
    @Test
    @DisplayName("El teléfono no empieza con 55")
    void testValidacionTelefonoInvalido() throws Exception {
        personaValida.setTelefono("3312345678"); // Inválido según @Pattern

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(personaValida)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("E-mail no tiene formato válido")
    void testValidacionEmailInvalido() throws Exception {
        personaValida.setEmail("correo-sin-arroba.com");

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(personaValida)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("La estatura no puede ser cero o negativa")
    void testValidacionEstaturaNegativa() throws Exception {
        personaValida.setEstatura(-1.70);

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(personaValida)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Debería rechazar el registro si la CURP ya existe")
    void testCurpDuplicada() throws ExecutionException, InterruptedException {
        Persona p = new Persona();
        p.setCurp("PEJU900101HDFRRS01");

        // Simulamos que el repo detecta la CURP repetida
        when(personaRepository.guardarPersona(any()))
                .thenThrow(new RuntimeException("La CURP ya existe"));

        Exception exception = assertThrows(RuntimeException.class, () -> {
            personaController.crear(p);
        });

        assertEquals("La CURP ya existe", exception.getMessage());
    }

    @Test
    @DisplayName("Debería fallar si el nombre completo ya existe")
    void testNombreDuplicado() throws ExecutionException, InterruptedException {
        Persona p = new Persona();
        p.setNombre("Isaac");
        p.setApellidos("Mucino");

        // Simulamos que el repositorio detecta el duplicado
        when(personaRepository.guardarPersona(any())).thenThrow(new RuntimeException("Nombre duplicado"));

        assertThrows(RuntimeException.class, () -> {
            personaController.crear(p);
        });
    }

    @Test
    @DisplayName("Rechazar a una persona menor de 18 años")
    void testValidarMenorDeEdad() throws Exception {
        String personaJson = """
            {
              "nombre": "Juanito",
              "apellidos": "Perez",
              "fechaDeNacimiento": "10/10/2015",
              "genero": "Masculino",
              "estatusMigratorio": "Mexicano",
              "peso": 50.0,
              "estatura": 1.50,
              "telefono": "5512345678",
              "email": "juanito@test.com"
            }
            """;

        when(personaService.procesarPersona(any(Persona.class)))
                .thenThrow(new RuntimeException("La persona debe ser mayor de 18 años"));

        assertThrows(Exception.class, () -> {
            mockMvc.perform(post("/personas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(personaJson));
        });
    }

    // 2. @RepeatedTest: Estabilidad
    @RepeatedTest(3)
    @DisplayName("Repetir prueba de eliminación")
    void eliminarPersonaRepetidoTest() throws ExecutionException, InterruptedException {
        String idFicticio = "test-id";
        when(personaRepository.eliminarPersona(idFicticio)).thenReturn("Eliminado");

        String resultado = personaController.eliminar(idFicticio);

        assertEquals("Eliminado", resultado);
    }

    // 3. @ParameterizedTest: Múltiples nombres
    @ParameterizedTest
    @ValueSource(strings = {"Juan", "Maria", "Pedro"})
    @DisplayName("Probar creación con múltiples nombres")
    void crearMultiplesNombresTest(String nombre) throws ExecutionException, InterruptedException {
        personaValida.setNombre(nombre);

        when(personaService.procesarPersona(any())).thenReturn(personaValida);
        when(personaRepository.guardarPersona(any())).thenReturn("ID_" + nombre);

        String resultado = personaController.crear(personaValida);

        assertEquals("ID_" + nombre, resultado);
    }


    // GET: LISTAR PERSONAS
    @Test
    @DisplayName("Listar personas correctamente")
    void listarPersonasTest() throws Exception {
        when(personaRepository.obtenerTodas()).thenReturn(List.of(personaValida));

        mockMvc.perform(get("/personas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Isaac"));

        verify(personaRepository, times(1)).obtenerTodas();
    }

    // PUT: ACTUALIZAR PERSONA
    @Test
    @DisplayName("Actualizar persona correctamente")
    void actualizarPersonaTest() throws Exception {
        when(personaService.procesarPersona(any())).thenReturn(personaValida);

        mockMvc.perform(put("/personas/123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(personaValida)))
                .andExpect(status().isOk());

        verify(personaService, times(1)).procesarPersona(any());
    }


    //DELETE: ELIMINAR PERSONA (HTTP)
    @Test
    @DisplayName("Eliminar persona correctamente (HTTP)")
    void eliminarPersonaHttpTest() throws Exception {
        when(personaRepository.eliminarPersona("123")).thenReturn("Eliminado");

        mockMvc.perform(delete("/personas/123"))
                .andExpect(status().isOk());

        verify(personaRepository, times(1)).eliminarPersona("123");
    }

    // DELETE: ERROR
    @Test
    @DisplayName("Eliminar persona falla")
    void eliminarPersonaErrorTest() throws ExecutionException, InterruptedException {
        when(personaRepository.eliminarPersona("123"))
                .thenThrow(new RuntimeException("Error"));

        assertThrows(RuntimeException.class, () -> {
            personaController.eliminar("123");
        });
    }

    //json inválido
    @Test
    @DisplayName("JSON mal formado debe fallar")
    void testJsonInvalido() throws Exception {
        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ json mal formado }"))
                .andExpect(status().isBadRequest());
    }

    //validaciones extra
    @Test
    @DisplayName("Nombre vacío debe fallar")
    void testNombreVacio() throws Exception {
        personaValida.setNombre("");

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(personaValida)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Genero inválido")
    void testGeneroInvalido() throws Exception {
        personaValida.setGenero("Alien");

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(personaValida)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Estatus migratorio inválido")
    void testEstatusInvalido() throws Exception {
        personaValida.setEstatusMigratorio("Extraterrestre");

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(personaValida)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Fecha con formato inválido")
    void testFechaInvalida() throws Exception {
        personaValida.setFechaDeNacimiento("1990-01-01");

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(personaValida)))
                .andExpect(status().isBadRequest());
    }
}
