package com.stylelunaazul.style_luna_azul_spring.excepcion;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.stylelunaazul.style_luna_azul_spring.dto.RespuestaError;

/**
 * Manejo centralizado de errores de la API.
 * Convierte cada excepción en una respuesta JSON con el código HTTP adecuado
 * y con los mensajes por campo que muestra el formulario.
 */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    /** 400: fallan las anotaciones de validación (@NotBlank, @Pattern, @Size, etc.). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespuestaError> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            // Si un campo tiene varios errores, se conserva el primero.
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(RespuestaError.de("Hay datos no válidos. Revise los campos marcados.", errores));
    }

    /** 400: el JSON no se puede leer (fecha, hora, número o servicio con formato incorrecto). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespuestaError> manejarFormato(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(RespuestaError.de(
                "Formato de datos no válido. Revise fechas (AAAA-MM-DD), horas (HH:MM), números y servicio."));
    }

    /** 400: el id de la URL no es un número, por ejemplo /api/clientes/abc. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RespuestaError> manejarTipo(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().body(RespuestaError.de(
                "El valor '" + ex.getValue() + "' no es válido para el parámetro " + ex.getName() + "."));
    }

    /** 400: regla de negocio incumplida. */
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<RespuestaError> manejarRegla(ReglaNegocioException ex) {
        return ResponseEntity.badRequest().body(RespuestaError.de(ex.getMessage(), Map.of(ex.getCampo(), ex.getMessage())));
    }

    /** 404: el registro no existe. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<RespuestaError> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaError.de(ex.getMessage()));
    }

    /** 409: dato duplicado o registro con dependencias. */
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<RespuestaError> manejarConflicto(ConflictoException ex) {
        Map<String, String> errores = ex.getCampo() == null ? Map.of() : Map.of(ex.getCampo(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(RespuestaError.de(ex.getMessage(), errores));
    }

    /** 409: restricción de la base de datos (respaldo por si falla una validación previa). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<RespuestaError> manejarIntegridad(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(RespuestaError.de(
                "La operación viola una restricción de la base de datos (dato duplicado o relacionado)."));
    }

    /** 500: cualquier error no previsto. Se registra en consola y no se exponen detalles. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespuestaError> manejarGeneral(Exception ex) {
        LOG.error("Error inesperado", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(RespuestaError.de("Error interno del servidor. Intente de nuevo."));
    }
}
