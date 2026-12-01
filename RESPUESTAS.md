# Evaluación de Backend – API REST con Spring Boot

**Caso:** TCC – Sistema de gestión de novedades logísticas

## Integrantes

- Nombre: ______________________________  Documento: ____________________
- Nombre: ______________________________  Documento: ____________________
- Nombre: ______________________________  Documento: ____________________

## Índice

1. [Pregunta 1. Comprensión del problema](#pregunta-1-comprensión-del-problema)
2. [Pregunta 2. Arquitectura por capas](#pregunta-2-arquitectura-por-capas)
3. [Pregunta 3. Modelado de la información](#pregunta-3-modelado-de-la-información)
4. [Pregunta 4. Diseño de endpoints](#pregunta-4-diseño-de-endpoints)
5. [Pregunta 5. Lógica de negocio y manejo de errores](#pregunta-5-lógica-de-negocio-y-manejo-de-errores)
6. [Resumen de las reglas de negocio](#resumen-de-las-reglas-de-negocio)

---

## Pregunta 1. Comprensión del problema

### 1. ¿Qué problema busca solucionar la empresa?

Hoy los transportadores de TCC reportan lo que les pasa en la entrega (destinatario ausente, dirección incorrecta, paquete averiado, retraso, dificultad de acceso o entrega rechazada) por llamadas telefónicas y mensajes de WhatsApp. Eso genera varios problemas:

- **La información está dispersa.** Cada reporte queda en el celular de alguien o en un chat, y no en un solo lugar.
- **No hay seguimiento.** Nadie puede saber con facilidad cuántas novedades siguen pendientes, cuáles se están revisando y cuáles ya se solucionaron.
- **Se toman malas decisiones.** El equipo de operaciones no tiene datos ordenados para ver, por ejemplo, en qué municipio del Valle de Aburrá se repiten más las direcciones incorrectas.
- **Se pueden perder reportes.** Un mensaje de WhatsApp se puede pasar por alto o borrar.

La empresa necesita **centralizar el registro de las novedades** y poder **seguirlas en el tiempo** (pendiente, en revisión, solucionada). Para eso se diseña un servicio en Java con Spring Boot.

### 2. ¿Qué es una API REST?

Una **API** (Application Programming Interface) es una forma en que un programa le pide cosas a otro programa de manera ordenada. **REST** es un estilo para construir esas APIs usando el protocolo **HTTP**, el mismo que usan las páginas web.

Una analogía sencilla es el **mesero de un restaurante**:

| En el restaurante | En la API |
|---|---|
| El cliente en la mesa | La aplicación que consume la API (app móvil, página web) |
| El mesero | La API |
| La carta del menú | La documentación de los endpoints disponibles |
| La cocina | El sistema interno (lógica de negocio y base de datos) |

El cliente no entra a la cocina: le hace el pedido al mesero, y el mesero le trae la respuesta. Igual pasa con la API: el cliente nunca toca la base de datos directamente, solo hace solicitudes a la API y esta responde.

Las características principales de REST son:

- **Recursos con una dirección (URL).** Todo se trata como un recurso. Aquí el recurso es la novedad, con direcciones como `/api/novedades` o `/api/novedades/5`.
- **Métodos HTTP con significado.** `GET` consulta, `POST` crea, `PATCH` o `PUT` modifica y `DELETE` elimina.
- **Códigos de estado HTTP.** La respuesta indica qué pasó: `200` todo bien, `201` creado, `400` datos mal enviados, `404` no existe, `409` conflicto.
- **Sin estado (stateless).** Cada solicitud trae toda la información que el servidor necesita; el servidor no recuerda las solicitudes anteriores.
- **Datos en JSON.** El formato más común para enviar y recibir información, fácil de leer para personas y programas.

### 3. ¿Por qué una API REST es una alternativa adecuada?

- **Centraliza la información.** Todos los reportes llegan al mismo servicio y se guardan en una sola base de datos. Se acaba el problema de WhatsApp y las llamadas sueltas.
- **Sirve a muchos clientes con el mismo código.** La lógica (por ejemplo, "no se elimina una novedad solucionada") se escribe una sola vez en el servidor, y la usan la app del transportador, el panel de operaciones y cualquier otro sistema.
- **Está pensada para estas operaciones.** Los seis requerimientos (registrar, consultar todas, consultar una, consultar por estado, actualizar estado y eliminar) encajan directamente con `POST`, `GET`, `PATCH` y `DELETE`.
- **Es estándar y fácil de integrar.** HTTP y JSON los entiende casi cualquier lenguaje o plataforma, así que TCC no queda amarrada a una sola tecnología de cliente.
- **Aplica las reglas del negocio de forma uniforme.** Al validar en el servidor, ningún cliente puede saltarse las reglas (por ejemplo, registrar sin número de guía).
- **Escala bien.** Como no guarda estado entre solicitudes, si crece el número de transportadores se pueden poner más copias del servicio.
- **Spring Boot lo facilita.** Trae servidor web, validaciones y acceso a base de datos listos para usar, lo que reduce el tiempo de desarrollo.

### 4. ¿Qué aplicaciones o sistemas podrían consumir esta API?

| Consumidor | Qué haría con la API |
|---|---|
| **App móvil del transportador** | Registrar una novedad en el momento en que ocurre, desde la calle, en vez de llamar o escribir por WhatsApp. |
| **Panel web de operaciones** | Ver todas las novedades, filtrar las pendientes, cambiar su estado a "en revisión" o "solucionada" y eliminar las registradas por error. |
| **Herramienta de informes o BI** | Leer las novedades para sacar estadísticas: cuáles son los motivos más frecuentes, qué municipios tienen más problemas y cuánto tardan en solucionarse. |
| **Sistema de rastreo para el cliente final** | Consultar si un envío tiene una novedad y en qué estado está, para informarle al destinatario. |
| **Bot de WhatsApp** | Recibir el mensaje del transportador, convertirlo en una solicitud `POST` y registrar la novedad automáticamente. Así se puede seguir usando WhatsApp, pero ahora la información queda centralizada. |

Todos estos consumidores usan los mismos endpoints; solo cambia la interfaz que ve cada usuario.

---

## Pregunta 2. Arquitectura por capas

### Idea general

Dividimos la aplicación en **capas**, donde cada una tiene una sola responsabilidad. Así el código es más ordenado, se puede probar por partes y un cambio en una capa (por ejemplo, cambiar de base de datos) no obliga a reescribir las demás. Una solicitud siempre entra por arriba (Controller), baja hasta la base de datos y vuelve a subir con la respuesta. Las capas **no se saltan**: el Controller no habla directamente con el Repository.

### Diagrama de capas

```mermaid
flowchart TD
    C["Cliente: app móvil, panel web, bot"]
    subgraph SB["Aplicación Spring Boot"]
        CT["Controller: NovedadController"]
        EH["GlobalExceptionHandler"]
        S["Service: NovedadService"]
        R["Repository: NovedadRepository"]
        M["Entity o Modelo: Novedad y EstadoNovedad"]
    end
    JPA["Spring Data JPA e Hibernate"]
    DB[("Base de datos: PostgreSQL o MySQL en producción, H2 en pruebas")]

    C -->|"Paso 1: Solicitud HTTP con JSON"| CT
    CT -->|"Paso 2: Llama a la lógica"| S
    S -->|"Paso 3: Pide guardar o consultar"| R
    R -->|"Paso 4: Usa"| JPA
    JPA -->|"Paso 5: Consultas SQL"| DB
    DB -->|"Paso 6: Filas de la tabla"| JPA
    JPA -->|"Paso 7: Objetos Java"| R
    R -->|"Paso 8: Devuelve entidades"| S
    S -->|"Paso 9: Devuelve resultado"| CT
    CT -->|"Paso 10: Respuesta HTTP con JSON"| C

    M -.->|"Se usa en todas las capas"| CT
    M -.->|"Se usa en todas las capas"| S
    M -.->|"Se usa en todas las capas"| R
    CT -.->|"Si hay error o la validación falla"| EH
    S -.->|"Si lanza una excepcion"| EH
    EH -.->|"Respuesta de error uniforme"| C
```

### Componentes y responsabilidades

| Componente | Responsabilidad | En esta solución |
|---|---|---|
| **Cliente** | Quien consume la API. Envía solicitudes HTTP y muestra la respuesta al usuario. | App móvil del transportador, panel de operaciones, bot de WhatsApp. |
| **Controller** | Es la puerta de entrada. Recibe la solicitud HTTP, convierte el JSON en un objeto Java, activa la validación de los campos y devuelve la respuesta con el código HTTP correcto. No contiene reglas de negocio. | `NovedadController` con `@RestController` y `@RequestMapping("/api/novedades")`. |
| **Service** | Es el cerebro del negocio. Aquí viven las reglas de TCC: toda novedad nueva queda PENDIENTE, no se elimina una solucionada, no se actualiza una que no existe. | `NovedadService` con `@Service`. |
| **Repository** | Se encarga solo de guardar y leer datos. Oculta el acceso a la base de datos. | `NovedadRepository`, una interfaz que extiende `JpaRepository<Novedad, Long>` y agrega `findByEstado`. |
| **Entity / Modelo** | Representa los datos del negocio y cómo se guardan en la tabla. Incluye las validaciones básicas de los campos. | `Novedad` (con `@Entity`) y el enum `EstadoNovedad`. |
| **GlobalExceptionHandler** | Atrapa los errores de todas las capas y los convierte en una respuesta JSON uniforme con el código HTTP adecuado (400, 404, 409). | `GlobalExceptionHandler` con `@RestControllerAdvice`. |
| **Spring Data JPA / Hibernate** | Traduce entre objetos Java y tablas. Genera el SQL (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) sin que lo escribamos a mano. | Lo configura Spring Boot automáticamente; Hibernate es la implementación de JPA que trae Spring Boot por defecto. |
| **Base de datos** | Guarda la información de forma permanente en la tabla `novedades`. | PostgreSQL o MySQL en producción, H2 (en memoria) para pruebas. |

### Por qué separar en capas

- **Cada capa tiene un solo motivo para cambiar** (principio de responsabilidad única). Si TCC cambia una regla, se toca el Service; si cambia la base de datos, se toca solo la configuración (`application.properties` y el driver), y el Repository sigue igual gracias a JPA.
- **Las reglas están en un solo lugar.** Aunque haya varios clientes, todos pasan por el mismo Service.
- **Se puede probar cada parte por separado.**

### Flujo: un transportador registra una novedad

```mermaid
sequenceDiagram
    actor T as Transportador
    participant C as NovedadController
    participant V as Validación Bean Validation
    participant S as NovedadService
    participant R as NovedadRepository
    participant DB as Base de datos
    participant EH as GlobalExceptionHandler

    T->>C: POST /api/novedades con JSON
    C->>V: Valida el objeto Novedad
    alt Falta el número de guía
        V-->>EH: MethodArgumentNotValidException
        EH-->>T: 400 Bad Request con mensaje
    else Datos validos
        V-->>C: Datos correctos
        C->>S: registrar novedad
        S->>S: estado PENDIENTE y fecha actual
        S->>R: save novedad
        R->>DB: INSERT en novedades
        DB-->>R: Fila guardada con id
        R-->>S: Novedad guardada
        S-->>C: Novedad guardada
        C-->>T: 201 Created con JSON de la novedad
    end
```

### Paso a paso del registro

1. **El transportador envía la novedad.** Desde la app móvil, la API recibe un `POST /api/novedades` con un JSON que trae el número de guía, su nombre, el municipio y la descripción.
2. **El Controller recibe la solicitud.** Spring convierte el JSON en un objeto `Novedad` (por la anotación `@RequestBody`).
3. **Se validan los campos.** Por la anotación `@Valid`, Spring revisa las reglas de la entidad (`@NotBlank` en número de guía y descripción).
4. **Si falta el número de guía**, la validación falla **antes de entrar al Service**. Spring lanza `MethodArgumentNotValidException`, el `GlobalExceptionHandler` la atrapa y el cliente recibe un `400 Bad Request` con el mensaje "El número de guía es obligatorio". No se ejecuta lógica de negocio ni se toca la base de datos.
5. **Si los datos son válidos**, el Controller llama a `novedadService.registrar(novedad)`.
6. **El Service aplica las reglas del negocio.** Pone el estado en `PENDIENTE` y la fecha de registro con la hora actual, ignorando lo que haya mandado el cliente en esos campos.
7. **El Repository guarda.** El Service llama a `novedadRepository.save(...)`. Spring Data JPA con Hibernate genera el `INSERT INTO novedades ...`.
8. **La base de datos guarda la fila** y le asigna el `id` automático.
9. **La respuesta sube por las capas.** La novedad guardada (ya con id, fecha y estado) vuelve del Repository al Service y de este al Controller.
10. **El Controller responde** `201 Created` con la novedad en formato JSON.

---

## Pregunta 3. Modelado de la información

### Enum de estados

El enum `EstadoNovedad` representa los tres estados que define la empresa. Un enum **garantiza que solo existan esos valores**: es imposible crear una novedad con el estado "CANCELADA" porque Java no la reconoce.

```java
package com.tcc.novedades.model;

public enum EstadoNovedad {
    PENDIENTE,
    EN_REVISION,
    SOLUCIONADA
}
```

### Clase `Novedad`

```java
package com.tcc.novedades.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "novedades")
public class Novedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de guía es obligatorio")
    @Size(max = 30, message = "El número de guía no puede superar 30 caracteres")
    @Column(nullable = false)
    private String numeroGuia;

    @Size(max = 100, message = "El nombre del transportador no puede superar 100 caracteres")
    private String nombreTransportador;

    @Size(max = 100, message = "El municipio no puede superar 100 caracteres")
    private String municipio;

    @NotBlank(message = "La descripción de la novedad es obligatoria")
    @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
    @Column(nullable = false, length = 500)
    private String descripcion;

    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    private EstadoNovedad estado;

    public Novedad() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroGuia() {
        return numeroGuia;
    }

    public void setNumeroGuia(String numeroGuia) {
        this.numeroGuia = numeroGuia;
    }

    public String getNombreTransportador() {
        return nombreTransportador;
    }

    public void setNombreTransportador(String nombreTransportador) {
        this.nombreTransportador = nombreTransportador;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public EstadoNovedad getEstado() {
        return estado;
    }

    public void setEstado(EstadoNovedad estado) {
        this.estado = estado;
    }
}
```

### Tabla de atributos

| Atributo | Tipo | Justificación |
|---|---|---|
| `id` | `Long` | Identificador único. Es la llave primaria (`@Id`) y la base de datos lo genera sola con `@GeneratedValue(strategy = GenerationType.IDENTITY)`. Se usa `Long` (y no `int`) porque es un objeto y puede ser `null` mientras la novedad no se ha guardado, su rango es mucho mayor que el de `int` (más de 2.147 millones) y es el tipo que se declara en `JpaRepository<Novedad, Long>`. |
| `numeroGuia` | `String` | Es texto porque el número de guía puede tener letras, guiones o ceros a la izquierda (por ejemplo `TCC-2026-004581`) y no se hacen operaciones matemáticas con él. Si fuera un número, se perderían los ceros. Es obligatorio: `@NotBlank` y `@Column(nullable = false)`, y se limita a 30 caracteres con `@Size`. |
| `nombreTransportador` | `String` | Es un nombre, o sea texto. Máximo 100 caracteres con `@Size`. |
| `municipio` | `String` | Nombre del municipio del Valle de Aburrá (Medellín, Bello, Itagüí, etc.), es texto. Máximo 100 caracteres con `@Size`. |
| `descripcion` | `String` | Texto libre que cuenta lo que pasó. Es obligatoria y se limita a 500 caracteres: `@Size(max = 500)` responde 400 con un mensaje claro si el texto es más largo, y `@Column(length = 500)` es el límite en la tabla (el valor por defecto, 255, se quedaría corto para describir una novedad). |
| `fechaRegistro` | `LocalDateTime` | Guarda fecha y hora del registro. Es mejor que `Date` porque es la clase moderna de Java, no se puede modificar por accidente y es fácil de usar. Se necesita la hora (no solo el día) para saber cuándo ocurrió cada novedad. La asigna el sistema, no el cliente. |
| `estado` | `EstadoNovedad` (enum) | Limita los valores a PENDIENTE, EN_REVISION y SOLUCIONADA. Con `@Enumerated(EnumType.STRING)` se guarda el nombre del estado en la base de datos. |

### Por qué `EnumType.STRING` y no `ORDINAL`

Con `ORDINAL`, la base de datos guarda la posición del estado: 0, 1 o 2. Si algún día alguien reordena el enum o agrega un estado en la mitad (por ejemplo, poner `RECHAZADA` antes de `SOLUCIONADA`), **los números cambian de significado y los datos viejos quedan corruptos**: una novedad que era SOLUCIONADA podría pasar a verse como otro estado. Con `STRING` se guarda el texto ("PENDIENTE"), que no depende del orden y además se entiende al mirar la tabla directamente.

### Encapsulamiento

Todos los atributos son `private`: nadie fuera de la clase puede leerlos o modificarlos directamente. El acceso se hace por medio de **getters y setters** públicos. Esto sirve porque:

- La clase controla cómo se usan sus datos; si mañana se quiere validar algo al asignar un valor, se hace en el setter sin cambiar el resto del programa.
- Protege la información de cambios accidentales desde otras clases.
- Jackson (que convierte el JSON en objetos y al revés) usa los getters y setters. Hibernate necesita el constructor vacío para crear los objetos y, como las anotaciones están sobre los atributos, accede a los campos directamente.

### Anotaciones usadas

| Anotación | Para qué sirve |
|---|---|
| `@Entity` | Indica que la clase es una entidad: se guarda en la base de datos. |
| `@Table(name = "novedades")` | Define el nombre de la tabla. |
| `@Id` | Marca el atributo que identifica de manera única cada fila. |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | La base de datos genera el id automáticamente (autoincremental). |
| `@Column(nullable = false, length = 500)` | Configura la columna: no acepta nulos y fija el tamaño máximo. |
| `@Enumerated(EnumType.STRING)` | Guarda el enum como texto. |
| `@NotBlank(message = "...")` | Valida que el texto no sea nulo, ni vacío, ni solo espacios, y define el mensaje de error. |
| `@Size(max = N, message = "...")` | Valida que el texto no pase de N caracteres; si lo supera, la API responde 400 con el mensaje en vez de fallar en la base de datos. |

---

## Pregunta 4. Diseño de endpoints

Todos los endpoints cuelgan de la ruta base `/api/novedades`. Se usan **sustantivos en plural** (el recurso) y no verbos: la acción la indica el método HTTP.

### Tabla de endpoints

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad | `POST` | `/api/novedades` | `201 Created` |
| Consultar todas las novedades | `GET` | `/api/novedades` | `200 OK` |
| Consultar una novedad por identificador | `GET` | `/api/novedades/{id}` | `200 OK` |
| Consultar novedades por estado | `GET` | `/api/novedades/estado/{estado}` | `200 OK` |
| Actualizar el estado de una novedad | `PATCH` | `/api/novedades/{id}/estado` | `200 OK` |
| Eliminar una novedad | `DELETE` | `/api/novedades/{id}` | `204 No Content` |

**Justificación de los códigos:**

- `POST` devuelve **201 Created** porque se creó un recurso nuevo; es más preciso que 200.
- `GET` devuelve **200 OK** porque solo se consulta.
- `DELETE` devuelve **204 No Content** porque la operación salió bien y ya no hay nada que mostrar, pues la novedad dejó de existir.
- **`PATCH` y no `PUT`:** `PUT` reemplaza el recurso completo (habría que mandar todos los campos otra vez), mientras que `PATCH` modifica solo una parte. Aquí únicamente cambia un campo, el estado, así que `PATCH` es lo correcto y evita que el cliente borre por error otros datos.

### 1. Anotaciones de Spring Boot para implementar los endpoints

| Anotación | Explicación |
|---|---|
| `@RestController` | Marca la clase como controlador REST: sus métodos devuelven datos (JSON) y no páginas HTML. |
| `@RequestMapping("/api/novedades")` | Define la ruta base de todos los endpoints de la clase. |
| `@PostMapping` | Asocia un método con solicitudes `POST` (registrar). |
| `@GetMapping` | Asocia un método con solicitudes `GET` (consultar). |
| `@PatchMapping` | Asocia un método con solicitudes `PATCH` (cambiar el estado). |
| `@DeleteMapping` | Asocia un método con solicitudes `DELETE` (eliminar). |
| `@PathVariable` | Toma un valor de la URL, como el `{id}` o el `{estado}`. |
| `@RequestBody` | Convierte el JSON del cuerpo de la solicitud en un objeto Java. |
| `@Valid` | Activa las validaciones (`@NotBlank`, `@NotNull`) del objeto recibido. |
| `ResponseEntity` | No es una anotación, es la clase que permite elegir el código HTTP y el cuerpo de la respuesta. |
| `@Service` | Marca la clase de lógica de negocio para que Spring la administre. |
| `@RestControllerAdvice` | Centraliza el manejo de errores de todos los controladores. |

La clase `NovedadController` recibe el `NovedadService` por **inyección por constructor**, sin `@Autowired`: es más claro y facilita las pruebas.

### 2. ¿Qué información debe enviar el cliente para registrar una novedad?

El cliente envía:

- `numeroGuia` (**obligatorio**): el envío al que pertenece la novedad.
- `descripcion` (**obligatoria**): qué ocurrió.
- `nombreTransportador`: quién reporta.
- `municipio`: dónde ocurrió.

El cliente **NO** envía:

- **`id`:** lo genera la base de datos.
- **`fechaRegistro`:** la asigna el sistema con la hora del servidor, para que nadie pueda inventar o alterar la fecha del reporte.
- **`estado`:** el sistema siempre lo deja en `PENDIENTE`. Si el cliente manda un estado válido, se ignora y queda en `PENDIENTE`; si manda uno que no existe (p. ej. `"CANCELADA"`), la API lo rechaza con 400 (ver Situación D).

Los valores del estado se envían tal como están en el enum, en mayúsculas (`PENDIENTE`, `EN_REVISION`, `SOLUCIONADA`); "Pendiente" en minúsculas responde 400.

La razón es la confianza: datos que controla el negocio los pone el servidor, no el cliente.

### 3. Ejemplo de cuerpo JSON para registrar una novedad

`POST /api/novedades`

```json
{
  "numeroGuia": "TCC-2026-004581",
  "nombreTransportador": "Carlos Restrepo",
  "municipio": "Bello",
  "descripcion": "Destinatario ausente. Se intentó la entrega dos veces en la dirección indicada."
}
```

Respuesta `201 Created`:

```json
{
  "id": 1,
  "numeroGuia": "TCC-2026-004581",
  "nombreTransportador": "Carlos Restrepo",
  "municipio": "Bello",
  "descripcion": "Destinatario ausente. Se intentó la entrega dos veces en la dirección indicada.",
  "fechaRegistro": "2026-12-01T13:29:58.326973",
  "estado": "PENDIENTE"
}
```

Para cambiar el estado: `PATCH /api/novedades/1/estado`

```json
{
  "estado": "EN_REVISION"
}
```

Este cuerpo se recibe en una clase pequeña, `CambioEstadoRequest`, que solo tiene el campo `estado`:

```java
package com.tcc.novedades.dto;

import com.tcc.novedades.model.EstadoNovedad;
import jakarta.validation.constraints.NotNull;

public class CambioEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoNovedad estado;

    public CambioEstadoRequest() {
    }

    public EstadoNovedad getEstado() {
        return estado;
    }

    public void setEstado(EstadoNovedad estado) {
        this.estado = estado;
    }
}
```

Nota: para mantener la solución sencilla, el registro recibe directamente la entidad `Novedad` con `@Valid @RequestBody`. En un proyecto más grande se usaría un **DTO de entrada**, para separar lo que el cliente puede enviar de lo que se guarda en la base de datos.

### Repository usado por los endpoints

```java
package com.tcc.novedades.repository;

import com.tcc.novedades.model.EstadoNovedad;
import com.tcc.novedades.model.Novedad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NovedadRepository extends JpaRepository<Novedad, Long> {

    List<Novedad> findByEstado(EstadoNovedad estado);
}
```

`JpaRepository` ya trae `save`, `findAll`, `findById` y `delete`. Solo se agrega `findByEstado`: Spring Data genera la consulta a partir del nombre del método.

### Código completo del controller

```java
package com.tcc.novedades.controller;

import com.tcc.novedades.dto.CambioEstadoRequest;
import com.tcc.novedades.model.EstadoNovedad;
import com.tcc.novedades.model.Novedad;
import com.tcc.novedades.service.NovedadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/novedades")
public class NovedadController {

    private final NovedadService novedadService;

    public NovedadController(NovedadService novedadService) {
        this.novedadService = novedadService;
    }

    @PostMapping
    public ResponseEntity<Novedad> registrar(@Valid @RequestBody Novedad novedad) {
        Novedad creada = novedadService.registrar(novedad);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping
    public ResponseEntity<List<Novedad>> listar() {
        return ResponseEntity.ok(novedadService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Novedad> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(novedadService.buscarPorId(id));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<Novedad>> buscarPorEstado(@PathVariable EstadoNovedad estado) {
        return ResponseEntity.ok(novedadService.buscarPorEstado(estado));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Novedad> actualizarEstado(@PathVariable Long id,
                                                    @Valid @RequestBody CambioEstadoRequest request) {
        return ResponseEntity.ok(novedadService.actualizarEstado(id, request.getEstado()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        novedadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

## Pregunta 5. Lógica de negocio y manejo de errores

### Principio general

Cada validación se hace en la capa que tiene la información para decidir:

- Validar **el formato de los datos recibidos** (¿llegó el campo? ¿el estado existe?) es trabajo de la entrada: el Controller con `@Valid` y la entidad con sus anotaciones.
- Validar **una regla del negocio** (¿se puede eliminar esta novedad?) es trabajo del **Service**, porque necesita consultar el estado actual en la base de datos.
- **Mostrar el error** al cliente es trabajo del `GlobalExceptionHandler`, para que todos los errores tengan el mismo formato.

Todos los errores responden con el mismo JSON:

```json
{
  "fecha": "2026-12-01T13:30:00.083662792",
  "status": 404,
  "error": "Not Found",
  "mensaje": "No existe una novedad con el id 999"
}
```

### Situación A. Registrar una novedad sin número de guía

1. **Capa:** la validación se declara en la **entidad** `Novedad` y se activa en el **Controller**. Falla antes de llegar al Service.
2. **Implementación:** en la entidad, `@NotBlank` sobre `numeroGuia`; en el controller, `@Valid` sobre el parámetro.

   ```java
   // En la entidad Novedad
   @NotBlank(message = "El número de guía es obligatorio")
   @Column(nullable = false)
   private String numeroGuia;

   // En el controller
   @PostMapping
   public ResponseEntity<Novedad> registrar(@Valid @RequestBody Novedad novedad) { ... }
   ```

   Si no cumple, Spring lanza `MethodArgumentNotValidException` y el `GlobalExceptionHandler` la convierte en respuesta. `@Column(nullable = false)` es una segunda defensa a nivel de base de datos.
3. **Código HTTP:** `400 Bad Request`, porque el error está en lo que envió el cliente.
4. **Mensaje al cliente:**

   ```json
   {
     "fecha": "2026-12-01T13:29:59.349455802",
     "status": 400,
     "error": "Bad Request",
     "mensaje": "El número de guía es obligatorio"
   }
   ```

   Esta misma validación aplica a la descripción ("La descripción de la novedad es obligatoria"). Si faltan ambos, los mensajes se unen en el campo `mensaje` (en cualquier orden).

### Situación B. Eliminar una novedad solucionada

1. **Capa:** el **Service** (`NovedadService`), porque es una regla de negocio que depende del estado guardado.
2. **Implementación:** el Service busca la novedad; si no existe lanza `RecursoNoEncontradoException`, y si su estado es `SOLUCIONADA` lanza `ReglaNegocioException`.

   ```java
   public void eliminar(Long id) {
       Novedad novedad = buscarPorId(id);
       if (novedad.getEstado() == EstadoNovedad.SOLUCIONADA) {
           throw new ReglaNegocioException(
                   "No se puede eliminar una novedad que ya está solucionada");
       }
       novedadRepository.delete(novedad);
   }
   ```
3. **Código HTTP:** `409 Conflict`. La solicitud está bien escrita, pero choca con el estado actual del recurso (la novedad ya está solucionada).
4. **Mensaje al cliente:**

   ```json
   {
     "fecha": "2026-12-01T13:29:59.839603229",
     "status": 409,
     "error": "Conflict",
     "mensaje": "No se puede eliminar una novedad que ya está solucionada"
   }
   ```

### Situación C. Actualizar una novedad con un id que no existe

1. **Capa:** el **Service**, que es quien consulta la base de datos por medio del Repository.
2. **Implementación:** `actualizarEstado` primero llama a `buscarPorId`, que lanza la excepción si el `Optional` viene vacío.

   ```java
   public Novedad buscarPorId(Long id) {
       return novedadRepository.findById(id)
               .orElseThrow(() -> new RecursoNoEncontradoException(
                       "No existe una novedad con el id " + id));
   }

   public Novedad actualizarEstado(Long id, EstadoNovedad nuevoEstado) {
       Novedad novedad = buscarPorId(id);
       novedad.setEstado(nuevoEstado);
       return novedadRepository.save(novedad);
   }
   ```

   Se busca antes de guardar a propósito: si se llamara directo a `save` con un id inexistente, según la versión de Hibernate se crearía otra fila o saldría un error 500; en ningún caso el 404 que pide la regla.
3. **Código HTTP:** `404 Not Found`, porque el recurso pedido no existe.
4. **Mensaje al cliente** (para `PATCH /api/novedades/999/estado`):

   ```json
   {
     "fecha": "2026-12-01T13:29:59.688296197",
     "status": 404,
     "error": "Not Found",
     "mensaje": "No existe una novedad con el id 999"
   }
   ```

### Situación D. Registrar una novedad con el estado "Cancelada"

1. **Capa:** la **entrada de datos**, es decir, la deserialización del JSON en el Controller, y el **enum** `EstadoNovedad` como regla de fondo. El Service nunca llega a ver el valor inválido.
2. **Implementación:** como `estado` es un enum con solo tres valores, cuando Jackson intenta convertir `"CANCELADA"` no encuentra ese valor y lanza `HttpMessageNotReadableException`. El `GlobalExceptionHandler` la atrapa y devuelve el mensaje con los estados válidos.

   ```java
   @ExceptionHandler(HttpMessageNotReadableException.class)
   public ResponseEntity<Map<String, Object>> manejarJsonInvalido(HttpMessageNotReadableException ex) {
       String detalle = String.valueOf(ex.getMessage());
       if (detalle.contains(EstadoNovedad.class.getName())) {
           return construirRespuesta(HttpStatus.BAD_REQUEST, MENSAJE_ESTADO);
       }
       return construirRespuesta(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido");
   }
   ```

   Lo mismo ocurre si el estado inválido viene en la URL (`GET /api/novedades/estado/CANCELADA`): se lanza `MethodArgumentTypeMismatchException` y se responde igual. Y aplica también al `PATCH` del estado.

   **Doble protección:** además, el método `registrar` del Service ignora el estado que mande el cliente y siempre pone `PENDIENTE`. Así, incluso un estado válido como `SOLUCIONADA` enviado en el registro no se respeta.
3. **Código HTTP:** `400 Bad Request`, porque el cliente envió un valor que no existe en el sistema.
4. **Mensaje al cliente:**

   ```json
   {
     "fecha": "2026-12-01T13:29:59.472710436",
     "status": 400,
     "error": "Bad Request",
     "mensaje": "Estado no permitido. Los estados válidos son: PENDIENTE, EN_REVISION, SOLUCIONADA"
   }
   ```

### Resumen de las situaciones

| Situación | Capa que valida | Mecanismo | Código HTTP |
|---|---|---|---|
| A. Sin número de guía | Entidad y Controller | `@NotBlank` y `@Valid` | 400 Bad Request |
| B. Eliminar solucionada | Service | `ReglaNegocioException` | 409 Conflict |
| C. Actualizar id inexistente | Service | `RecursoNoEncontradoException` | 404 Not Found |
| D. Estado "Cancelada" | Entrada JSON y enum | `HttpMessageNotReadableException` | 400 Bad Request |

### Código del `NovedadService`

```java
package com.tcc.novedades.service;

import com.tcc.novedades.exception.RecursoNoEncontradoException;
import com.tcc.novedades.exception.ReglaNegocioException;
import com.tcc.novedades.model.EstadoNovedad;
import com.tcc.novedades.model.Novedad;
import com.tcc.novedades.repository.NovedadRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NovedadService {

    private final NovedadRepository novedadRepository;

    public NovedadService(NovedadRepository novedadRepository) {
        this.novedadRepository = novedadRepository;
    }

    public Novedad registrar(Novedad novedad) {
        // El sistema decide estos datos, sin importar lo que mande el cliente
        novedad.setId(null);
        novedad.setEstado(EstadoNovedad.PENDIENTE);
        novedad.setFechaRegistro(LocalDateTime.now());
        return novedadRepository.save(novedad);
    }

    public List<Novedad> listar() {
        return novedadRepository.findAll();
    }

    public Novedad buscarPorId(Long id) {
        return novedadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una novedad con el id " + id));
    }

    public List<Novedad> buscarPorEstado(EstadoNovedad estado) {
        return novedadRepository.findByEstado(estado);
    }

    public Novedad actualizarEstado(Long id, EstadoNovedad nuevoEstado) {
        Novedad novedad = buscarPorId(id);
        novedad.setEstado(nuevoEstado);
        return novedadRepository.save(novedad);
    }

    public void eliminar(Long id) {
        Novedad novedad = buscarPorId(id);
        if (novedad.getEstado() == EstadoNovedad.SOLUCIONADA) {
            throw new ReglaNegocioException(
                    "No se puede eliminar una novedad que ya está solucionada");
        }
        novedadRepository.delete(novedad);
    }
}
```

En `registrar` también se pone `setId(null)`, para que un cliente no pueda sobrescribir una novedad existente enviando un `id` en el JSON.

### Excepciones propias

Las dos extienden `RuntimeException`, así no hay que declarar `throws` en cada método.

```java
package com.tcc.novedades.exception;

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
```

```java
package com.tcc.novedades.exception;

public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
```

### Código del `GlobalExceptionHandler`

```java
package com.tcc.novedades.exception;

import com.tcc.novedades.model.EstadoNovedad;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String MENSAJE_ESTADO =
            "Estado no permitido. Los estados válidos son: PENDIENTE, EN_REVISION, SOLUCIONADA";

    // Situación A: falta el número de guía o la descripción
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(". "));
        return construirRespuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    // Situación D: estado inválido dentro del JSON (por ejemplo "CANCELADA")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        String detalle = String.valueOf(ex.getMessage());
        if (detalle.contains(EstadoNovedad.class.getName())) {
            return construirRespuesta(HttpStatus.BAD_REQUEST, MENSAJE_ESTADO);
        }
        return construirRespuesta(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido");
    }

    // Estado inválido en la URL: /api/novedades/estado/CANCELADA
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> manejarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        if (EstadoNovedad.class.equals(ex.getRequiredType())) {
            return construirRespuesta(HttpStatus.BAD_REQUEST, MENSAJE_ESTADO);
        }
        return construirRespuesta(HttpStatus.BAD_REQUEST, "El parámetro '" + ex.getName() + "' no es válido");
    }

    // Situación C: la novedad no existe
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return construirRespuesta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // Situación B: se viola una regla de negocio
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, Object>> manejarReglaNegocio(ReglaNegocioException ex) {
        return construirRespuesta(HttpStatus.CONFLICT, ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> construirRespuesta(HttpStatus status, String mensaje) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("fecha", LocalDateTime.now());
        cuerpo.put("status", status.value());
        cuerpo.put("error", status.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        return ResponseEntity.status(status).body(cuerpo);
    }
}
```

`@RestControllerAdvice` hace que esta clase atienda las excepciones de todos los controladores, así el formato del error es siempre el mismo y los controllers no necesitan `try-catch`.

**Mejora posible:** impedir que una novedad `SOLUCIONADA` vuelva a otro estado (respondiendo 409), para que no se pueda saltar la regla de no eliminarla cambiándole primero el estado.

---

## Resumen de las reglas de negocio

| Regla de negocio del enunciado | Dónde se cumple |
|---|---|
| No se puede registrar una novedad sin número de guía. | Entidad `Novedad` (`@NotBlank`, `@Column(nullable = false)`) y `@Valid` en el Controller. Responde 400. |
| La descripción de la novedad es obligatoria. | Entidad `Novedad` (`@NotBlank`, `@Column(nullable = false, length = 500)`) y `@Valid` en el Controller. Responde 400. |
| Toda novedad nueva se registra con el estado pendiente. | `NovedadService.registrar` fuerza `PENDIENTE`, sin importar lo que envíe el cliente. |
| No se puede eliminar una novedad ya solucionada. | `NovedadService.eliminar` lanza `ReglaNegocioException`; el handler responde 409. |
| No se puede actualizar una novedad que no existe. | `NovedadService.actualizarEstado` usa `buscarPorId`, que lanza `RecursoNoEncontradoException`; el handler responde 404. |
| El sistema solo acepta los estados definidos por la empresa. | Enum `EstadoNovedad` con `@Enumerated(EnumType.STRING)`; los valores inválidos los atrapa el `GlobalExceptionHandler` con 400. |
