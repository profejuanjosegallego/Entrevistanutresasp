
# Evaluación de Backend – API REST con Spring Boot

## Diseño de soluciones y arquitectura por capas

| Información | Descripción |
|---|---|
| Modalidad | Equipos 3 personas |
| Duración | 60 minutos |
| Calificación máxima | 5.0 |
| Tecnología | Java – Spring Boot |
| Tipo de evaluación | Escrita, conceptual y aplicada |

## 1. Objetivo de la evaluación

Evaluar la capacidad del estudiante para interpretar una necesidad empresarial y proponer una solución tecnológica mediante el diseño de una API REST, aplicando los conceptos fundamentales de Spring Boot, arquitectura por capas, modelado de información, métodos HTTP y lógica de negocio.

## 2. Contexto empresarial

### TCC – Sistema de gestión de novedades logísticas

TCC es una empresa colombiana de transporte y logística con origen en Medellín.

Para efectos de esta evaluación, se plantea un escenario empresarial hipotético en el cual la compañía requiere implementar una solución tecnológica que permita registrar y gestionar las novedades presentadas durante la entrega de paquetes en el Valle de Aburrá.

Actualmente, dentro del escenario planteado, los transportadores reportan diferentes situaciones mediante llamadas telefónicas y mensajes de WhatsApp, tales como:

- Destinatarios ausentes.
- Direcciones incorrectas.
- Paquetes averiados.
- Retrasos en las entregas.
- Dificultades de acceso a determinadas ubicaciones.
- Entregas rechazadas por los destinatarios.

Esta situación dificulta la centralización de la información, el seguimiento de los incidentes y la toma de decisiones por parte del equipo de operaciones.

La empresa ha decidido contratarlo como desarrollador backend para diseñar una API REST utilizando Java y Spring Boot.

## 3. Requerimientos funcionales

La solución deberá permitir:

1. Registrar una novedad asociada a un envío.
2. Consultar todas las novedades registradas.
3. Consultar una novedad mediante su identificador.
4. Consultar las novedades según su estado.
5. Actualizar el estado de una novedad.
6. Eliminar una novedad registrada por error.

### Información de una novedad

Cada novedad deberá almacenar como mínimo:

- Identificador único.
- Número de guía del envío.
- Nombre del transportador.
- Municipio.
- Descripción de la novedad.
- Fecha de registro.
- Estado de la novedad.

Los estados permitidos son:

- Pendiente.
- En revisión.
- Solucionada.

## 4. Reglas de negocio

La empresa establece las siguientes condiciones para el funcionamiento del sistema:

- No se puede registrar una novedad sin número de guía.
- La descripción de la novedad es obligatoria.
- Toda novedad nueva debe registrarse inicialmente con el estado pendiente.
- No se puede eliminar una novedad que ya se encuentre solucionada.
- No se puede actualizar una novedad que no exista en el sistema.
- El sistema únicamente debe aceptar los estados definidos por la empresa.

---

## 5. Actividades de evaluación

### Pregunta 1. Comprensión del problema (0.5 puntos)

A partir del contexto empresarial presentado, responda:

1. ¿Qué problema busca solucionar la empresa?
2. ¿Qué es una API REST?
3. ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?
4. ¿Qué aplicaciones o sistemas podrían consumir esta API?

Justifique sus respuestas utilizando sus propias palabras.

### Pregunta 2. Arquitectura por capas (1.0 punto)

Diseñe gráficamente la arquitectura por capas que utilizaría para desarrollar esta solución con Spring Boot.

Su diseño deberá incluir:

- Las capas y componentes necesarios.
- La responsabilidad de cada componente.
- La relación entre los diferentes componentes.
- La comunicación con la base de datos.
- El flujo de una solicitud desde el cliente hasta la base de datos y su posterior respuesta.

Adicionalmente, explique qué ocurriría dentro de la arquitectura cuando un transportador registra una nueva novedad.

No es suficiente mencionar los nombres de las capas. Debe explicar su propósito dentro de la solución empresarial.

### Pregunta 3. Modelado de la información (1.0 punto)

Diseñe la clase Java que representará una novedad logística dentro del sistema.

Escriba el código correspondiente considerando:

- Nombre de la clase.
- Atributos.
- Tipos de datos.
- Encapsulamiento.
- Identificador único.
- Anotaciones necesarias para la persistencia de la información.
- Representación de los estados permitidos.

Justifique la selección de los tipos de datos utilizados.

### Pregunta 4. Diseño de endpoints (1.5 puntos)

Diseñe los endpoints necesarios para satisfacer los requerimientos funcionales de la empresa.

Complete la siguiente tabla:

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad | | | |
| Consultar todas las novedades | | | |
| Consultar una novedad por identificador | | | |
| Consultar novedades por estado | | | |
| Actualizar el estado de una novedad | | | |
| Eliminar una novedad | | | |

Adicionalmente, responda:

1. ¿Qué anotaciones de Spring Boot utilizaría para implementar estos endpoints?
2. ¿Qué información debería enviar el cliente para registrar una novedad?
3. Escriba un ejemplo del cuerpo de una solicitud en formato JSON para registrar una novedad.

