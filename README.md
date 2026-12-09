Integrantes = Andres Velez Hurtado  y Jorge Alexander Chaves Rivero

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
R/= Que no tienen una forma eficiente para administrar las novedades y los registros que transcurren en las entregas de los paquetes en el valle de aburra
2. ¿Qué es una API REST?
R/= Es la que hace el crud mediante el controlador ya que este consulta y devuelve
3. ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?
R/= Porque es una manera mas eficiente para administrar y registrar las novedades durante las entregas, ya que los transportadores solamente notificaban las novedades mediante llamadas telefonicas y mensajes de whatsapp
4. ¿Qué aplicaciones o sistemas podrían consumir esta API?
R/= POSTMAN, INSOMNIA Y THUNDER CLIENT.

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

R/= Dentro del src/main/java/com/TCC creo las siguientes capas con su respectivo componente: 
helpers: Crearia yo el enum estado, serviria para listar: PENDIENTE, EN_REVISION, SOLUCIONADO. para tener un control de el estado de la novedad
models: creo el componente novedad. Este define la estructura de los datos del negocio. 
repositories: creamos el INovedadRepositorio en el cual se  hacen las consultas de sql a java mediante el JpaRepository, ya que este traduce el sql a java y hacemos consultas por listas, opcionales y boolean segun lo que se necesite consultar.
service: creamos NovedadServicio. Lo creo para implementar el repositorio a las reglas de negocio, ya sea buscar por id, modificar, eliminar y  guardar. Luego mediante una excpecion en caso de que nos e ejecute la consulta, esta se mostrara.
validations: Se crea NovedadValidacion para implementar la validacion de los  campos que se tienen que llenar, es decir, que si cumplan con lo que se le pide, en caso de que no, habra una excepcion.
controllers: Se crea NovedadControlador, para que permita hacer las operaciones de la API REST, ya que este hace el CRUD basico de poner, traer, modificar, eliminar y devolver el resultado segun lo que se haga.
configurations: Creo el CorsConfigurations para permitir o bloquear peticiones que HTTP provenientes de dominios distintos al servidor

Para yo poder utilizar el repositorio, necesito el modelo para saber que consultas con base a las propiedades de dicho modelo hago en el repositorio.

para yo poder utilizar el servicio, necesito el repositorio para implementar esas consultas a las reglas de negocio, Y adicional al servicio se debe crear un componente validacion que para yo utilizar este, debe de estar tambien el repositorio, ya que este valida los campos que se deben llenar en el formato. El servicio tambien depende de las validaciones ya que este para guardar necesito validar  que el usuario llene los campos correctamente, para buscar, modificar o eliminar lo mismo, siempre y cuando mande lo que es, ya si en caso de que no cumpla con lo establecido se le mostraran las excepciones.

para yo utilizar el controlador, necesito del serivicio  ya que este para devolver en la API REST, necesita ir al servicio a que el valide si este esta o no esta, si guarda o no guarda, si si esta modificando lo que solamente puede el usuario modificar, y si si esta eliminando correctamente el id de ese usuario.

Al yo utilizar la configuracion este controla la informacion HTTP que pasa 


el servicio y el repositorio tienen comunicacion directa con la BD mediante el modelo utilizado

La petición HTTP llega al controlador y, según la operación solicitada, este delega al servicio. El servicio aplica las reglas de negocio y llama al repositorio, que se comunica con la base de datos para consultar o guardar el registro y devuelve el resultado al servicio. Luego el servicio retorna el dato al controlador, y el controlador lo envía al cliente en formato JSON junto con su código HTTP.

Sigue el mismo flujo: llega la petición HTTP al controlador, este delega al servicio y el servicio valida los datos obligatorios y asigna el estado inicial Pendiente. Luego el servicio llama al repositorio, que guarda el nuevo registro en la base de datos mediante una operación de inserción (SQL INSERT), y devuelve el resultado hacia el servicio y el controlador para responder al transportador.



### Pregunta 3. Modelado de la información (1.0 punto)

Diseñe la clase Java que representará una novedad logística dentro del sistema.

Escriba el código correspondiente considerando:

- Nombre de la clase = Novedad.java
- Atributos 
- Tipos de datos.
- Encapsulamiento.
- Identificador único.
- Anotaciones necesarias para la persistencia de la información.
- Representación de los estados permitidos.

Justifique la selección de los tipos de datos utilizados.
  @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id; = Porque se desea que se autogenere el id.

    @Column(name = "numero_guia", nullable = false, length = 50)
    private String numeroGuia; = porque no vamos a hacer operaciones con este.

    @Column(name = "nombre_transportador", nullable = false, length = 100)
    private String nombreTransportador; = Porque es una caracter y no necesitamos numeros si no palabras que contextualizen lo que se pide 

    @Column(name = "municipio", nullable = false, length = 80)
    private String municipio; = Porque es una caracter y no necesitamos numeros si no palabras que contextualizen lo que se pide 

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion; = Porque es una caracter y no necesitamos numeros si no palabras que contextualizen lo que se pide 

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro; = Se necesita la fecha actual y la hora actual del sistema para llevar el tiempo de las entregas

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoNovedad estado; = Es la lista de estados que se requiere

    public Novedad() {
    }

    // Getters y Setters (Encapsulamiento)
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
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

