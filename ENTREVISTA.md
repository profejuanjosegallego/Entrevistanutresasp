Katherin Ortega Pertuz|Deyli Reinoso

### Pregunta 1. Comprensión del problema (0.5 puntos)

A partir del contexto empresarial presentado, responda:

1. ¿Qué problema busca solucionar la empresa?
La empresa busca centralizar la información debido a que se esta perdiendo. A partir de  los incidentes reportados a través de las lineas telefónicas y watsapp. Los incidentos reportados son: destinatarios ausentes, direcciones incorrectas, paquetes averiados, retraso en entregas, dificultades de acceso a determinadas ubicaciones y entregas rechazados por el destinatario; evidenciando falta de trazabilidad e informacion poco confiable.

2. ¿Qué es una API REST?

Una API REST un conjunto de reglas estructurado que permite que dos aplicaciones independientes se comuniquen entre si a través de internet usando el protocolo HTTP(POST, GET, PUT, DELETE)

3. ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?

Una API REST es una alternativa adecuada porque trabaja bajo una arquitectura por capas, en donde cada capa tiene su resposabilidad unica, es decir que trabaja descestralizada, además es escalable lo que permite un mantenimiento mas sencillo y la integracion de modulos o servicios.

lo primero que resuelve es que ofrece una base de datos central en donde van a llegar todos los datos, por lo tanto no van a estar unos por la linea telefónica y otro por whatsapp.

Lo segundo con ayuda de los endpoints se puede hacer seguimiento y revisar la trazabilidad

Lo tercero es que con el intercambio de informacion en formato JSON, un formato mas ligero, la informacion consume menos datos y la informacion se mueve de forma mas rápida y ágila

La cuarta es que al tener datos obligatorios en lugar de texto libre en whtasapp se úede hacer un filttrado de forma mas sencilla, ayudando a tomar mejor decisiones.

4. ¿Qué aplicaciones o sistemas podrían consumir esta API?
aplicaciones moviles, aplicaciones web, chatbot, aplicaciones de escritorio.

### Pregunta 2. Arquitectura por capas (1.0 punto)

Diseñe gráficamente la arquitectura por capas que utilizaría para desarrollar esta solución con Spring Boot.

Su diseño deberá incluir:

- Las capas y componentes necesarios.
- La responsabilidad de cada componente.
- La relación entre los diferentes componentes.
- La comunicación con la base de datos.
- El flujo de una solicitud desde el cliente hasta la base de datos y su posterior respuesta.
![alt text](image-1.png)
Capas a considerar: 
Models, Controller, Service y Repository

Cuando el transportador registra una nueva novedad: el cliente es ek transportador a través de la APP o de la web, la capa controlls recibe la petición, valida que el dato esté bien, si todo esta correcto llama a la capa de servicios(que es la de negocio), si no esta bien envia el mensaje de error. al aplicar regla de negocio pendiente y ya aplicada y todo sale bien, llama a repositorio y repositorio traduce la consulta java a un SQL, repositorios es el unico que se conecta con la BD, repositorio una vez transforma a SQL se comecta a la BD y se envia la respuesta en cascada hasta llegar al cliente.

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

«interface»                             «enumeration»
  Serializable                            EstadoNovedad
  (java.io)                             + PENDIENTE
       ▲                                + EN_REVISION
       │ implements                     + SOLUCIONADA
       │                                       ▲
       ├── «entity / @Table("novedades")»       │
       │    Novedad ───────────────────────────┘ (tiene estado)
       │    - id: Long                      (@Id @GeneratedValue)
       │    - numeroGuia: String            (@Column nullable=false)
       │    - nombreTransportador: String   (@Column nullable=false)
       │    - municipio: String             (@Column nullable=false)
       │    - descripcion: String           (@Column nullable=false)
       │    - fechaRegistro: LocalDateTime  (@Column updatable=false)
       │    - estado: EstadoNovedad         (@Enumerated EnumType.STRING)
       │    + Novedad()
       │    + Novedad(numeroGuia, nombreTransportador, municipio, descripcion)
       │    + getId(): Long                     + setId(Long): void
       │    + getNumeroGuia(): String           + setNumeroGuia(String): void
       │    + getNombreTransportador(): String  + setNombreTransportador(String): void
       │    + getMunicipio(): String            + setMunicipio(String): void
       │    + getDescripcion(): String          + setDescripcion(String): void
       │    + getFechaRegistro(): LocalDateTime + setFechaRegistro(LocalDateTime): void
       │    + getEstado(): EstadoNovedad        + setEstado(EstadoNovedad): void
       │
       ▼ (gestionada por)
 NovedadService (@Service)

  - novedadRepository: NovedadRepository
  + registrarNovedad(Novedad): Novedad
  + listarTodas(): List<Novedad>
  + buscarPorId(Long): Novedad
  + listarPorEstado(EstadoNovedad): List<Novedad>
  + actualizarEstado(Long, EstadoNovedad): Novedad
  + eliminarNovedad(Long): void

