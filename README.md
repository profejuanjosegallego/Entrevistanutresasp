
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
##Respuesta: la empresa necesita centrar y concentrarse en el registro
y seguimiento de los problemas de entrega del valle de aburra reportar
incidentes por llamadas o whatsapp 

2. ¿Qué es una API REST?
##Respuesta: es una interfaz de programación de aplicaciones que siguiendo la arquitectura REST sobre HTTP estandar y tambien intercambia de datos normalmente en JSON

3. ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?
##Respuesta: permite separar la captura de los datos de campo del almacenamiento y la logica de negocio en el servidor  

4. ¿Qué aplicaciones o sistemas podrían consumir esta API?
##Respuesta: sistemas internos:para cruzar contratiempos con el estado del envio 
panel web: para consultar novedades por estado (Pendiente, En revisión, Solucionada), asignar seguimiento y actualizar estados
aplicacion movil: para registrar novedades desde ruta (dirección incorrecta, destinatario ausente, paquete averiado) de forma correcta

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
## Justificacion Long para id: Soporta un volumen amplio de registros históricos de novedades sin desbordarse rápido como un Integer, y combina bien con @GeneratedValue(strategy = GenerationType.IDENTITY) para autoincremento en base de datos.

## String para numeroGuia, nombreTransportador, municipio y descripcion: Las guías logísticas suelen combinar letras y números (y ceros a la izquierda), mientras que nombres, municipios del Valle de Aburrá y descripciones de incidentes son texto.

## LocalDateTime para fechaRegistro: Captura fecha y hora exacta del reporte sin depender de formato de cadena, facilitando ordenamientos y auditorías operativas.

## EstadoNovedad (enum) con @Enumerated(EnumType.STRING): Limita en tiempo de compilación los estados a PENDIENTE, EN_REVISION y SOLUCIONADA. Guardar el nombre como texto (STRING) en la base de datos es más legible y seguro ante reordenamientos del enum que guardar un índice numérico (ORDINAL).

## Encapsulamiento: Los atributos son private y se exponen mediante getters y setters controlados, protegiendo el estado interno del objeto.

### Pregunta 4. Diseño de endpoints (1.5 puntos)

Diseñe los endpoints necesarios para satisfacer los requerimientos funcionales de la empresa.

Complete la siguiente tabla:

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad |post  | /api/novedades| 201 Created|
| Consultar todas las novedades | GET| /api/novedades|200 OK |
| Consultar una novedad por identificador |GET |/api/novedades/{id} |200 OK |
| Consultar novedades por estado |GET |/api/novedades?estado=PENDIENTE |200 OK |
| Actualizar el estado de una novedad |PATCH | /api/novedades/{id}/estado|200 OK |
| Eliminar una novedad | DELETE|/api/novedades/{id} | 204 No Content|

Adicionalmente, responda:

1. ¿Qué anotaciones de Spring Boot utilizaría para implementar estos endpoints?
2. ¿Qué información debería enviar el cliente para registrar una novedad?
3. Escriba un ejemplo del cuerpo de una solicitud en formato JSON para registrar una novedad.
## Respuesta 1: RestController y @RequestMapping("/api/novedades") en la clase controladora para exponer los endpoints REST y serializar las respuestas a JSON automáticamente.

@PostMapping para registrar una nueva novedad (POST /api/novedades).

@GetMapping para consultar todas las novedades, consultar una por {id} o filtrar por estado.

@PatchMapping("/{id}/estado") para actualizar únicamente el estado de una novedad existente.

@DeleteMapping("/{id}") para eliminar una novedad por su identificador.

@PathVariable para capturar {id} desde la URL al consultar, actualizar o eliminar.

@RequestParam para capturar el parámetro estado (por ejemplo, PENDIENTE, EN_REVISION o SOLUCIONADA) al filtrar novedades.

@RequestBody y @Valid para recibir y validar el cuerpo JSON de la petición.

## Respuesta 2: El cliente debe enviar numeroGuia, nombreTransportador, municipio y descripcion. Por regla de negocio, el estado inicial de toda novedad nueva debe asignarse como PENDIENTE (en el servidor o capa de servicio), el id lo genera el sistema de forma automática y la fechaRegistro puede registrarse en el servidor al crear el registro (o enviarse si el cliente la captura).

