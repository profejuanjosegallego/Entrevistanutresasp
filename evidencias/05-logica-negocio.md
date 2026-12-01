# Pregunta 5. Lógica de negocio y manejo de errores

| Situación | ¿Dónde se valida? | ¿Cómo? | HTTP | Mensaje al cliente |
|---|---|---|---|---|
| **A.** Registrar sin número de guía | Controller | `@Valid` + `@NotBlank` en `numeroGuia` | **400** Bad Request | "El número de guía es obligatorio" |
| **B.** Eliminar una novedad solucionada | Service | Si el estado es `SOLUCIONADA`, lanza una excepción | **409** Conflict | "No se puede eliminar una novedad solucionada" |
| **C.** Actualizar un id que no existe | Service | `findById(id).orElseThrow(...)` | **404** Not Found | "No existe una novedad con el id {id}" |
| **D.** Registrar con estado "Cancelada" | Modelo (enum) + manejador de errores | Java no puede convertir "Cancelada" al enum y se captura el error | **400** Bad Request | "Estado no válido. Permitidos: PENDIENTE, EN_REVISION, SOLUCIONADA" |

## ¿Por qué ahí?

- **A:** Es un dato de entrada incompleto. Se corta en la entrada (Controller) y es un error del cliente, por eso 400.
- **B:** Depende del estado guardado en la BD, y eso solo lo conoce el Service, donde viven las reglas de negocio. La solicitud es válida pero choca con el estado del recurso, por eso 409.
- **C:** El recurso no existe, entonces 404. Se comprueba antes de modificar nada.
- **D:** El `enum` solo acepta tres valores. Además, el Service siempre fuerza `PENDIENTE` al registrar, así el cliente no decide el estado inicial.

## Implementación

**Service**

```java
@Service
public class NovedadService {

    private final NovedadRepository repository;

    public NovedadService(NovedadRepository repository) {
        this.repository = repository;
    }

    public Novedad registrar(Novedad novedad) {
        novedad.setId(null);
        novedad.setEstado(EstadoNovedad.PENDIENTE);   // siempre inicia pendiente
        novedad.setFechaRegistro(LocalDateTime.now());
        return repository.save(novedad);
    }

    public Novedad actualizarEstado(Long id, EstadoNovedad nuevoEstado) {
        Novedad novedad = repository.findById(id)      // Situación C
                .orElseThrow(() -> new NovedadNoEncontradaException(id));
        novedad.setEstado(nuevoEstado);
        return repository.save(novedad);
    }

    public void eliminar(Long id) {
        Novedad novedad = repository.findById(id)
                .orElseThrow(() -> new NovedadNoEncontradaException(id));
        if (novedad.getEstado() == EstadoNovedad.SOLUCIONADA) {   // Situación B
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar una novedad solucionada");
        }
        repository.delete(novedad);
    }
}
```

**Excepciones personalizadas**

```java
public class NovedadNoEncontradaException extends RuntimeException {
    public NovedadNoEncontradaException(Long id) {
        super("No existe una novedad con el id " + id);
    }
}

public class OperacionNoPermitidaException extends RuntimeException {
    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
```

**Manejador global de errores**

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)       // Situación A
    public ResponseEntity<Map<String, String>> validacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(Map.of("mensaje", mensaje));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)       // Situación D
    public ResponseEntity<Map<String, String>> estadoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(Map.of("mensaje",
                "Estado no válido. Permitidos: PENDIENTE, EN_REVISION, SOLUCIONADA"));
    }

    @ExceptionHandler(NovedadNoEncontradaException.class)          // Situación C
    public ResponseEntity<Map<String, String>> noEncontrada(NovedadNoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", ex.getMessage()));
    }

    @ExceptionHandler(OperacionNoPermitidaException.class)         // Situación B
    public ResponseEntity<Map<String, String>> noPermitida(OperacionNoPermitidaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", ex.getMessage()));
    }
}
```

Ejemplo de respuesta (Situación B):

```json
{ "mensaje": "No se puede eliminar una novedad solucionada" }
```