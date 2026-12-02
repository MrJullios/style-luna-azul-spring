package com.stylelunaazul.style_luna_azul_spring.modelo;

import java.math.BigDecimal;

/**
 * Catálogo de servicios que ofrece Style Luna Azul, con su precio base en pesos colombianos.
 * El precio base se sugiere en el formulario, pero se puede ajustar dentro del rango permitido.
 */
public enum ServicioSpa {
    CORTE_CABELLO("Corte de cabello y estilo", 35000),
    TINTURA("Tintura completa", 90000),
    MANICURE("Manicure", 25000),
    PEDICURE("Pedicure", 30000),
    LIMPIEZA_FACIAL("Limpieza facial", 80000),
    MASAJE_RELAJANTE("Masaje relajante", 120000);

    private final String nombre;
    private final BigDecimal precioBase;

    ServicioSpa(String nombre, int precioBase) {
        this.nombre = nombre;
        this.precioBase = BigDecimal.valueOf(precioBase);
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }
}
