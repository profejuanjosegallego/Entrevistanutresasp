# Solución Evaluación Backend – API REST con Spring Boot

## Pregunta 1. Comprensión del problema

### 1. ¿Qué problema busca solucionar la empresa?
Hoy en día, cuando a un transportador de TCC se le presenta un lío entregando un paquete en el Valle de Aburrá, que no estaba el destinatario, la dirección quedó mal, el paquete llegó golpeado, hay retrasos, cuesta entrar a una zona o el cliente no recibe, el reporte se manda por llamada o por WhatsApp. Eso hace que la información quede regada por todos lados, cuesta un montón hacerle seguimiento a cada caso y el equipo de operaciones termina reaccionando tarde. La idea con el sistema es juntar todo en un solo lugar y llevar un control claro de cada novedad.

### 2. ¿Qué es una API REST?
Es una forma de comunicar aplicaciones por medio del protocolo HTTP. Funciona trabajando sobre "recursos" (como las novedades de entrega) identificados con una URL, usando las operaciones estándar de HTTP (`GET` para consultar, `POST` para crear, `PATCH` o `PUT` para actualizar y `DELETE` para borrar), intercambiando datos normalmente en JSON y sin que el servidor tenga que guardar el estado de la sesión entre una petición y otra.

### 3. ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?
Porque centraliza los reportes en un único backend y separa la lógica del servidor de las pantallas o sistemas que usan los datos. Así, sin importar desde qué aplicación se reporte una novedad, todos hablan el mismo idioma (JSON y códigos HTTP), se pueden aplicar las mismas reglas antes de guardar algo y operaciones puede ver en tiempo real qué está pendiente o qué ya se resolvió.

### 4. ¿Qué aplicaciones o sistemas podrían consumir esta API?
- **La app móvil de los transportadores:** para registrar una novedad desde el celular ahí mismo en ruta cuando pase algo con la entrega.
- **Un panel web para el equipo de operaciones:** para revisar novedades pendientes, pasarlas a revisión, marcarlas como solucionadas o filtrar por estado.
- **El sistema interno de seguimiento o atención al cliente:** para consultar rápido qué novedades tiene asociada una guía cuando alguien pregunta por su envío.

## Pregunta 2. Arquitectura por capas

### Diagrama de arquitectura

```text
Cliente (App movil de transportadores / Panel web de operaciones)
   |
   |  Peticion HTTP y datos en JSON
   v
Controlador (NovedadController)
   |
   |  Llama a los metodos de negocio
   v
Servicio (NovedadService)
   |
   |  Usa operaciones de persistencia
   v
Repositorio (NovedadRepository)
   |
   |  Consultas via JPA y JDBC
   v
Base de datos relacional (Novedades en TCC)
```

### Capas, responsabilidades y relacion entre ellas

- **Capa de presentacion (NovedadController):** Recibe las peticiones HTTP que llegan desde las aplicaciones cliente, lee los datos enviados o los parametros de consulta, llama a `NovedadService` y devuelve la respuesta HTTP con su codigo de estado y cuerpo en JSON. No debe meter reglas de negocio pesadas ni hablar directo con la base de datos.
- **Capa de negocio (NovedadService):** Aqui viven las reglas de TCC. Verifica que vengan datos obligatorios como el numero de guia y la descripcion, asigna el estado inicial `PENDIENTE` al crear una novedad, valida si ya existe antes de actualizar, impide borrar novedades en estado `SOLUCIONADA` y controla los estados permitidos. Se apoya en `NovedadRepository` para leer o guardar informacion.
- **Capa de acceso a datos (NovedadRepository):** Es la interfaz que conecta el codigo Java con la base de datos usando Spring Data JPA. Se encarga de guardar, buscar por id, filtrar por estado o eliminar registros sin repetir SQL basico en cada metodo.
- **Base de datos:** Guarda de forma permanente todas las novedades de entrega y mantiene la consistencia de los datos registrados.

### Flujo general de una solicitud y respuesta