## Respuesta 3: 
{
  "numeroGuia": "TCC-2026-008492",
  "nombreTransportador": "Carlos Mendoza",
  "municipio": "Medellín",
  "descripcion": "Destinatario ausente en el primer intento de entrega en portería."
}

### Pregunta 5. Lógica de negocio y manejo de errores (1.0 punto)

Analice las siguientes situaciones:

#### Situación A

Un transportador intenta registrar una novedad sin proporcionar el número de guía.
## Respuesta: Registrar una novedad sin proporcionar el número de guía
## 1 Capa o componente: La validación inicial de formato y presencia de datos se realiza en la capa de presentación (Controlador) mediante Bean Validation (@Valid), y se refuerza como regla obligatoria en la capa de negocio (Servicio), centralizando la captura del error en un manejador global (@RestControllerAdvice).

## 2 Cómo implementaría la validación: Se define el campo del número de guía como obligatorio (no nulo ni vacío/en blanco) en el objeto de entrada y se comprueba en la lógica del servicio antes de construir o guardar la entidad Novedad. Si el valor es nulo o está en blanco, se lanza una excepción de validación/datos inválidos que es interceptada por el manejador global para construir una respuesta de error estructurada.

## 3 Código HTTP: 400 Bad Request.

## 4 Mensaje al cliente: "El número de guía es obligatorio para registrar una novedad."

#### Situación B

Un usuario intenta eliminar una novedad cuyo estado es solucionada.
## Respuesta :Intentar eliminar una novedad cuyo estado es solucionada
## 1 Capa o componente: La validación debe realizarse en la capa de negocio (Servicio), ya que exige consultar el estado actual del registro en la base de datos y aplicar una regla operativa definida por TCC.

## 2 Cómo implementaría la validación: El servicio consulta la novedad por su identificador mediante el repositorio; si existe, evalúa su estado actual. Cuando el estado es SOLUCIONADA, impide la eliminación lanzando una excepción de regla de negocio/conflicto (capturada por @RestControllerAdvice) en lugar de ejecutar la operación de borrado en persistencia.

## 3 Código HTTP: 409 Conflict (o 422 Unprocessable Entity / 400 Bad Request, siendo 409 Conflict el más representativo del conflicto con el estado actual del recurso).

## 4Mensaje al cliente: "No es posible eliminar una novedad que ya se encuentra solucionada."

#### Situación C

Un usuario intenta actualizar una novedad con un identificador que no existe.
## Respuesta :Intentar actualizar una novedad con un identificador que no existe
## 1 Capa o componente: La validación se ejecuta en la capa de negocio (Servicio) apoyándose en la capa de persistencia (Repositorio) para verificar la existencia del registro, transformando el resultado en una respuesta de error a través de @RestControllerAdvice.

## 2 Cómo implementaría la validación: Al solicitar la actualización del estado de una novedad por su id, el servicio busca el registro en el repositorio. Si no se encuentra ningún registro con ese identificador, se lanza una excepción de recurso no encontrado antes de intentar modificar o guardar cambios, evitando errores no controlados o inserciones indebidas.

## 3 Código HTTP: 404 Not Found.

## 4 Mensaje al cliente: "No existe una novedad registrada con el identificador proporcionado."

#### Situación D

Un usuario intenta registrar una novedad con el estado "Cancelada", el cual no está permitido por la empresa.
## Respuesta : Intentar registrar una novedad con el estado "Cancelada"
## 1 Capa o componente: La validación ocurre durante la deserialización/recepción en el Controlador y en la capa de negocio (Servicio) al contrastar el valor recibido frente al conjunto cerrado de estados permitidos (PENDIENTE, EN_REVISION, SOLUCIONADA), además de garantizar la regla de estado inicial al crear el registro.

## 2 Cómo implementaría la validación: Al mapear o evaluar el estado enviado en la solicitud contra el enum de estados permitidos de la empresa, si el valor no coincide con ninguno de los estados válidos (como ocurre con "Cancelada"), se rechaza la petición lanzando una excepción de estado inválido manejada por @RestControllerAdvice. Asimismo, en el flujo de creación de una nueva novedad, el servicio asigna internamente el estado inicial PENDIENTE conforme a la regla de negocio.

## 3 Código HTTP: 400 Bad Request.

## 4 Mensaje al cliente: "Estado no permitido. Los estados válidos definidos por la empresa son: Pendiente, En revisión y Solucionada."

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
> 
