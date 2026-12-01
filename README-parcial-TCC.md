
# Parcial TCC: Sistema de gestión de novedades logísticas

**Integrantes:**

- Diógenes Zambrano
- Hernán Darío Pérez
- Felipe Hincapié

---

## Pregunta 1. Comprensión del problema

### ¿Qué problema busca solucionar la empresa?

Busca centralizar la información de la operación para el seguimiento de los incidentes, reportar diferentes soluciones mediante diferentes canales como telefónicas y mensajes de WhatsApp. Esto con el fin de mejorar el flujo de trabajo y mejorar la atención a los clientes.

### ¿Qué es una API REST?

Es un conjunto de reglas y estándares que permite que dos sistemas o aplicaciones se comuniquen entre sí a través de internet utilizando el protocolo HTTP

### ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?

Debido a que la API REST contiene los protocolos necesarios para dar solución a las necesidades que presenta la empresa, en la manera en la que cada una de estas se puede gestionar e individualizar para encontrar la información que se requiere y a su vez de una manera rápida y especifica.

### ¿Qué aplicaciones o sistemas podrían consumir esta API?

Aplicación móvil, Web, Escritorio e interfaces de automatización, Un chatbot de WhatsApp que registre la novedad automáticamente

---

## Pregunta 2. Arquitectura por capas

![Arquitectura por capas](img/arquitectura-capas.jpeg)

---

## Pregunta 3. Modelado de la información

### 3.1 Representación de los estados permitidos: `EstadoNovedad`

```java
package com.example.tcc.models.helpers;

public enum EstadoNovedad {
    PENDIENTE,
    EN_REVISION,
    SOLUCIONADA
}
```

Usamos un **enum** porque restringe los valores posibles a los tres estados que definió la empresa. Si el estado fuera un `String`, se podría guardar cualquier texto, como "Cancelada" o "pendiente " con un espacio de más.

### 3.2 Entidad `Novedad`