### Pregunta 5. Lógica de negocio y manejo de errores (1.0 punto)

Analice las siguientes situaciones:

#### Situación A

Un transportador intenta registrar una novedad sin proporcionar el número de guía.

#### Situación B

Un usuario intenta eliminar una novedad cuyo estado es solucionada.

#### Situación C

Un usuario intenta actualizar una novedad con un identificador que no existe.

#### Situación D

Un usuario intenta registrar una novedad con el estado "Cancelada", el cual no está permitido por la empresa.

Para cada situación, explique:

1. ¿En qué capa o componente debería realizarse la validación?
2. ¿Cómo implementaría la validación?
3. ¿Qué código de estado HTTP debería retornar la API?
4. ¿Qué mensaje debería recibir el cliente?

Puede utilizar código Java, pseudocódigo o una explicación técnica para representar su solución.

---

## 6. Criterios de evaluación

| Criterio | Valor |
|---|---:|
| Comprensión de la necesidad empresarial y del concepto de API REST | 0.5 |
| Diseño y comprensión de la arquitectura por capas | 1.0 |
| Modelado de la información | 1.0 |
| Diseño de endpoints y utilización del protocolo HTTP | 1.5 |
| Lógica de negocio y manejo de errores | 1.0 |
| **Total** | **5.0** |

## 7. Consideraciones generales

- La evaluación debe desarrollarse de manera individual.
- Todas las respuestas deben estar debidamente justificadas.
- Se evaluará la coherencia entre la necesidad empresarial y la solución propuesta.
- Se valorará el uso adecuado del lenguaje técnico.
- Los diagramas deben ser claros y representar correctamente las responsabilidades de cada componente.
- No se requiere implementar un proyecto completo de Spring Boot.
- Se evaluará la capacidad de diseñar, argumentar y proponer soluciones, no únicamente la memorización de código.

---

> El propósito de un desarrollador de software no es simplemente escribir código, sino comprender problemas y diseñar soluciones tecnológicas capaces de resolverlos.

---

# Respuestas a la evaluación

## Pregunta 1. Comprensión del problema

1. **¿Qué problema busca solucionar la empresa?**

   TCC necesita centralizar y organizar las novedades logísticas que ocurren durante la entrega de paquetes. Actualmente, la información se recibe por llamadas y mensajes de WhatsApp, lo que dificulta su seguimiento, actualización y posterior análisis.

2. **¿Qué es una API REST?**

   Una API REST es una interfaz que permite que diferentes aplicaciones se comuniquen mediante el protocolo HTTP. Organiza la información como recursos y utiliza métodos HTTP como POST, GET, PATCH y DELETE, normalmente intercambiando datos en formato JSON.

3. **¿Por qué una API REST sería adecuada?**

   Una API REST permitiría registrar las novedades desde una aplicación móvil o web y consultarlas desde los sistemas de operaciones. También facilita la integración con otros sistemas, evita que cada aplicación tenga su propio formato de información y separa claramente la interfaz de usuario del procesamiento backend.

4. **¿Qué aplicaciones o sistemas podrían consumir la API?**

   Podrían consumirla una aplicación móvil para transportadores, un portal web para operaciones, el sistema de seguimiento de envíos, un tablero de control para supervisores y una aplicación de atención al cliente. También podrían integrarse reportes, servicios de notificaciones o sistemas externos de auditoría.

## Pregunta 2. Arquitectura por capas

Diagrama de flujo del registro de una novedad:

![Flujo de registro de novedades logísticas](DIAGRAMA.svg)

### Responsabilidad de cada componente

- **Controller:** recibe las solicitudes HTTP, transforma el JSON en información de entrada y selecciona la respuesta HTTP adecuada.
- **DTO:** transporta únicamente los datos necesarios entre el cliente y el servidor.
- **Service:** contiene las reglas de negocio y coordina las operaciones de registro, consulta, actualización y eliminación.
- **Entity:** representa una novedad logística y se relaciona con la tabla correspondiente de la base de datos.
- **Repository:** ofrece métodos para consultar y modificar información mediante Spring Data JPA.
- **Exception Handler:** recibe las excepciones y las convierte en respuestas HTTP claras para el cliente.
- **Base de datos:** almacena de manera persistente las novedades y sus estados.

### Flujo cuando el transportador registra una novedad

1. El transportador completa los datos en la aplicación móvil y envía una solicitud POST.
2. El Controller recibe el cuerpo JSON y lo convierte en un DTO.
3. Las validaciones básicas verifican que existan los campos obligatorios y que los datos tengan el formato esperado.
4. El Service confirma que la guía y la descripción no estén vacías.
5. El Service asigna automáticamente el estado PENDIENTE, sin permitir que el cliente seleccione inicialmente otro estado.
6. El Repository solicita a JPA almacenar la entidad en la base de datos.
7. La base de datos genera el identificador y guarda el registro.
8. El Controller devuelve 201 Created, junto con la información creada.

