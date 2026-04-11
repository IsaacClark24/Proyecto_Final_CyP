package org.equipo10.src;

import org.equipo10.src.gui.PersonaForm;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.awt.*;

@SpringBootApplication
public class ProyectoFinalApplication {

    public static void main(String[] args) {
        // 1. Usamos SpringApplicationBuilder para desactivar el modo 'headless'
        ConfigurableApplicationContext context = new SpringApplicationBuilder(ProyectoFinalApplication.class)
                .headless(false)
                .run(args);

        // 2. Iniciamos la interfaz gráfica
        EventQueue.invokeLater(() -> {
            PersonaForm form = context.getBean(PersonaForm.class);
            form.setVisible(true);
        });
    }
}