```java
package com.example.tcc.models;

import java.time.LocalDateTime;
import java.util.UUID;

import com.example.tcc.models.helpers.EstadoNovedad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "novedades")
public class Novedad {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero_guia", nullable = false, length = 30)
    private String numeroGuia;

    @Column(name = "nombre_transportador", nullable = false, length = 100)
    private String nombreTransportador;

    @Column(name = "municipio", nullable = false, length = 50)
    private String municipio;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoNovedad estado;

    // Constructor vacío: obligatorio para JPA
    public Novedad() {
    }

    public Novedad(UUID id, String numeroGuia, String nombreTransportador, String municipio,
                   String descripcion, LocalDateTime fechaRegistro, EstadoNovedad estado) {
        this.id = id;
        this.numeroGuia = numeroGuia;
        this.nombreTransportador = nombreTransportador;
        this.municipio = municipio;
        this.descripcion = descripcion;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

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

### 3.3 Justificación de los tipos de datos

| Atributo | Tipo | Justificación |
|---|---|---|
| `id` | `UUID` | Es un identificador único global que JPA genera automáticamente. No es predecible como un 1, 2, 3, y por eso es más seguro de exponer en las URLs. |
| `numeroGuia` | `String` | Aunque se vea como un número, **no se usa para cálculos**. Puede tener ceros a la izquierda o letras, y con un `Long` esos ceros se perderían. |
| `nombreTransportador` | `String` | Es texto. |
| `municipio` | `String` | Es texto. *Mejora posible:* un enum con los 10 municipios del Valle de Aburrá, para evitar errores de escritura. |
| `descripcion` | `String` (500) | Es texto libre, así que se le da mayor longitud. |
| `fechaRegistro` | `LocalDateTime` | Guarda fecha **y hora** del incidente, algo importante en logística. La asigna el servidor. |
| `estado` | `EstadoNovedad` (enum) | Solo admite los 3 estados permitidos por la empresa. |

### 3.4 Encapsulamiento y anotaciones

- **Encapsulamiento:** todos los atributos son `private` y solo se accede a ellos con **getters y setters** públicos.
- `@Entity` indica que la clase es una entidad JPA, es decir, que se guarda en la BD.
- `@Table(name = "novedades")` define el nombre de la tabla.
- `@Id` y `@GeneratedValue(strategy = GenerationType.UUID)` marcan la llave primaria y hacen que se genere automáticamente.
- `@Column(nullable = false, length = ...)` refuerza los campos obligatorios también en la base de datos.
- `@Enumerated(EnumType.STRING)` guarda el estado como texto (`"PENDIENTE"`) y no como un número. Así, si después se reordena el enum, los datos guardados no se dañan.

---

## Pregunta 4. Diseño de endpoints

Ruta base: `/api/v1/novedades`

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad | `POST` | `/api/v1/novedades` | **201 Created** |
| Consultar todas las novedades | `GET` | `/api/v1/novedades` | **200 OK** |
| Consultar una novedad por identificador | `GET` | `/api/v1/novedades/{id}` | **200 OK** |
| Consultar novedades por estado | `GET` | `/api/v1/novedades/estado/{estado}` | **200 OK** |
| Actualizar el estado de una novedad | `PATCH` | `/api/v1/novedades/{id}/estado` | **200 OK** |
| Eliminar una novedad | `DELETE` | `/api/v1/novedades/{id}` | **204 No Content** |

> **¿Por qué PATCH?** PUT reemplaza el recurso completo, mientras que PATCH modifica **solo una parte**, que aquí es únicamente el estado. `PUT /api/v1/novedades/{id}` también sería válido.
>
> **¿Por qué 204 al eliminar?** La operación fue exitosa y no hay contenido que devolver. Si se devuelve un cuerpo, por ejemplo `true`, se usa **200 OK**.

### 4.1 Anotaciones de Spring Boot utilizadas

| Anotación | Dónde | Para qué |
|---|---|---|
| `@RestController` | Clase controlador | Marca la clase como controlador REST; las respuestas se convierten a JSON. |
| `@RequestMapping("/api/v1/novedades")` | Clase controlador | Define la ruta base. |
| `@PostMapping` | Método | Atiende las peticiones POST (crear). |
| `@GetMapping` | Método | Atiende las peticiones GET (consultar). |
| `@PatchMapping` / `@PutMapping` | Método | Atiende las peticiones PATCH o PUT (actualizar). |
| `@DeleteMapping` | Método | Atiende las peticiones DELETE (eliminar). |
| `@RequestBody` | Parámetro | Convierte el JSON del cuerpo en un objeto Java. |
| `@PathVariable` | Parámetro | Toma un valor de la URL, como `{id}` o `{estado}`. |
| `@Autowired` | Atributo | Inyecta la dependencia: el servicio en el controlador y el repositorio en el servicio. |
| `@Service` / `@Repository` | Clases | Registran el servicio y el repositorio como beans de Spring. |

### 4.2 Información que envía el cliente para registrar

El cliente envía **solo**:

- `numeroGuia` (obligatorio)
- `nombreTransportador`
- `municipio`
- `descripcion` (obligatoria)

El cliente **no** envía:

- `id`: lo genera la base de datos.
- `fechaRegistro`: la asigna el servidor con `LocalDateTime.now()`.
- `estado`: toda novedad nueva inicia en `PENDIENTE` por regla de negocio.

### 4.3 Ejemplo de JSON para registrar una novedad

**Petición:** `POST /api/v1/novedades`

```json
{
  "numeroGuia": "0045871236",
  "nombreTransportador": "Carlos Restrepo",
  "municipio": "Itagüí",
  "descripcion": "Destinatario ausente, se dejó aviso en portería."
}
```

**Respuesta:** `201 Created`

```json
{
  "id": "3f6c2a9e-8b1d-4c7a-9e2f-1a2b3c4d5e6f",
  "numeroGuia": "0045871236",
  "nombreTransportador": "Carlos Restrepo",
  "municipio": "Itagüí",
  "descripcion": "Destinatario ausente, se dejó aviso en portería.",
  "fechaRegistro": "2026-12-02T08:35:12",
  "estado": "PENDIENTE"
}
```

**Ejemplo para actualizar el estado:** `PATCH /api/v1/novedades/{id}/estado`

```json
{
  "estado": "EN_REVISION"
}
```

### 4.4 Repositorio

```java
package com.example.tcc.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.tcc.models.Novedad;
import com.example.tcc.models.helpers.EstadoNovedad;

