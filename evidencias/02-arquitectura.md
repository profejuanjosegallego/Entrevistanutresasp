# Pregunta 2. Arquitectura por capas

## Diagrama
![alt text](image.png)

## Responsabilidad de cada componente

| Componente | Qué hace en TCC |
|---|---|
| **Cliente** | Envía las solicitudes HTTP con los datos del reporte |
| **Controller** | Recibe la solicitud, valida los datos de entrada y devuelve la respuesta con su código HTTP. No tiene lógica de negocio |
| **Service** | Aplica las reglas de TCC: estado inicial Pendiente, fecha de registro, no eliminar novedades solucionadas |
| **Repository** | Guarda, busca y elimina en la base de datos con Spring Data JPA, sin escribir SQL |
| **Modelo** | Novedad y EstadoNovedad representan los datos y se mapean a la tabla |
| **Manejo de errores** | Convierte las excepciones en respuestas HTTP claras |
| **Base de datos** | Guarda las novedades de forma permanente |

**Relación:** la comunicación va en un solo sentido: Controller → Service →
Repository → BD. Ninguna capa se salta a otra. Así cada una tiene una sola
responsabilidad y el código es fácil de mantener.

## ¿Qué pasa cuando un transportador registra una novedad?

1. La app envía un POST /api/novedades con el JSON del reporte.
2. El Controller convierte el JSON a objeto y valida que la guía y la
   descripción no estén vacías. Si fallan, responde 400.
3. El Service asigna el estado Pendiente y la fecha actual.
4. El Repository ejecuta el INSERT en la base de datos, que genera el id.
5. La novedad guardada sube por las capas hasta el Controller.
6. El Controller responde 201 Created con la novedad en JSON.