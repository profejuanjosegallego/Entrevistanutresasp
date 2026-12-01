# Respuestas – Evaluación de Backend: API REST con Spring Boot

## Integrantes
- Luis Fernando Loaiza García
- María Paz Urrego Escobar
- Catalina Lombana Osorio

---

## 1. [Comprensión del problema]

1. ¿Qué problema busca solucionar la empresa?
TCC busca eliminar la dispersión, informabilidad y pérdida de trazabilidad de la información generada durante las entregas en el Valle de Aburrá. Al depender de llamadas telefónicas y mensajes de WhatsApp, los datos quedan fragmentados, no existe un historial centralizado por envío, se dificulta medir indicadores operativos (como motivos recurrentes de falla o municipios críticos) y el equipo de operaciones no puede dar respuesta ágil ni hacer seguimiento efectivo a los incidentes.

2. ¿Qué es una API REST?
Una API REST es un "intermediario" que permite el intercambio de información entre un cliente (como un navegador web, una app móvil o Postman) y el servidor o base de datos mediante el protocolo HTTP. La información se envía y se recibe en formato JSON, y para indicar qué acción se quiere hacer se usan métodos como GET (consultar), POST (crear), PUT o PATCH (actualizar) y DELETE (eliminar).

3. ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?
Una API REST sería la alternativa adecuada para resolver este problema por los siguientes tres puntos:
* Centralización y estandarización: todos los reportes llegan con la misma estructura de datos a una única base de datos.
* Independencia de plataforma: al usar estándares web (HTTP/JSON), el backend puede ser consumido al mismo tiempo por los celulares de los transportadores y por los computadores de la oficina.
* Escalabilidad y mantenimiento: se pueden cambiar las aplicaciones visuales (frontend) o integrar nuevos sistemas logísticos sin reescribir la lógica de negocio.

4. ¿Qué aplicaciones o sistemas podrían consumir esta API?
* App móvil para los transportadores, en la cual puedan reportar cualquier novedad con las entregas en el mismo momento en que ésta suceda.
* Página web para el equipo de operaciones, en donde puedan ver las novedades reportadas, darles seguimiento y marcar cuáles se solucionaron.
* Página web/app móvil para los clientes, en donde puedan ver el estado de su paquete.
* Sistemas internos de TCC, por ejemplo, el de facturación o el de rutas, para que usen esa misma información.

## 2. [Arquitectura por capas]

```text
+-----------------------------------------------------------------------------+
|                              CLIENTE EXTERNO                                |
|        (App móvil transportadores / Panel web operaciones / Postman)        |
+-----------------------------------------------------------------------------+
                                     |  ^
        1. Petición HTTP (JSON)      |  |  8. Respuesta HTTP (JSON + código de estado)
                                     v  |
+-----------------------------------------------------------------------------+
|                CAPA DE PRESENTACIÓN / CONTROLADOR                           |
|                (@RestController - NovedadController)                        |
|  * Expone los endpoints REST (/api/novedades).                              |
|  * Convierte el JSON de entrada en objetos Java y valida el formato básico. |
|  * Devuelve respuestas HTTP estandarizadas (ResponseEntity).                |
+-----------------------------------------------------------------------------+
                                     |  ^
        2. Llama al servicio         |  |  7. Retorna el objeto procesado
                                     v  |
+-----------------------------------------------------------------------------+
|                CAPA DE LÓGICA DE NEGOCIO                                    |
|                (@Service - NovedadService)                                  |
|  * Ejecuta las reglas de negocio (validar guía, asignar estado PENDIENTE).  |
|  * Lanza excepciones de negocio personalizadas.                             |
+-----------------------------------------------------------------------------+
                                     |  ^
        3. Invoca operación CRUD     |  |  6. Retorna la entidad persistida
                                     v  |
+-----------------------------------------------------------------------------+
|                CAPA DE ACCESO A DATOS (PERSISTENCIA)                        |
|                (NovedadRepository extends JpaRepository<Novedad, Long>)     |
|  * Traduce operaciones Java a consultas SQL mediante JPA/Hibernate.         |
+-----------------------------------------------------------------------------+
                                     |  ^
        4. Ejecuta sentencia SQL     |  |  5. Devuelve registros / confirmación
                                     v  |
+-----------------------------------------------------------------------------+
|                              BASE DE DATOS                                  |
|                     (MySQL / PostgreSQL - tabla: novedades)                 |
+-----------------------------------------------------------------------------+

  [ CAPA TRANSVERSAL: Modelo / Entidades (@Entity Novedad, enum EstadoNovedad) ]
  (La usan el controlador, el servicio y el repositorio para transportar los datos)

  [ CAPA TRANSVERSAL: Manejo de errores (@RestControllerAdvice) ]
  (Convierte las excepciones en respuestas HTTP con su código correspondiente)

```

