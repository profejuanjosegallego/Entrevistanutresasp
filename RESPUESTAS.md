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
