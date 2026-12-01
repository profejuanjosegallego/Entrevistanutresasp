# Pregunta 4. Diseño de endpoints

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad | POST | `/api/novedades` | 201 Created |
| Consultar todas las novedades | GET | `/api/novedades` | 200 OK |
| Consultar una novedad por identificador | GET | `/api/novedades/{id}` | 200 OK |
| Consultar novedades por estado | GET | `/api/novedades?estado=PENDIENTE` | 200 OK |
| Actualizar el estado de una novedad | PATCH | `/api/novedades/{id}/estado` | 200 OK |
| Eliminar una novedad | DELETE | `/api/novedades/{id}` | 204 No Content |

- La ruta usa el sustantivo en plural y el verbo lo da el método HTTP.
- Filtrar por estado se hace con un parámetro (`?estado=`).
- Se usa **PATCH** porque solo cambia un campo, el estado.
- **201** significa "creado" y **204** significa "éxito sin contenido".

## 1. Anotaciones de Spring Boot

| Anotación | Uso |
|---|---|
| `@RestController` | Define el controlador REST |
| `@RequestMapping` | Ruta base |
| `@PostMapping`, `@GetMapping`, `@PatchMapping`, `@DeleteMapping` | Verbo HTTP de cada método |
| `@RequestBody` | Convierte el JSON en objeto Java |
| `@PathVariable` | Toma el `{id}` de la URL |
| `@RequestParam` | Toma el parámetro `?estado=` |
| `@Valid` | Activa las validaciones |
| `ResponseEntity` | Controla el código HTTP |

```java
@RestController
@RequestMapping("/api/novedades")
public class NovedadController {

    private final NovedadService service;

    public NovedadController(NovedadService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Novedad> registrar(@Valid @RequestBody Novedad novedad) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(novedad));
    }

    @GetMapping
    public List<Novedad> listar(@RequestParam(required = false) EstadoNovedad estado) {
        return (estado == null) ? service.listar() : service.listarPorEstado(estado);
    }

    @GetMapping("/{id}")
    public Novedad buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PatchMapping("/{id}/estado")
    public Novedad actualizarEstado(@PathVariable Long id,
                                    @RequestBody Map<String, EstadoNovedad> cuerpo) {
        return service.actualizarEstado(id, cuerpo.get("estado"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
```

## 2. ¿Qué debe enviar el cliente para registrar una novedad?

- Número de guía (obligatorio)
- Nombre del transportador
- Municipio
- Descripción (obligatoria)

No envía `id`, `fechaRegistro` ni `estado`: los genera el sistema.

## 3. Ejemplo de JSON

`POST /api/novedades`

```json
{
  "numeroGuia": "TCC-2026-004581",
  "nombreTransportador": "Carlos Andrés Gómez",
  "municipio": "Envigado",
  "descripcion": "El destinatario estaba ausente en la dirección de entrega."
}
```

Para cambiar el estado, `PATCH /api/novedades/15/estado`:

```json
{ "estado": "EN_REVISION" }
```