### Pregunta 4. Diseño de endpoints (1.5 puntos)

Diseñe los endpoints necesarios para satisfacer los requerimientos funcionales de la empresa.

Complete la siguiente tabla:

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
|---|---|---|---|
| Registrar una novedad |POST | /api/novedades | 201 Created|
| Consultar todas las novedades | GET | /api/novedades  |200 OK |
| Consultar una novedad por identificador |GET |/api/novedades/{id} |200 OK |
| Consultar novedades por estado |GET |/api/novedades/estado/{estado} |200 OK |
| Actualizar el estado de una novedad |PUT| /api/novedades/{id}/estado |200 OK |
| Eliminar una novedad | DELETE |/api/novedades/{id} |204 No Content |

Adicionalmente, responda:

1. ¿Qué anotaciones de Spring Boot utilizaría para implementar estos endpoints?

- @RestController: en NovedadControlador, indica que la clase expone endpoints REST y responde en JSON.
- @RequestMapping("/api/novedades")`: define la ruta base del controlador.
- @PostMapping: registrar una novedad.
- @GetMapping: consultar todas, por id (/{id}) y por estado (/estado/{estado}).
- @PutMapping("/{id}/estado"): actualizar el estado de una novedad.
- @DeleteMapping("/{id}"): eliminar una novedad.
- @RequestBody: convierte el JSON que envía el cliente en un objeto Java.
- @PathVariable: toma valores de la ruta, como el id y el estado.

2. ¿Qué información debería enviar el cliente para registrar una novedad?

El cliente envía: numeroGuia (obligatorio), nombreTransportador, municipio y
descripcion (obligatoria). No envía id, fechaRegistro ni estado, porque el
sistema los asigna solo: el id se genera como UUID, la fecha es la actual del
sistema y el estado inicial siempre es PENDIENTE, según las reglas de negocio.

3. Escriba un ejemplo del cuerpo de una solicitud en formato JSON para registrar una novedad.

{
  "numeroGuia": "TCC-2026-004521",
  "nombreTransportador": "Andres Velez Huurtado",
  "municipio": "Medellín",
  "descripcion": "Destinatario ausente. Se intentó la entrega dos veces sin éxito.",
  "fechaRegistro": "2026-12-01T19:40:00",
  "estado": "SOLUCIONADO"
}

### Pregunta 5. Lógica de negocio y manejo de errores (1.0 punto)

Analice las siguientes situaciones:

#### Situación A

1 - Un transportador intenta registrar una novedad sin proporcionar el número de guía.

1 R/= En la capa de novedadvalidacion, validariamos el campo de numeroGuia ya que este lo mando null.
2 R/= Hacemos una funcion en validacion que no retorne si no que haga mediante un condicioanal que reciba los parametros del String numeroGuia, y luego que este condicional haga de que en caso de que sea nulo el envio de este campo, se muestre una excepcion.
3 R/= Error 400
4 R/= Campo obligatorio, por favor llenar.

#### Situación B

Un usuario intenta eliminar una novedad cuyo estado es solucionada.

1 R/= En la capa de servicio (NovedadServicio), apoyada en NovedadValidacion, porque
"no se puede eliminar una novedad solucionada" es una regla de negocio.


 2 R/= El servicio recibe mediante una funcion con el parametro id y busca la novedad con el repositorio. Si no existe,
lanza una excepción. Si existe, revisa su estado: si es SOLUCIONADO, lanza una
excepción y no elimina nada. Solo si el estado es distinto, llama al
repositorio para eliminarla.

3 R/= 409 Conflict, porque la solicitud entra en conflicto con el estado actual de
la novedad.

4 R/= "No se puede eliminar una novedad que ya está solucionada."

#### Situación C

Un usuario intenta actualizar una novedad con un identificador que no existe.
1 R/= En NovedadServicio, ya que es una regla de negocio por que intenta modificar mediante un id que no existe
2 R/= Mediante un condicional que reciba el parametro UUID id que verifique si el id que llega existe o no, y luego en caso de que no exista, lanzar una excepcion que permita cortar el segundo camino que seria el que retorna el id.
3 R/= error 404 
4 R/= "El id no es encontrado en la BD"
 
#### Situación D

Un usuario intenta registrar una novedad con el estado "Cancelada", el cual no está permitido por la empresa.
1 R/= Entraria a la capa de NovedadValidacion ya que esta es una regla de formato.
2 R/= Mediante un condicional que reciba el parametro de Estado estado y  que diga este, que en caso de que sea un estado diferente a la lista que este tiene, lanzar una excepcion.
3 R/= error 400
4 R/= "Estado inválido"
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