## Pregunta 3. Modelado de la información

La clase se llamaría **NovedadLogistica** y tendría acceso privado a sus atributos, con métodos públicos getter y setter para cada uno. También se usarían anotaciones JPA para identificar la entidad, la llave primaria y los campos obligatorios de la base de datos.

La entidad debe contener:

| Atributo | Tipo de dato | Descripción |
|---|---|---|
| Identificador | Long | Llave primaria única generada por el sistema |
| Número de guía | String | Identifica el envío relacionado |
| Nombre del transportador | String | Persona que reporta la novedad |
| Municipio | String | Municipio donde se presenta la situación |
| Descripción | String | Detalle de la novedad logística |
| Fecha de registro | LocalDateTime | Fecha y hora en que se registra |
| Estado | Enumerado | Pendiente, En revisión o Solucionada |

Los estados permitidos serían PENDIENTE, EN_REVISION y SOLUCIONADA.

### Justificación de los tipos de datos

- **Long para el identificador:** permite usar un identificador único generado automáticamente por la base de datos.
- **String para el número de guía:** las guías pueden contener letras, guiones o ceros iniciales.
- **String para el nombre del transportador:** representa el nombre completo del transportador.
- **String para el municipio:** almacena el nombre del municipio donde ocurrió la novedad.
- **String para la descripción:** permite almacenar texto descriptivo.
- **LocalDateTime para la fecha:** representa correctamente fecha y hora sin convertirlas en texto.
- **Enum para el estado:** garantiza que solo existan los estados definidos por la empresa.
- **Anotación de persistencia por nombre:** guarda el nombre del estado en la base de datos para que sea legible y se eviten valores numéricos ambiguos.

## Pregunta 4. Diseño de endpoints

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad | POST | /api/novedades | 201 Created |
| Consultar todas las novedades | GET | /api/novedades | 200 OK |
| Consultar una novedad por identificador | GET | /api/novedades/{id} | 200 OK |
| Consultar novedades por estado | GET | /api/novedades?estado=PENDIENTE | 200 OK |
| Actualizar el estado de una novedad | PATCH | /api/novedades/{id}/estado | 200 OK |
| Eliminar una novedad | DELETE | /api/novedades/{id} | 204 No Content |

### Anotaciones utilizadas

- Se utiliza RestController para que la clase exponga una API REST y devuelva información en formato JSON.
- Se utiliza RequestMapping para definir la ruta base /api/novedades.
- Se utiliza PostMapping para implementar el registro.
- Se utiliza GetMapping para implementar las consultas.
- Se utiliza PatchMapping para actualizar parcialmente el estado.
- Se utiliza DeleteMapping para eliminar una novedad.
- Se utiliza RequestBody para recibir la información JSON enviada por el cliente.
- Se utiliza PathVariable para obtener el identificador incluido en la URL.
- Se utiliza RequestParam para obtener el estado solicitado como parámetro.

### Información necesaria para registrar una novedad

El cliente debe enviar el número de guía, el nombre del transportador, el municipio y la descripción. La aplicación debe asignar automáticamente el identificador, la fecha de registro y el estado PENDIENTE.

### Ejemplo del cuerpo JSON

El cuerpo de la solicitud contiene los siguientes datos: número de guía igual a GUIA-2026-004521, nombre del transportador Juan Pérez, municipio Medellín y descripción El destinatario estaba ausente.

## Pregunta 5. Lógica de negocio y manejo de errores

### Situación A: la novedad no tiene número de guía

- **Capa de validación:** DTO para la validación básica y Service para la regla de negocio.
- **Validación:** se verifica que numeroGuia no sea null, vacío o esté compuesto únicamente por espacios.
- **Código HTTP:** 400 Bad Request.
- **Mensaje:** El número de guía es obligatorio.

### Situación B: se intenta eliminar una novedad solucionada

- **Capa de validación:** Service, porque corresponde a una regla de negocio.
- **Validación:** se consulta la novedad por su identificador y se revisa si su estado es SOLUCIONADA. En ese caso, se rechaza la eliminación.
- **Código HTTP:** 409 Conflict.
- **Mensaje:** No se puede eliminar una novedad que ya fue solucionada.

### Situación C: se actualiza una novedad que no existe

- **Capa de validación:** Service y Repository.
- **Validación:** el Service busca la novedad por su identificador. Si el Repository no encuentra ningún registro, se genera una excepción de recurso no encontrado.
- **Código HTTP:** 404 Not Found.
- **Mensaje:** No existe una novedad con el identificador solicitado.

### Situación D: se registra una novedad con el estado Cancelada

- **Capa de validación:** DTO y Service.
- **Validación:** el estado recibido debe coincidir con PENDIENTE, EN_REVISION o SOLUCIONADA. También se debe impedir que el cliente defina un estado distinto durante el registro.
- **Código HTTP:** 400 Bad Request.
- **Mensaje:** El estado debe ser PENDIENTE, EN_REVISION o SOLUCIONADA.
> 
