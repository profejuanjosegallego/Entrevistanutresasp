
# Evaluación de Backend – API REST con Spring Boot
Daniel Acevedo Yepes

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
Busca disminuir la informalidad y falta de trazabilidad en el reporte de incidentes durante las entregas en el valle de Aburrá, y hacer seguimiento del estado de cada caso.

2. ¿Qué es una API REST?
Interfaz que comunica informacion en formato JSON a través del protocolo HTTP, utilizando rutas como URL para identificar los metodos estandár de pedir, guardar, modificar o borrar para realizar operaciones.

3. ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?
Hace que todos los reportes lleguen a un mismo lugar y con los mismos datos completos, funciona en tiempo real y contecta varios sistemas permitiendo que tanto celulares y computadores usen la misma informacion sin tener que construir un sistema distinto.

4. ¿Qué aplicaciones o sistemas podrían consumir esta API?

La aplicacion de los transportadores para que registren los inconvenientes apenas ocurran en la ruta, pagina web de opraciones de la oficina para que los cordinadores revisen los casos y busquen soluciones, la pagina de registro de clientes para mostrarle al comprador por que su paquete tuvo retraso, tableros de reportes y estadisticas para que los jefes vean en que municipios hay mas problemas de entrega.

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

 Respuesta =
 Diagrama de arquitectura por capas
![Arquitectura por capas Spring Boot](img/arquitectura-capas.jpeg)

 Flujo de registro de una nueva novedad
![Flujo de registro de novedad](img/flujo-registro.jpeg)

Capa Controlador (La recepción): Es la puerta de entrada. Recibe las peticiones que llegan desde afuera, revisa que no vengan campos vacíos y entrega la respuesta final al usuario.

Capa Servicio (El cerebro y las reglas): Aquí vive la lógica de la empresa. Se asegura de que se cumplan las normas de TCC (por ejemplo, impedir que se borre un caso ya resuelto).

Capa Repositorio (El archivador): Es el encargado de hablar directamente con la base de datos para guardar, buscar, actualizar o borrar registros sin que las otras capas se preocupen por cómo funciona la base de datos por dentro.

Base de datos: Es el almacenamiento central donde quedan guardadas todas las novedades para consultarlas en cualquier momento.

¿Qué pasa cuando un transportador registra una novedad?

El conductor llena los datos en su celular y presiona Enviar.El Controlador recibe esos datos y verifica que haya escrito el número de guía y la descripción.   El Servicio toma los datos y aplica las reglas de la empresa: le asigna automáticamente el estado Pendiente y registra la fecha y hora exacta de ese momento.   El Repositorio toma esa información ya lista y la guarda en la Base de datos.La base de datos le asigna un número único de identificación (ID) y el sistema le responde al celular del conductor confirmando que el reporte quedó guardado con éxito.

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

    @Column(nullable = false) 
    private String numeroGuia;

    @Column(nullable = false)
    private String nombreTransportador;

    @Column(nullable = false)
    private String municipio;

    @Column(nullable = false)
    private String descripcion;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING) 
    @Column(nullable = false)
    private EstadoNovedad estado;

    
    public Novedad() {
    }

    
    @PrePersist
    public void asignarValoresIniciales() {
        this.fechaRegistro = LocalDateTime.now();
        this.estado = EstadoNovedad.PENDIENTE;
    }

    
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

¿Por qué se eligieron estos tipos de datos?

Long (para el ID): Es un número entero de gran capacidad. Se usa para que el sistema pueda guardar millones de novedades a lo largo de los años sin quedarse sin números disponibles.

String (para guía, transportador, municipio y descripción): Representa texto. Aunque el número de guía tenga números, se guarda como texto porque no se van a hacer sumas ni restas con él, y además puede traer letras o ceros al inicio.

LocalDateTime (para la fecha): Permite guardar tanto el día como la hora y minuto exacto en que se reportó el incidente.

EstadoNovedad como Enum (lista fija): Al usar una lista cerrada, el programa bloquea automáticamente cualquier estado inventado que no sea PENDIENTE, EN_REVISION o SOLUCIONADA.



### Pregunta 4. Diseño de endpoints (1.5 puntos)

Diseñe los endpoints necesarios para satisfacer los requerimientos funcionales de la empresa.

Complete la siguiente tabla:

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad |POST |/api/novedades |201 Created |
| Consultar todas las novedades |GET |/api/novedades |200 OK |
| Consultar una novedad por identificador |GET |/api/novedades/{id} |200 OK |
| Consultar novedades por estado |GET |/api/novedades?estado=PENDIENTE |200 OK |
| Actualizar el estado de una novedad |PATCH |/api/novedades/{id}/estado |200 OK |
| Eliminar una novedad |DELETE |/api/novedades/{id} |204 No Content |

Adicionalmente, responda:

1. ¿Qué anotaciones de Spring Boot utilizaría para implementar estos endpoints?

¿Qué anotaciones de Spring Boot se usarían?

@RestController y @RequestMapping: Para decirle al programa que esa clase atenderá peticiones web bajo la ruta /api/novedades.

@PostMapping, @GetMapping, @PatchMapping y @DeleteMapping: Para diferenciar si el usuario quiere crear, consultar, actualizar o borrar información.

@RequestBody: Para recibir el paquete de datos (JSON) que envía el celular o la web.