### Propósito de cada capa 
  * Controlador (NovedadController): es la puerta de entrada de la API. Recibe las peticiones de la app de los transportadores o del panel web, verifica que tengan la estructura correcta y delega el trabajo al servicio, sin contener lógica de negocio.
  * Servicio (NovedadService): es el núcleo operativo. Aplica las políticas de TCC, por ejemplo: toda novedad nueva inicia como PENDIENTE y no se puede eliminar una novedad ya solucionada.
  * Repositorio (NovedadRepository): se encarga de abstraer la base de datos. Permite guardar, buscar, actualizar y eliminar novedades (CRUD) sin escribir SQL manual.
  * Modelo (Novedad): define la estructura de la información que TCC necesita conservar: guía, transportador, municipio, descripción, fecha y estado. 

### Flujo al registrar una novedad
1. El transportador llena el formulario en su app y envía POST /api/novedades con los datos en JSON.
2. NovedadController recibe el JSON, lo convierte en un objeto Java y lo envía al servicio.
3. NovedadService verifica que el número de guía y la descripción no estén vacíos. Antes de guardar, la entidad asigna automáticamente la fecha y hora actual y el estado inicial PENDIENTE (con `@PrePersist`), así que se ignora cualquier estado que haya enviado el cliente.
4. El servicio llama al método save() de NovedadRepository.
5. El repositorio, apoyado en JPA/Hibernate, genera y ejecuta la sentencia INSERT INTO novedades ... en la base de datos.
6. La base de datos guarda el registro y genera el id autoincremental. La confirmación regresa por el repositorio y el servicio hasta el controlador, que responde al transportador con 201 Created y los datos guardados.

## 3. [Modelado de la información]

### Enumeración de estados permitidos (`EstadoNovedad.java`)

```java
package com.tcc.novedades.model;

public enum EstadoNovedad {
    PENDIENTE,
    EN_REVISION,
    SOLUCIONADA
}
```

### Entidad principal (`Novedad.java`)

```java
package com.tcc.novedades.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "novedades")
public class Novedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_guia", nullable = false, length = 50)
    private String numeroGuia;

    @Column(name = "nombre_transportador", nullable = false, length = 100)
    private String nombreTransportador;

    @Column(nullable = false, length = 80)
    private String municipio;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoNovedad estado;

    // Constructor vacío requerido por JPA
    public Novedad() {
    }

    // Se ejecuta automáticamente antes de insertar en la base de datos
    @PrePersist
    protected void onCreate() {
        this.fechaRegistro = LocalDateTime.now();
        this.estado = EstadoNovedad.PENDIENTE;
    }

    // Getters y setters (encapsulamiento)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroGuia() { return numeroGuia; }
    public void setNumeroGuia(String numeroGuia) { this.numeroGuia = numeroGuia; }

    public String getNombreTransportador() { return nombreTransportador; }
    public void setNombreTransportador(String nombreTransportador) { this.nombreTransportador = nombreTransportador; }

    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public EstadoNovedad getEstado() { return estado; }
    public void setEstado(EstadoNovedad estado) { this.estado = estado; }
}
```

### Justificación de los tipos de datos