### Pregunta 4. Diseño de endpoints (1.5 puntos)

Diseñe los endpoints necesarios para satisfacer los requerimientos funcionales de la empresa.

Complete la siguiente tabla:

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
||---|---|---|
| Registrar una novedad |POST |/Api/v1/novedades |201 Created |
| Consultar todas las novedades |GET |Api/v1/novedades |200 OK |
| Consultar una novedad por identificador |GET |Api/v1/novedades/{id} |200 OK |
| Consultar novedades por estado |GET |Api/v1/novedades? estado={estado} |200 OK |
| Actualizar el estado de una novedad |PATCH |Api/v1/novedades {id}/estado |200 OK |
| Eliminar una novedad |DELETE |Api/v1/noveades /{id} |204 No Content |

Adicionalmente, responda:

1. ¿Qué anotaciones de Spring Boot utilizaría para implementar estos endpoints?
@RestController y RequestMapping("/Api/v1/novedades") a nivel de la clase para definir un controlador y la ruta base
@PostMappin, @GetMapping, @PatchMapping("/{id}/estados),@DeleteMapping("/{id}) esto para mapear cada verbo
@RequestBody y @Valid para deserializar y validar el JSON entrante.

@PathVariable para capturar el {id} desde la URL y @RequestParam(required = false) para capturar el filtro estado.
ResponseEntity<T> para controlar explícitamente los códigos de estado HTTP devueltos (201, 200, 204).

2. ¿Qué información debería enviar el cliente para registrar una novedad?
Debe enviar los datos operativos conocidos en el momento del incidente, numeroGuia, nombreTransportador, municipio y descripcion, los controladores generan id, fechaRegistro y estado

3. Escriba un ejemplo del cuerpo de una solicitud en formato JSON para registrar una novedad.

{
  "numeroGuia": "TCC98451203",
  "nombreTransportador": "Katherin Ortega Pertuz",
  "municipio": "Medellin",
  "descripcion": "Destinatario ausente en el domicilio tras dos intentos de contacto telefónico."
}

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
Situacion A: Capa controllers que realiza la validacion de la petición realizada por el transportador, como no existe la guia se le genera un codigo 4xx, ya que no existe y este es obligatorio 
Situacion B: Capa service y aplica la regla de negocio y la aperece que ya se soluciono la peticion
Sittuacion C: capa de service, aplica la regla de negocio se apoya en una consulta de Repository
Situación D: Capa controller, al mapear el campo hacia el Enum y en la lógica de service y esta en estado pendiente
2. ¿Cómo implementaría la validación?

Situacion A: @NotBlank(message = "El número de guía es obligatorio para registrar la novedad.")
private String numeroGuia;
Y en el controlador se recibe con @Valid @RequestBody NovedadRequestDTO dto

Situacion B: public void eliminarNovedad(Long id) {
    Novedad novedad = novedadRepository.findById(id)
        .orElseThrow(() -> new RecursoNoEncontradoException("Novedad no encontrada con ID: " + id));

    if (novedad.getEstado() == EstadoNovedad.SOLUCIONADA) {
        throw new ReglaNegocioException("No se puede eliminar una novedad que ya se encuentra en estado SOLUCIONADA.");
    }

    novedadRepository.delete(novedad);
}

Situacion C: public Novedad actualizarEstado(Long id, EstadoNovedad nuevoEstado) {
    Novedad novedad = novedadRepository.findById(id)
        .orElseThrow(() -> new RecursoNoEncontradoException("No existe ninguna novedad registrada con el ID: " + id));

    novedad.setEstado(nuevoEstado);
    return novedadRepository.save(novedad);
}

Situacion D:@ExceptionHandler(HttpMessageNotReadableException.class)
public ResponseEntity> manejarEnumInvalido(HttpMessageNotReadableException ex) {
    return ResponseEntity.badRequest().body(Map.of(
        "status", 400,
        "error", "Valor de estado no permitido",
        "mensaje", "El estado enviado no es válido. Los estados permitidos son: PENDIENTE, EN_REVISION, SOLUCIONADA."
    ));
}

3. ¿Qué código de estado HTTP debería retornar la API?
Situacion A: 400 Bad Request.
situacion B: 409 Conflict
Situacion C: 404 Not Found
Situacion D: 400 Bad Request

4. ¿Qué mensaje debería recibir el cliente?
situacion A:"El número de guía es obligatorio para registrar la novedad."
situacion B: "No se puede eliminar una novedad que ya se encuentra en estado SOLUCIONADA."
Situacion C: "No existe ninguna novedad registrada con el ID: 999"
Situacion D: "El estado enviado no es válido. Los estados permitidos son: PENDIENTE, EN_REVISION, SOLUCIONADA."






---