@PathVariable y @RequestParam: Para leer el número de ID o el estado por el cual se quiere filtrar directamente desde la dirección web (URL).

2. ¿Qué información debería enviar el cliente para registrar una novedad?
¿Qué información debe enviar el cliente para registrar una novedad?
El cliente solo debe enviar los datos que conoce en el momento: el número de guía, el nombre del transportador, el municipio y la descripción del problema. No debe enviar el ID, ni la fecha, ni el estado, porque esos tres datos los genera y controla el sistema automáticamente por seguridad.

3. Escriba un ejemplo del cuerpo de una solicitud en formato JSON para registrar una novedad.
{
  "numeroGuia": "TCC-987654",
  "nombreTransportador": "Carlos Andrés Pérez",
  "municipio": "Envigado",
  "descripcion": "El destinatario no se encontraba en el domicilio y nadie atendió."
}

### Pregunta 4. Diseño de endpoints (1.5 puntos)

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad | `POST` | `/api/novedades` | `201 Created` |
| Consultar todas las novedades | `GET` | `/api/novedades` | `200 OK` |
| Consultar una novedad por identificador | `GET` | `/api/novedades/{id}` | `200 OK` |
| Consultar novedades por estado | `GET` | `/api/novedades?estado=PENDIENTE` | `200 OK` |
| Actualizar el estado de una novedad | `PATCH` | `/api/novedades/{id}/estado` | `200 OK` |
| Eliminar una novedad | `DELETE` | `/api/novedades/{id}` | `204 No Content` |

1. ¿Qué anotaciones de Spring Boot utilizaría para implementar estos endpoints?**
   * `@RestController` y `@RequestMapping("/api/novedades")`: Para indicar que la clase recibe peticiones web bajo esa ruta base.
   * `@PostMapping`, `@GetMapping`, `@PatchMapping` y `@DeleteMapping`: Para conectar cada operación HTTP (crear, consultar, actualizar o borrar) con su método correspondiente.
   * `@RequestBody`: Para recibir los datos en formato JSON que envía el cliente.
   * `@PathVariable` y `@RequestParam`: Para leer el identificador `{id}` o el filtro `?estado=PENDIENTE` directamente desde la URL.

2. ¿Qué información debería enviar el cliente para registrar una novedad?**
   El cliente solo debe enviar el **número de guía**, el **nombre del transportador**, el **municipio** y la **descripción del problema**. No debe enviar el ID, la fecha ni el estado, ya que esos datos los genera y controla el sistema automáticamente.

3. Ejemplo del cuerpo de una solicitud en formato JSON para registrar una novedad:**

```json
{
  "numeroGuia": "TCC-987654",
  "nombreTransportador": "Carlos Andrés Pérez",
  "municipio": "Envigado",
  "descripcion": "El destinatario no se encontraba en el domicilio y nadie atendió."
}
```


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

## Respuesta :

Situación A: Registrar una novedad sin número de guía
¿Dónde se valida? En la Capa Controlador, antes de dejar pasar los datos al resto del sistema.

¿Cómo se implementa? Se coloca una regla de obligatoriedad @NotBlank sobre el campo del número de guía. Si llega vacío o nulo, el sistema detiene la operación de inmediato.

Código HTTP: 400 Bad Request (Petición incorrecta).

Mensaje al cliente: "Error: El número de guía es obligatorio para poder registrar una novedad."

Situación B: Intentar eliminar una novedad que ya está "Solucionada"
¿Dónde se valida? En la Capa de Servicio, porque es una regla propia del negocio de TCC y requiere revisar cómo está guardado el registro en la base de datos.   
README.md

¿Cómo se implementa? Antes de borrar, el servicio busca la novedad por su ID y revisa su estado. Si estado == SOLUCIONADA, lanza un error y cancela el borrado.   
README.md

Código HTTP: 409 Conflict (Conflicto con el estado actual del registro) o 400 Bad Request.

Mensaje al cliente: "No se puede eliminar esta novedad porque ya se encuentra marcada como solucionada."

Situación C: Intentar actualizar una novedad con un ID que no existe
¿Dónde se valida? En la Capa de Servicio, consultando a la base de datos a través del Repositorio.

¿Cómo se implementa? Se busca el ID en la base de datos (buscarPorId(id)). Si la búsqueda devuelve vacío porque ese número no existe, se detiene el proceso y se avisa que no se encontró.   
README.md

Código HTTP: 404 Not Found (Recurso no encontrado).

Mensaje al cliente: "No se encontró ninguna novedad registrada con el identificador ingresado."

Situación D: Intentar registrar una novedad con el estado "Cancelada"
¿Dónde se valida? En la Capa Controlador (al recibir los datos) y reforzado en la Capa de Servicio.   
README.md

¿Cómo se implementa? Como el campo de estado está amarrado a la lista cerrada (Enum) que solo contiene PENDIENTE, EN_REVISION y SOLUCIONADA, al recibir la palabra "Cancelada" el sistema la rechaza automáticamente por no coincidir con las opciones válidas. Además, al crear una novedad nueva, el servicio siempre fuerza el estado PENDIENTE.   
README.md

Código HTTP: 400 Bad Request (Petición incorrecta).

Mensaje al cliente: "El estado 'Cancelada' no es válido. Los únicos estados permitidos son: PENDIENTE, EN_REVISION y SOLUCIONADA."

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