| Atributo | Tipo | Justificación |
|---|---|---|
| `id` | `Long` | Soporta muchos registros y la base de datos lo genera automáticamente (`@GeneratedValue`). |
| `numeroGuia` | `String` | Aunque tenga números, no se hacen operaciones matemáticas con ella y puede tener letras o ceros a la izquierda que un número eliminaría. |
| `nombreTransportador`, `municipio` | `String` | Son textos de longitud variable. |
| `descripcion` | `String` (500) | Se deja un límite de 500 caracteres para describir bien el incidente. |
| `fechaRegistro` | `LocalDateTime` | Guarda la fecha y la hora exacta del reporte, dato clave para medir tiempos de respuesta. No se puede modificar después (`updatable = false`). |
| `estado` | `EstadoNovedad` (enum) | Solo permite los tres estados definidos por TCC. Con `@Enumerated(EnumType.STRING)` se guarda el nombre del estado en texto, lo que evita errores y se lee fácil en la base de datos. |

## 4. Diseño de endpoints

| Qué se quiere hacer | Método HTTP | Endpoint | Código si sale bien |
|---|---|---|---|
| Registrar una novedad | `POST` | `/api/novedades` | `201 Created` |
| Ver todas las novedades | `GET` | `/api/novedades` | `200 OK` |
| Ver una novedad por su id | `GET` | `/api/novedades/{id}` | `200 OK` |
| Ver las novedades de un estado | `GET` | `/api/novedades?estado={estado}` | `200 OK` |
| Cambiar el estado de una novedad | `PATCH` | `/api/novedades/{id}/estado` | `200 OK` |
| Eliminar una novedad | `DELETE` | `/api/novedades/{id}` | `204 No Content` |

> Nota: elegimos `PATCH` para cambiar el estado porque solo modificamos ese dato y no toda la novedad. Si quisiéramos cambiar todos los datos, usaríamos `PUT`.

### ¿Qué anotaciones de Spring Boot usaríamos?

- En la clase: `@RestController`, para indicar que esta clase recibe las peticiones y responde en JSON, y `@RequestMapping("/api/novedades")`, para definir la ruta principal.
- En cada método: `@PostMapping` para registrar, `@GetMapping` para consultar, `@PatchMapping` para cambiar el estado y `@DeleteMapping` para eliminar.
- Para recibir datos:
  - `@RequestBody`: para recibir los datos que llegan en el JSON.
  - `@PathVariable`: para tomar el `id` que viene en la URL.
  - `@RequestParam`: para tomar el estado por el que se quiere filtrar.

### ¿Qué información debe enviar el cliente para registrar una novedad?

El cliente solo debe enviar el número de guía, el nombre del transportador, el municipio y la descripción de lo que pasó. El `id`, la fecha de registro y el estado no los envía, porque el sistema los pone solo: el id se genera automáticamente, la fecha es la del momento del registro y el estado siempre empieza en `PENDIENTE`.

### Ejemplo de solicitud para registrar una novedad

`POST /api/novedades`

```json
{
  "numeroGuia": "TCC-90482716",
  "nombreTransportador": "Carlos Andrés Gómez",
  "municipio": "Envigado",
  "descripcion": "Destinatario ausente en el domicilio tras dos llamados en portería; se deja aviso de visita."
}
```

### Ejemplo de solicitud para actualizar el estado

`PATCH /api/novedades/15/estado`

```json
{
  "estado": "EN_REVISION"
}
```

## 5. Lógica de negocio y manejo de errores

Para que cada error responda con el código HTTP correcto, y no con un `500` (error del servidor), creamos excepciones propias. Cada una representa un tipo de error, y un manejador global (`@RestControllerAdvice`) se encarga de convertirlas en la respuesta que recibe el cliente.

```java
// Excepciones personalizadas (cada una va en su propio archivo)
public class DatoInvalidoException extends RuntimeException {
    public DatoInvalidoException(String mensaje) { super(mensaje); }
}

public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) { super(mensaje); }
}

public class OperacionNoPermitidaException extends RuntimeException {
    public OperacionNoPermitidaException(String mensaje) { super(mensaje); }
}
```

