package org.equipo10.src.model;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class Persona {

    private String id;

    @NotBlank(message = "El nombre no puede estar vacío")
    private String nombre;

    @NotBlank(message = "Los apellidos no pueden estar vacíos")
    private String apellidos;

    @Pattern(regexp = "\\d{2}/\\d{2}/\\d{4}", message = "Formato de fecha inválido (dd/mm/yyyy)")
    private String fechaDeNacimiento;

    @Pattern(regexp = "Femenino|Masculino|Binario|No Binario|Sin Definición")
    private String genero;

    @Pattern(regexp = "Mexicano|Ciudadano|Nacionalizado|Residente Temporal|Residente Permanente")
    private String estatusMigratorio;

    @Positive(message = "La estatura debe ser positiva")
    private Double estatura;

    @Positive(message = "El peso debe ser positivo")
    private Double peso;

    @Pattern(regexp = "55\\d{8}", message = "El teléfono debe empezar con 55 y tener 10 dígitos")
    private String telefono;

    @Email(message = "Correo inválido")
    private String email;

    // Campos calculados
    private Double imc;
    private String rfc;
    private String curp;
}