@Repository
public interface INovedadRepositorio extends JpaRepository<Novedad, UUID> {

    // Consulta derivada: Spring genera "SELECT ... WHERE estado = ?"
    List<Novedad> findByEstado(EstadoNovedad estado);
}
```

### 4.5 Controlador

```java
package com.example.tcc.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.tcc.models.Novedad;
import com.example.tcc.models.helpers.EstadoNovedad;
import com.example.tcc.services.NovedadServicio;

@RestController
@RequestMapping("/api/v1/novedades")
public class NovedadControlador {

    @Autowired
    private NovedadServicio servicio;

    @PostMapping
    public ResponseEntity<Novedad> registrar(@RequestBody Novedad datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.servicio.registrar(datos));
    }

    @GetMapping
    public ResponseEntity<List<Novedad>> buscarTodas() {
        return ResponseEntity.status(HttpStatus.OK).body(this.servicio.buscarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Novedad> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK).body(this.servicio.buscarPorId(id));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<Novedad>> buscarPorEstado(@PathVariable EstadoNovedad estado) {
        return ResponseEntity.status(HttpStatus.OK).body(this.servicio.buscarPorEstado(estado));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Novedad> actualizarEstado(@PathVariable UUID id, @RequestBody Novedad datos) {
        return ResponseEntity.status(HttpStatus.OK).body(this.servicio.actualizarEstado(id, datos.getEstado()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        this.servicio.eliminar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
```

---

## Pregunta 5. Lógica de negocio y manejo de errores

Las reglas de negocio se implementan en la **capa de servicio**. Cuando una regla se incumple, se lanza una `ResponseStatusException`; Spring la convierte automáticamente en una respuesta HTTP con el código y el mensaje indicados.

### 5.1 Servicio

```java
package com.example.tcc.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.tcc.models.Novedad;
import com.example.tcc.models.helpers.EstadoNovedad;
import com.example.tcc.repositories.INovedadRepositorio;

@Service
public class NovedadServicio {

    @Autowired
    private INovedadRepositorio repositorio;

    // Registrar: Situación A y reglas de registro
    public Novedad registrar(Novedad datos) {
        if (datos.getNumeroGuia() == null || datos.getNumeroGuia().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El número de guía es obligatorio");
        }
        if (datos.getDescripcion() == null || datos.getDescripcion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La descripción de la novedad es obligatoria");
        }
        // Regla: toda novedad nueva inicia en PENDIENTE (se ignora lo que envíe el cliente)
        datos.setEstado(EstadoNovedad.PENDIENTE);
        datos.setFechaRegistro(LocalDateTime.now());
        return this.repositorio.save(datos);
    }

    public List<Novedad> buscarTodas() {
        return this.repositorio.findAll();
    }

    public Novedad buscarPorId(UUID id) {
        return this.repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe una novedad con el id " + id));
    }

    public List<Novedad> buscarPorEstado(EstadoNovedad estado) {
        return this.repositorio.findByEstado(estado);
    }

    // Actualizar estado: Situación C
    public Novedad actualizarEstado(UUID id, EstadoNovedad nuevoEstado) {
        Novedad existente = this.buscarPorId(id); // si no existe -> 404
        if (nuevoEstado == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El estado es obligatorio. Valores permitidos: PENDIENTE, EN_REVISION, SOLUCIONADA");
        }
        existente.setEstado(nuevoEstado);
        return this.repositorio.save(existente);
    }

    // Eliminar: Situación B
    public void eliminar(UUID id) {
        Novedad existente = this.buscarPorId(id); // si no existe -> 404
        if (existente.getEstado() == EstadoNovedad.SOLUCIONADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar una novedad que ya está solucionada");
        }
        this.repositorio.deleteById(id);
    }
}
```

### 5.2 Análisis de las situaciones

#### Situación A: registrar una novedad sin número de guía

- **Capa:** servicio (`NovedadServicio.registrar`). También podría ir en una clase auxiliar de validación marcada con `@Component`.
- **Implementación:** antes de guardar, se valida `if (numeroGuia == null || numeroGuia.isBlank())` y, si se cumple, se lanza `ResponseStatusException`.
- **Código HTTP:** `400 Bad Request`, porque el cliente envió datos incompletos.
- **Mensaje:** `"El número de guía es obligatorio"`

#### Situación B: eliminar una novedad en estado solucionada

- **Capa:** servicio (`NovedadServicio.eliminar`), porque es una **regla de negocio**.
- **Implementación:** se busca la novedad con `findById`. Si su estado es `SOLUCIONADA`, se lanza la excepción y **no** se llama a `deleteById`.
- **Código HTTP:** `409 Conflict`. La petición está bien formada y la novedad existe, pero **su estado actual impide la operación**. `400 Bad Request` también es aceptable.
- **Mensaje:** `"No se puede eliminar una novedad que ya está solucionada"`

#### Situación C: actualizar una novedad con un id que no existe

- **Capa:** servicio (`NovedadServicio.actualizarEstado` llama a `buscarPorId`).
- **Implementación:** `findById(id)` devuelve un `Optional`. Si viene vacío, `orElseThrow` lanza la excepción.
- **Código HTTP:** `404 Not Found`, porque el recurso solicitado no existe.
- **Mensaje:** `"No existe una novedad con el id {id}"`

#### Situación D: registrar una novedad con el estado "Cancelada"

- **Capa:** el **modelo**, a través del enum `EstadoNovedad`, junto con el **controlador** al convertir el JSON. Además, el **servicio** aplica la regla del estado inicial.
- **Implementación:**
  1. Como `estado` es un enum, cuando Jackson intenta convertir `"Cancelada"` no la encuentra entre `PENDIENTE`, `EN_REVISION` y `SOLUCIONADA`. Lanza `HttpMessageNotReadableException` y Spring responde 400 automáticamente; la petición nunca llega al servicio.
  2. Aunque el cliente envíe un estado válido al registrar, el servicio lo **sobrescribe** con `PENDIENTE`.
  3. Para personalizar el mensaje se usa un manejador global de errores:

```java
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> estadoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Estado no válido. Valores permitidos: PENDIENTE, EN_REVISION, SOLUCIONADA");
    }
}
```

- **Código HTTP:** `400 Bad Request`
- **Mensaje:** `"Estado no válido. Valores permitidos: PENDIENTE, EN_REVISION, SOLUCIONADA"`

### 5.3 Resumen

| Situación | Capa | Validación | Código HTTP | Mensaje |
|---|---|---|---|---|
| A. Sin número de guía | Servicio / Validación | `null` o `isBlank()` | 400 Bad Request | El número de guía es obligatorio |
| B. Eliminar una solucionada | Servicio | `estado == SOLUCIONADA` | 409 Conflict | No se puede eliminar una novedad que ya está solucionada |
| C. Id inexistente | Servicio | `findById` → `orElseThrow` | 404 Not Found | No existe una novedad con el id {id} |
| D. Estado "Cancelada" | Modelo (enum) + Controlador | Conversión JSON → enum | 400 Bad Request | Estado no válido. Valores permitidos: PENDIENTE, EN_REVISION, SOLUCIONADA |