```java
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(DatoInvalidoException.class)
    public ResponseEntity<Map<String, String>> manejarDatoInvalido(DatoInvalidoException ex) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Solicitud inválida", "mensaje", ex.getMessage()));
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Recurso no encontrado", "mensaje", ex.getMessage()));
    }

    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ResponseEntity<Map<String, String>> manejarConflicto(OperacionNoPermitidaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "Operación no permitida", "mensaje", ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> manejarEstadoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", "Estado no permitido",
                "mensaje", "El estado enviado no es válido. Valores permitidos: PENDIENTE, EN_REVISION, SOLUCIONADA."));
    }
}
```

### Situación A: Registro sin número de guía

- **Dónde se valida:** en el **servicio** (`NovedadService`), antes de guardar. También se puede reforzar en el controlador con `@NotBlank` en el campo y `@Valid` en el `@RequestBody`.
- **Cómo se implementa:**

```java
if (novedad.getNumeroGuia() == null || novedad.getNumeroGuia().trim().isEmpty()) {
    throw new DatoInvalidoException("No se puede registrar una novedad sin número de guía.");
}
```

- **Código HTTP:** `400 Bad Request`, porque la solicitud llegó incompleta.
- **Mensaje al cliente:**

```json
{
  "error": "Solicitud inválida",
  "mensaje": "No se puede registrar una novedad sin número de guía."
}
```

### Situación B: Eliminar una novedad en estado SOLUCIONADA

- **Dónde se valida:** en el **servicio** (`NovedadService`), porque primero hay que buscar la novedad en la base de datos para saber en qué estado está.
- **Cómo se implementa:**

```java
Novedad novedad = novedadRepository.findById(id)
        .orElseThrow(() -> new RecursoNoEncontradoException("No existe una novedad con el ID: " + id));

if (novedad.getEstado() == EstadoNovedad.SOLUCIONADA) {
    throw new OperacionNoPermitidaException(
            "No es posible eliminar la novedad porque su estado actual es SOLUCIONADA.");
}

novedadRepository.delete(novedad);
```

- **Código HTTP:** `409 Conflict`, porque la acción choca con el estado actual de la novedad.
- **Mensaje al cliente:**

```json
{
  "error": "Operación no permitida",
  "mensaje": "No es posible eliminar la novedad porque su estado actual es SOLUCIONADA."
}
```

### Situación C: Actualizar una novedad con un ID que no existe

- **Dónde se valida:** en el **servicio** (`NovedadService`), usando el método `findById()` del repositorio. Si no encuentra la novedad, lanza la excepción.
- **Cómo se implementa:**

```java
Novedad novedad = novedadRepository.findById(id)
        .orElseThrow(() -> new RecursoNoEncontradoException(
                "No se puede actualizar: no existe una novedad con el ID " + id + "."));
```

- **Código HTTP:** `404 Not Found`, porque la novedad que se quiere actualizar no existe.
- **Mensaje al cliente:**

```json
{
  "error": "Recurso no encontrado",
  "mensaje": "No se puede actualizar: no existe una novedad con el ID 99."
}
```

### Situación D: Enviar el estado no permitido "Cancelada"

- **Dónde se valida:** en dos partes:
  - **En el controlador y el manejador global:** como `estado` es de tipo `EstadoNovedad` (enum), Spring rechaza automáticamente cualquier texto que no sea `PENDIENTE`, `EN_REVISION` o `SOLUCIONADA`. Lanza `HttpMessageNotReadableException`, y el `@RestControllerAdvice` la convierte en una respuesta `400`.
  - **En el modelo:** al registrar una novedad nueva, el estado siempre se pone en `PENDIENTE` (`@PrePersist`), así que el cliente nunca puede crear una novedad con un estado inventado.
- **Código HTTP:** `400 Bad Request`, porque el cliente envió un valor que la API no acepta.
- **Mensaje al cliente:**

```json
{
  "error": "Estado no permitido",
  "mensaje": "El estado enviado no es válido. Valores permitidos: PENDIENTE, EN_REVISION, SOLUCIONADA."
}
```