package com.stylelunaazul.style_luna_azul_spring;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Clase principal del módulo web de Style Luna Azul (salón y spa).
 * Arranca el servidor embebido de Spring Boot en http://localhost:8080.
 *
 * Evidencia GA7-220501096-AA3-EV02 - Programa ADSO, SENA.
 */
@SpringBootApplication
public class StyleLunaAzulSpringApplication {

    /** Zona horaria del negocio, usada para validar fechas y horas de las citas. */
    public static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");

    public static void main(String[] args) {
        SpringApplication.run(StyleLunaAzulSpringApplication.class, args);
    }

    /**
     * Reloj de la aplicación. Se inyecta en los servicios para que
     * las pruebas unitarias puedan fijar una fecha conocida.
     */
    @Bean
    public Clock reloj() {
        return Clock.system(ZONA_HORARIA);
    }
}
