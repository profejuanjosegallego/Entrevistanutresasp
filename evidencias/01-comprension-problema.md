# Pregunta 1. Comprensión del problema

## 1. ¿Qué problema busca solucionar la empresa?
Las novedades de entrega se reportan por llamadas y WhatsApp, así que la
información queda dispersa. No hay un registro central, ni estados, ni historial.
Por eso operaciones no puede hacer seguimiento ni decidir a tiempo.
El problema real es la falta de centralización y trazabilidad.

## 2. ¿Qué es una API REST?
Es una forma de que dos sistemas se comuniquen por HTTP. Expone recursos
(por ejemplo, "novedades") en URLs y se manejan con los métodos HTTP:
GET (consultar), POST (crear), PUT/PATCH (actualizar) y DELETE (eliminar).
Normalmente usa JSON y responde con códigos de estado (200, 404, etc.).

## 3. ¿Por qué es una buena alternativa?
- Centraliza todas las novedades en una sola base de datos.
- Es un estándar: cualquier app puede conectarse a ella.
- Las reglas del negocio quedan en un solo lugar, no en cada aplicación.
- Es fácil de mantener y de escalar.
- Reemplaza el desorden de llamadas y chats por registros ordenados.

## 4. ¿Quiénes podrían consumirla?
- App móvil de los transportadores.
- Panel web de operaciones.
- Sistema de seguimiento de envíos.
- Chatbot de WhatsApp.
- Tableros de análisis (BI) y sistemas internos como ERP o CRM.