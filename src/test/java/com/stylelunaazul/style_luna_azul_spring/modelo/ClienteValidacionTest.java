package com.stylelunaazul.style_luna_azul_spring.modelo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * Pruebas de las validaciones de la entidad Cliente:
 * textos, números, caracteres especiales, longitudes y fechas.
 */
@DisplayName("Validaciones de la entidad Cliente")
class ClienteValidacionTest {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void iniciar() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void cerrar() {
        fabrica.close();
    }

    /** Cliente con todos los datos correctos; cada prueba cambia un solo campo. */
    private Cliente clienteValido() {
        return new Cliente("1098765432", "Laura Gómez Pérez", "laura.gomez@correo.com", "3104567890", LocalDate.of(1995, 4, 12));
    }

    /** Devuelve los nombres de los campos que tienen errores. */
    private Set<String> camposConError(Cliente cliente) {
        Set<ConstraintViolation<Cliente>> errores = validador.validate(cliente);
        return errores.stream().map(e -> e.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    @Test
    @DisplayName("PV-01 Cliente con datos correctos no tiene errores")
    void clienteValidoNoTieneErrores() {
        assertThat(camposConError(clienteValido())).isEmpty();
    }

    @Test
    @DisplayName("PV-02 Campos vacíos son obligatorios")
    void camposVaciosSonObligatorios() {
        Cliente cliente = new Cliente("", "", "", "", null);
        assertThat(camposConError(cliente))
                .contains("documento", "nombre", "correo", "telefono", "fechaNacimiento");
    }

    @ParameterizedTest(name = "Nombre no válido: \"{0}\"")
    @ValueSource(strings = {"Laura123", "Laura@Gómez", "<script>", "Ana_María", "Lu"})
    @DisplayName("PV-03 El nombre rechaza números, caracteres especiales y textos cortos")
    void nombreNoValido(String nombre) {
        Cliente cliente = clienteValido();
        cliente.setNombre(nombre);
        assertThat(camposConError(cliente)).containsExactly("nombre");
    }

    @Test
    @DisplayName("PV-04 El nombre acepta tildes y ñ")
    void nombreConTildes() {
        Cliente cliente = clienteValido();
        cliente.setNombre("María José Núñez Ávila");
        assertThat(camposConError(cliente)).isEmpty();
    }

    @Test
    @DisplayName("PV-05 El nombre no puede superar 100 caracteres")
    void nombreMuyLargo() {
        Cliente cliente = clienteValido();
        cliente.setNombre("A".repeat(101));
        assertThat(camposConError(cliente)).containsExactly("nombre");
    }

    @ParameterizedTest(name = "Documento no válido: \"{0}\"")
    @ValueSource(strings = {"12345", "1234567890123", "10987AB432", "1.098.765"})
    @DisplayName("PV-06 El documento solo admite de 6 a 12 dígitos")
    void documentoNoValido(String documento) {
        Cliente cliente = clienteValido();
        cliente.setDocumento(documento);
        assertThat(camposConError(cliente)).containsExactly("documento");
    }

    @ParameterizedTest(name = "Correo no válido: \"{0}\"")
    @ValueSource(strings = {"laura.correo.com", "laura@", "laura@correo", "laura gomez@correo.com"})
    @DisplayName("PV-07 El correo debe tener un formato válido")
    void correoNoValido(String correo) {
        Cliente cliente = clienteValido();
        cliente.setCorreo(correo);
        assertThat(camposConError(cliente)).containsExactly("correo");
    }

    @ParameterizedTest(name = "Teléfono no válido: \"{0}\"")
    @ValueSource(strings = {"310456789", "31045678901", "2104567890", "310-456-789"})
    @DisplayName("PV-08 El teléfono debe ser un celular de 10 dígitos que empiece por 3")
    void telefonoNoValido(String telefono) {
        Cliente cliente = clienteValido();
        cliente.setTelefono(telefono);
        assertThat(camposConError(cliente)).containsExactly("telefono");
    }

    @Test
    @DisplayName("PV-09 La fecha de nacimiento no puede ser futura")
    void fechaNacimientoFutura() {
        Cliente cliente = clienteValido();
        cliente.setFechaNacimiento(LocalDate.now().plusDays(1));
        assertThat(camposConError(cliente)).containsExactly("fechaNacimiento");
    }
}
