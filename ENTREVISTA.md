# ENTREVISTA
## Nombres completos:
1.Verónica Ciro Naranjo
2.Santiago Ocampo Vargas
3.Deerly Jharik Hernandez Misas

### Pregunta 1. Comprensión del problema (0.5 puntos)
1. ¿Qué problema busca solucionar la empresa?
La problematica que la empresa presenta es que tiene la información dispersa y requiere centralizarla y organizarla en una base de datos para hacer consultas ordenadamente 

2. ¿Qué es una API REST?
Es un método para exponer servicios de una aplicación en internet mediante el protocolo HTTP, ideal para intercambiar datos de forma independiente al lenguaje o plataforma del cliente.

3. ¿Por qué una API REST sería una alternativa adecuada para solucionar esta necesidad?
Porque centraliza toda la informacion, los datos estan mas estructurados y hacen validaciones, se puede usar en diferentes sistemas, es estandar y facíl de integrar ya que usa HTTP y JSON y por ultimo es escalable y mantenible a largo plazo.

4. ¿Qué aplicaciones o sistemas podrían consumir esta API?
Las apliaciones que consumiria la API son:

-Una aplicación móvil
-Un panel web
-Un chat boot de whatsApp
-Herramientas de prueba como Postman

Estas son la aplicaciones que podria consumir el APi ya que estas se podran utilizar para que los usuarios registren, consulten y actualicen.

### Pregunta 2. Arquitectura por capas (1.0 punto)

![Arquitectura por capas - Spring Boot](arquitectura-capas-spring-boot.jpeg)

### Pregunta 3. Modelado de la información (1.0 punto)
public enum EstadoNovedad {
    PENDIENTE,
    EN_REVISION,
    SOLUCIONADA
}

import jakarta.persistence.*;
import java.time.LocalDateTime;
 
@Entity
@Table(name = "novedades")
public class Novedad {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(name = "numero_guia", nullable = false, length = 30)
    private String numeroGuia;
 
    @Column(name = "nombre_transportador", nullable = false, length = 100)
    private String nombreTransportador;
 
    @Column(nullable = false, length = 60)
    private String municipio;
 
    @Column(nullable = false, length = 500)
    private String descripcion;
 
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoNovedad estado;
 
    public Novedad() { }   // requerido por JPA
 
    public Novedad(String numeroGuia, String nombreTransportador,
                   String municipio, String descripcion) {
        this.numeroGuia = numeroGuia;
        this.nombreTransportador = nombreTransportador;
        this.municipio = municipio;
        this.descripcion = descripcion;
        this.fechaRegistro = LocalDateTime.now();
        this.estado = EstadoNovedad.PENDIENTE;
    }
 
    // Getters y setters (encapsulamiento: atributos privados)
    public Long getId() { return id; }
    public String getNumeroGuia() { return numeroGuia; }
    public void setNumeroGuia(String numeroGuia) { this.numeroGuia = numeroGuia; }
    public String getNombreTransportador() { return nombreTransportador; }
    public void setNombreTransportador(String n) { this.nombreTransportador = n; }
    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime f) { this.fechaRegistro = f; }
    public EstadoNovedad getEstado() { return estado; }
    public void setEstado(EstadoNovedad estado) { this.estado = estado; }
}

### JUSTIFICACIÓN
El atributo id (Long con @Id y @GeneratedValue) es el identificador autogenerado que soporta grandes volúmenes y admite null antes de guardarse; numeroGuia es String porque admite ceros a la izquierda o letras sin cálculos numéricos, al igual que los datos textuales nombreTransportador y municipio, mientras descripcion se limita a 500 caracteres para controlar la columna; fechaRegistro usa LocalDateTime para guardar fecha y hora exactas con updatable=false para evitar cambios, y estado emplea el Enum EstadoNovedad con EnumType.STRING para restringir valores válidos y evitar corrupción si cambia el orden.

### Pregunta 4. Diseño de endpoints (1.5 puntos)

| Operación | Método HTTP | Endpoint | Código HTTP exitoso |
| --- | --- | --- | --- |
| Registrar una novedad | `POST` | `/api/novedades` | `201 Created` |
| Consultar todas las novedades | `GET` | `/api/novedades` | `200 OK` |
| Consultar una novedad por identificador | `GET` | `/api/novedades/{id}` | `200 OK` |
| Consultar novedades por estado | `GET` | `/api/novedades?estado=PENDIENTE` | `200 OK` |
| Actualizar el estado de una novedad | `PATCH` | `/api/novedades/{id}/estado` | `200 OK` |
| Eliminar una novedad | `DELETE` | `/api/novedades/{id}` | `204 No Content` |

1. ¿Qué anotaciones de Spring Boot utilizaría para implementar estos endpoints?
•	@RestController y @RequestMapping("/api/novedades"): declaran la clase controladora y la ruta base.
•	@PostMapping, @GetMapping, @PatchMapping, @DeleteMapping: asocian cada método Java con un método HTTP.
•	@RequestBody: convierte el JSON de la petición en un objeto Java.
•	@PathVariable: toma el id de la URL. @RequestParam: toma el estado de la consulta (?estado=...).
•	@Valid y @NotBlank: activan y definen las validaciones de campos obligatorios.
•	@ResponseStatus o ResponseEntity: controlan el código HTTP de la respuesta.
•	@Service y @Repository: marcan las capas de lógica de negocio y acceso a datos; la dependencia entre capas se inyecta por constructor.
•	@Entity, @Id, @GeneratedValue, @Column, @Enumerated: persistencia de la entidad.
•	@RestControllerAdvice y @ExceptionHandler: manejo centralizado de errores.

2. ¿Qué información debería enviar el cliente para registrar una novedad?
El número de guía, el nombre del transportador, el municipio y la descripción de la novedad. El id, la fecha de registro y el estado no los envía el cliente: los asigna el servidor (identificador automático, fecha actual y estado Pendiente), para que nadie pueda saltarse las reglas de negocio.

3. Escriba un ejemplo del cuerpo de una solicitud en formato JSON para registrar una novedad.
{
  "numeroGuia": "TCC-2026-004581",
  "nombreTransportador": "Carlos Andrés Restrepo",
  "municipio": "Envigado",
  "descripcion": "Destinatario ausente. Se intentó la entrega dos veces."
}

### Pregunta 5. Lógica de negocio y manejo de errores (1.0 punto)

A. Registrar sin número de guía: La validación de entrada se realiza en las capas DTO + Controller (con el Service como segunda barrera) mediante @NotBlank en numeroGuia del DTO y @Valid en el Controller, devolviendo un estado 400 Bad Request con el mensaje "El número de guía es obligatorio."

B. Eliminar una novedad solucionada: Se valida como regla de negocio en la capa Service, donde se busca la novedad y, si su estado es SOLUCIONADA, se lanza ReglaNegocioException, respondiendo con 409 Conflict y el mensaje "No se puede eliminar una novedad que ya se encuentra solucionada."

C. Actualizar un ID inexistente: La validación ocurre en el Service al consultar el Repository mediante findById(id).orElseThrow(NovedadNoEncontradaException), lo que retorna un código 404 Not Found junto con el mensaje "No existe una novedad con el identificador 99."

D. Registrar con estado "Cancelada": Se controla desde el Modelo (enum) y la deserialización del JSON, atendido por el manejador de errores; al tipar el estado con el enum EstadoNovedad, cualquier valor fuera de este hace fallar la lectura del JSON y devuelve 400 Bad Request con el mensaje "Estado no permitido. Los estados válidos son: PENDIENTE, EN_REVISION, SOLUCIONADA."



