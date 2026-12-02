package com.tcc.novedades.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

/**
 * Convierte las excepciones en respuestas HTTP con un mensaje claro para el cliente.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String MENSAJE_ESTADO =
            "Estado no permitido. Valores válidos: PENDIENTE, EN_REVISION, SOLUCIONADA";

    // 404 - novedad inexistente
    @ExceptionHandler(NovedadNoEncontradaException.class)
    public ResponseEntity<Map<String, String>> noEncontrada(NovedadNoEncontradaException e) {
        return respuesta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 409 - conflicto con una regla de negocio (ej. eliminar una novedad solucionada)
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> reglaNegocio(ReglaNegocioException e) {
        return respuesta(HttpStatus.CONFLICT, e.getMessage());
    }

    // 400 - falla una validación del DTO (@NotBlank, @NotNull)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(MethodArgumentNotValidException e) {
        String mensaje = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return respuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    // 400 - el JSON no se puede convertir (ej. estado "Cancelada" que no existe en el enum)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonInvalido(HttpMessageNotReadableException e) {
        return respuesta(HttpStatus.BAD_REQUEST, MENSAJE_ESTADO);
    }

    // 400 - estado inválido en el parámetro ?estado=...
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return respuesta(HttpStatus.BAD_REQUEST, MENSAJE_ESTADO);
    }

    private ResponseEntity<Map<String, String>> respuesta(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(Map.of("mensaje", mensaje));
    }
}
