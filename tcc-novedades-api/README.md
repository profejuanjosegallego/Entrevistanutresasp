# TCC – API REST de novedades logísticas

API REST con Java 17 y Spring Boot 3 para registrar y gestionar las novedades presentadas durante la entrega de paquetes en el Valle de Aburrá.

## Estructura del proyecto

```
novedades-tcc/
├── pom.xml
├── README.md
├── .gitignore
├── docs/
│   └── Evaluacion_Backend_TCC.docx        # respuestas de la evaluación
└── src/
    ├── main/
    │   ├── java/com/tcc/novedades/
    │   │   ├── NovedadesApplication.java  # clase principal
    │   │   ├── controller/
    │   │   │   └── NovedadController.java # endpoints REST
    │   │   ├── service/
    │   │   │   └── NovedadService.java    # reglas de negocio
    │   │   ├── repository/
    │   │   │   └── NovedadRepository.java # acceso a la base de datos
    │   │   ├── model/
    │   │   │   ├── Novedad.java           # entidad JPA
    │   │   │   └── EstadoNovedad.java     # enum de estados
    │   │   ├── dto/
    │   │   │   ├── NovedadRequest.java
    │   │   │   └── EstadoRequest.java
    │   │   └── exception/
    │   │       ├── NovedadNoEncontradaException.java
    │   │       ├── ReglaNegocioException.java
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       └── application.properties
    └── test/java/com/tcc/novedades/
        └── NovedadesApplicationTests.java
```

## Cómo ejecutarlo

Requisitos: JDK 17 o superior y Maven.

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080/api/novedades`.

En VS Code instala la extensión **Extension Pack for Java** (y opcionalmente **Spring Boot Extension Pack**), abre la carpeta `novedades-tcc` y ejecuta `NovedadesApplication`.

Por defecto usa una base de datos H2 en memoria (los datos se borran al detener la aplicación). Para usar MySQL, revisa los comentarios en `application.properties`.

## Endpoints

| Operación | Método | Endpoint | Código exitoso |
|---|---|---|---|
| Registrar una novedad | POST | `/api/novedades` | 201 |
| Consultar todas | GET | `/api/novedades` | 200 |
| Consultar por id | GET | `/api/novedades/{id}` | 200 |
| Consultar por estado | GET | `/api/novedades?estado=PENDIENTE` | 200 |
| Actualizar estado | PATCH | `/api/novedades/{id}/estado` | 200 |
| Eliminar | DELETE | `/api/novedades/{id}` | 204 |

Estados válidos: `PENDIENTE`, `EN_REVISION`, `SOLUCIONADA`.

### Ejemplo: registrar una novedad

```json
{
  "numeroGuia": "TCC123456789",
  "nombreTransportador": "Carlos Ramírez",
  "municipio": "Envigado",
  "descripcion": "El destinatario no se encontraba en la dirección de entrega."
}
```

### Ejemplo: actualizar el estado

```json
{
  "estado": "EN_REVISION"
}
```

## Errores

| Situación | HTTP |
|---|---|
| Falta el número de guía o la descripción | 400 |
| Estado no permitido (por ejemplo "Cancelada") | 400 |
| Novedad inexistente | 404 |
| Eliminar una novedad solucionada | 409 |
