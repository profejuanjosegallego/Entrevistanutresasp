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
    C["Cliente: app movil, panel web, bot"]
    subgraph SB["Aplicacion Spring Boot"]
        CT["Controller: NovedadController"]
        EH["GlobalExceptionHandler"]
        S["Service: NovedadService"]
        R["Repository: NovedadRepository"]
        M["Entity o Modelo: Novedad y EstadoNovedad"]
    end
    JPA["Spring Data JPA e Hibernate"]
    DB[("Base de datos: PostgreSQL o MySQL en produccion, H2 en pruebas")]

    C -->|"1. Solicitud HTTP con JSON"| CT
    CT -->|"2. Llama a la logica"| S
    S -->|"3. Pide guardar o consultar"| R
    R -->|"4. Usa"| JPA
    JPA -->|"5. Consultas SQL"| DB
    DB -->|"6. Filas de la tabla"| JPA
    JPA -->|"7. Objetos Java"| R
    R -->|"8. Devuelve entidades"| S
    S -->|"9. Devuelve resultado"| CT
    CT -->|"10. Respuesta HTTP con JSON"| C

    M -.->|"Se usa en todas las capas"| S
    CT -.->|"Si hay error o validacion falla"| EH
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
| **Spring Data JPA / Hibernate** | Traduce entre objetos Java y tablas. Genera el SQL (`INSERT`, `SELECT`, `DELETE`) sin que lo escribamos a mano. | Lo configura Spring Boot automáticamente; Hibernate es la implementación de JPA. |
| **Base de datos** | Guarda la información de forma permanente en la tabla `novedades`. | PostgreSQL o MySQL en producción, H2 (en memoria) para pruebas. |

### Por qué separar en capas

- **Cada capa tiene un solo motivo para cambiar** (principio de responsabilidad única). Si TCC cambia una regla, se toca el Service; si cambia la base de datos, se toca la configuración y el Repository.
- **Las reglas están en un solo lugar.** Aunque haya varios clientes, todos pasan por el mismo Service.
- **Se puede probar cada parte por separado.**

### Flujo: un transportador registra una novedad

```mermaid
sequenceDiagram
    actor T as Transportador
    participant C as NovedadController
    participant V as Validacion Bean Validation
    participant S as NovedadService
    participant R as NovedadRepository
    participant DB as Base de datos
    participant EH as GlobalExceptionHandler

    T->>C: POST /api/novedades con JSON
    C->>V: Valida el objeto Novedad
    alt Falta el numero de guia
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