1. El cliente envia una peticion HTTP (por ejemplo, consultar novedades o actualizar un estado) hacia la ruta del controlador.
2. `NovedadController` recibe la peticion y delega el trabajo a `NovedadService`.
3. `NovedadService` aplica las validaciones y reglas de negocio correspondientes.
4. Si hace falta leer o modificar datos, `NovedadService` llama a `NovedadRepository`, que traduce la operacion a SQL mediante JPA/JDBC y se comunica con la base de datos.
5. La base de datos responde con el resultado, el dato vuelve por `NovedadRepository` y `NovedadService`, y finalmente `NovedadController` arma la respuesta con el codigo HTTP adecuado y el JSON para el cliente.

### Que pasa cuando un transportador registra una nueva novedad

Cuando un transportador reporta una novedad desde su aplicacion, la app manda una peticion `POST` con los datos del incidente (guia, transportador, municipio y descripcion). `NovedadController` recibe esa peticion y se la pasa a `NovedadService`. En el servicio se revisa que el numero de guia y la descripcion no vengan vacios, se pone la fecha de registro y se fija el estado inicial en `PENDIENTE` aunque el cliente mande otra cosa. Luego el servicio le pide a `NovedadRepository` que guarde la novedad; el repositorio envia la orden a la base de datos para insertar el registro y le asigna su identificador unico. Al final, el resultado sube hasta el controlador y el sistema responde al transportador confirmando que la novedad quedo creada.

## Pregunta 3. Modelado de la información

### Codigo en Java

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
import java.time.LocalDateTime;

enum EstadoNovedad {
    PENDIENTE,
    EN_REVISION,
    SOLUCIONADA
}

