package com.stylelunaazul.style_luna_azul_spring.modelo;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Entidad Cliente del salón y spa Style Luna Azul.
 * Se mapea a la tabla "clientes", la misma usada en la evidencia AA3-EV01.
 * Las anotaciones de validación se revisan en cada petición de registro o actualización.
 */
@Entity
@Table(name = "clientes")
public class Cliente {

    /** Identificador autoincremental generado por MySQL. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Número de documento de identidad: solo dígitos, entre 6 y 12. */
    @NotBlank(message = "El documento es obligatorio.")
    @Pattern(regexp = "^\\d{6,12}$", message = "El documento debe tener solo números, entre 6 y 12 dígitos.")
    @Column(unique = true, length = 12)
    private String documento;

    /** Nombre completo: solo letras (con tildes y ñ) y espacios. */
    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]+$", message = "El nombre solo admite letras y espacios, sin números ni caracteres especiales.")
    @Column(nullable = false, length = 100)
    private String nombre;

    /** Correo electrónico de contacto, único por cliente. */
    @NotBlank(message = "El correo es obligatorio.")
    @Email(regexp = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$", message = "El correo no tiene un formato válido (ejemplo: nombre@dominio.com).")
    @Size(max = 120, message = "El correo no puede superar 120 caracteres.")
    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    /** Teléfono celular colombiano: 10 dígitos que empiezan por 3. */
    @NotBlank(message = "El teléfono es obligatorio.")
    @Pattern(regexp = "^3\\d{9}$", message = "El teléfono debe ser un celular de 10 dígitos que empiece por 3.")
    @Column(length = 20)
    private String telefono;

    /** Fecha de nacimiento: debe ser anterior a hoy. La edad mínima se valida en el servicio. */
    @NotNull(message = "La fecha de nacimiento es obligatoria.")
    @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual.")
    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    /** Indica si el cliente está activo. Se guarda en la columna "estado" de la EV01. */
    @Column(name = "estado")
    private Boolean activo = Boolean.TRUE;

    /** Constructor vacío requerido por JPA. */
    public Cliente() {
    }

    /** Constructor de conveniencia usado en las pruebas. */
    public Cliente(String documento, String nombre, String correo, String telefono, LocalDate fechaNacimiento) {
        this.documento = documento;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.fechaNacimiento = fechaNacimiento;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
