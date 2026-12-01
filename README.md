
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
|-----------|-------------|----------|---------------------|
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
> 