@Entity
@Table(name = "novedades")
public class Novedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_guia", nullable = false, length = 50)
    private String numeroGuia;

    @Column(name = "nombre_transportador", nullable = false, length = 120)
    private String nombreTransportador;

    @Column(name = "municipio", nullable = false, length = 80)
    private String municipio;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoNovedad estado;

    public Novedad() {
    }

    public Novedad(Long id, String numeroGuia, String nombreTransportador,
                   String municipio, String descripcion, LocalDateTime fechaRegistro,
                   EstadoNovedad estado) {
        this.id = id;
        this.numeroGuia = numeroGuia;
        this.nombreTransportador = nombreTransportador;
        this.municipio = municipio;
        this.descripcion = descripcion;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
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

### Justificacion de los tipos de datos y diseno

- **Identificador (`Long`):**
  - **Que hace:** Guarda el numero unico de cada novedad con `@Id` y `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
  - **Por que se eligio:** Soporta muchisimos registros sin quedarse corto y permite que el campo sea `null` antes de guardarse, dejando que la base de datos genere el consecutivo automaticamente.

- **Datos de texto (`String`):**
  - **Donde se usa:** En `numeroGuia`, `nombreTransportador`, `municipio` y `descripcion`.
  - **Por que se eligio:** Las guias suelen mezclar letras, guiones o ceros a la izquierda (si fueran `int` o `Long` se perderian los ceros), y los demas campos son textos de distinto largo.

- **Fecha de registro (`LocalDateTime`):**
  - **Donde se usa:** En `fechaRegistro`.
  - **Por que se eligio:** Permite guardar tanto la fecha como la hora exacta en que se reporta la novedad en el sistema.

- **Estados permitidos (`EstadoNovedad` como `enum`):**
  - **Que hace:** Limita los estados unicamente a `PENDIENTE`, `EN_REVISION` y `SOLUCIONADA`, guardado en la tabla con `@Enumerated(EnumType.STRING)`.
  - **Por que se eligio:** Evita que entren estados inventados desde el codigo y guarda el nombre real del estado en la base de datos en lugar de un numero que puede cambiar si se modifica el orden del enum.

- **Encapsulamiento y mapeo a base de datos:**
  - **Como se aplico:** Todos los atributos son `private` con sus constructores, getters y setters para controlar el acceso a los datos, y se usan `@Entity`, `@Table(name = "novedades")` y `@Column` para enlazar la clase con la tabla en base de datos.

## Pregunta 4. Diseño de endpoints

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad | POST | /novedades | 201 Created |
| Consultar todas las novedades | GET | /novedades | 200 OK |
| Consultar una novedad por identificador | GET | /novedades/{id} | 200 OK |
| Consultar novedades por estado | GET | /novedades?estado=PENDIENTE | 200 OK |
| Actualizar el estado de una novedad | PUT o PATCH | /novedades/{id} | 200 OK |
| Eliminar una novedad | DELETE | /novedades/{id} | 200 OK o 204 No Content |

### 1. Anotaciones de Spring Boot
- `@RestController`
- `@RequestMapping`
- `@PostMapping`, `@GetMapping`, `@PutMapping` / `@PatchMapping`, `@DeleteMapping`
- `@PathVariable`
- `@RequestParam`
- `@RequestBody`

### 2. Información que debe enviar el cliente para registrar una novedad
- Número de guía del envío.
- Nombre del transportador.
- Municipio.
- Descripción de la novedad.

### 3. Ejemplo del cuerpo de una solicitud en formato JSON para registrar una novedad

```json
{
  "numeroGuia": "123456789",
  "nombreTransportador": "Carlos Perez",
  "municipio": "Medellin",
  "descripcion": "Destinatario ausente"
}
```

## Pregunta 5. Lógica de negocio y manejo de errores

### Situación A: Registrar una novedad sin número de guía
1. **Capa o componente:** Capa de servicio (`NovedadService`), apoyada en la validación de entrada del controlador.
2. **Implementación:** Antes de guardar, se verifica que `numeroGuia` y `descripcion` no vengan nulos ni vacíos (cumpliendo ambas reglas de campos obligatorios al registrar). Si falta el número de guía, se detiene el registro lanzando una excepción de validación:
```java
if (novedad.getNumeroGuia() == null || novedad.getNumeroGuia().isBlank()) {
    throw new IllegalArgumentException("El número de guía es obligatorio para registrar la novedad.");
}
if (novedad.getDescripcion() == null || novedad.getDescripcion().isBlank()) {
    throw new IllegalArgumentException("La descripción de la novedad es obligatoria.");
}
```
3. **Código HTTP:** `400 Bad Request`
4. **Mensaje al cliente:** `"El número de guía es obligatorio para registrar la novedad."`

### Situación B: Eliminar una novedad en estado solucionada
1. **Capa o componente:** Capa de servicio (`NovedadService`), consultando el estado actual en base de datos a través de `NovedadRepository`.
2. **Implementación:** Se busca la novedad por su identificador y se revisa su estado; si es `SOLUCIONADA`, se bloquea el borrado lanzando una excepción por regla de negocio:
```java
Novedad novedad = novedadRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("No se encontró una novedad con el identificador indicado."));
if (novedad.getEstado() == EstadoNovedad.SOLUCIONADA) {
    throw new IllegalStateException("No se puede eliminar una novedad que ya se encuentra solucionada.");
}
novedadRepository.delete(novedad);
```
3. **Código HTTP:** `409 Conflict` (o `400 Bad Request`)
4. **Mensaje al cliente:** `"No se puede eliminar una novedad que ya se encuentra solucionada."`

### Situación C: Actualizar una novedad con un identificador que no existe
1. **Capa o componente:** Capa de servicio (`NovedadService`), usando `NovedadRepository`.
2. **Implementación:** Se consulta la novedad por `id`; al no existir en base de datos, se lanza una excepción de recurso no encontrado antes de intentar actualizar:
```java
Novedad novedad = novedadRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("No se encontró una novedad con el identificador indicado."));
```
3. **Código HTTP:** `404 Not Found`
4. **Mensaje al cliente:** `"No se encontró una novedad con el identificador indicado."`

### Situación D: Registrar una novedad con el estado "Cancelada"
1. **Capa o componente:** Capa de presentación (`NovedadController`) y capa de servicio (`NovedadService`).
2. **Implementación:** Como los únicos estados permitidos son `Pendiente`, `En revisión` y `Solucionada` (y el estado inicial al crear debe ser `Pendiente`), se rechaza `"Cancelada"` lanzando una excepción de validación:
```java
try {
    EstadoNovedad estadoValidado = EstadoNovedad.valueOf(estadoRecibido.toUpperCase());
    if (estadoValidado != EstadoNovedad.PENDIENTE) {
        throw new IllegalArgumentException("Toda novedad nueva debe registrarse con el estado PENDIENTE.");
    }
} catch (IllegalArgumentException ex) {
    throw new IllegalArgumentException("El estado enviado no es válido. Los estados permitidos son: Pendiente, En revisión y Solucionada.");
}
```
3. **Código HTTP:** `400 Bad Request`
4. **Mensaje al cliente:** `"El estado enviado no es válido. Los estados permitidos son: Pendiente, En revisión y Solucionada."`