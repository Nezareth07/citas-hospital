# Guion del video de sustentación (YouTube) — 10 a 12 minutos

**Antes de grabar**
- Abre `https://TU-URL.onrender.com/actuator/health` para "despertar" el servicio (plan Free).
- Ten abiertas estas pestañas: el documento TCC, GitHub (repo y pestaña Actions), Render (servicio y Events), Swagger UI, Postman y VS Code con el proyecto.
- Grabación: OBS Studio (gratis) o la grabadora de Xbox Game Bar de Windows (`Win + Alt + R`). Cámara en una esquina si el tutor la pide.
- Al subir a YouTube: visibilidad **No listado** (o Público si lo piden) y pega el enlace en el documento.

---

## 1. Presentación (0:00 – 0:45)
> "Hola, mi nombre es Nezareth Niño, estudiante de Ingeniería de Software de la Universidad de Cartagena. Presento mi Trabajo Colaborativo Contextualizado: un microservicio API REST de agendamiento de citas de consulta externa, con arquitectura hexagonal y Spring Boot, para la ESE Universitaria del Atlántico, sede Sabanalarga."

**Pantalla:** portada del documento.

## 2. Problemática y justificación (0:45 – 2:00)
> "La sede de Sabanalarga atiende a la población del sur del Atlántico. Cuando el agendamiento depende de la ventanilla y del teléfono, aparecen filas desde la madrugada, cruces de agenda, citas duplicadas y cupos que se pierden. Además, la Resolución 1552 de 2013 exige asignar citas de medicina general en máximo tres días hábiles y tener mecanismos no presenciales, y la Resolución 2117 de 2025 exige medir los tiempos de espera. Mi solución es el servicio de backend que hace posible esos canales digitales y aplica automáticamente las reglas de la agenda."

**Pantalla:** sección 1 y objetivos del documento.

## 3. Scrum y requisitos (2:00 – 3:00)
> "Gestioné el proyecto con Scrum en cuatro sprints. Este es el product backlog con trece historias de usuario estimadas en puntos, y este el tablero en GitHub Projects."

**Pantalla:** tablas 2, 4 y 5 del documento + tablero de GitHub Projects (si lo creaste).
Menciona 2 o 3 requisitos clave: no cruzar la agenda del médico, una cita por paciente al día, cancelar con 2 horas de anticipación.

## 4. Diseño (3:00 – 5:00)
- **Casos de uso (Figura 2):** "Tres actores: auxiliar de admisiones, paciente y médico."
- **Entidad-relación (Figura 3):** "Tres tablas. Destaco el índice único parcial: PostgreSQL impide dos citas programadas del mismo médico en el mismo bloque, incluso si llegan al mismo tiempo."
- **Arquitectura hexagonal (Figura 4):** "El dominio está en el centro y no conoce Spring ni la base de datos. La aplicación define los puertos de entrada, los casos de uso. La infraestructura tiene los adaptadores: los controladores REST de entrada y la persistencia JPA de salida. Las dependencias siempre apuntan hacia adentro."
- **Componentes y despliegue (Figuras 8 y 9).**

## 5. Código y SOLID (5:00 – 7:00)
**Pantalla:** VS Code. Muestra las carpetas `domain`, `application` e `infrastructure`.
1. `domain/model/Cita.java` → método `programar` y `cancelar`: "Las reglas de negocio viven en la entidad".
2. `application/service/CitaService.java` → "solo depende de interfaces, los puertos".
3. `domain/port/out/CitaRepositoryPort.java` y `infrastructure/.../CitaPersistenceAdapter.java` → "inversión de dependencias: el adaptador implementa el puerto del dominio".
4. `application/port/in` → "segregación de interfaces: tres puertos pequeños para citas".
5. `infrastructure/config/BeanConfig.java` → "aquí se ensambla el hexágono; los servicios no tienen anotaciones de Spring".
6. `src/test/.../CitaServiceTest.java` → "puedo probar el caso de uso sin base de datos, con repositorios en memoria".

## 6. CI/CD (7:00 – 8:30)
**Pantalla:** `.github/workflows/ci.yml`, `render.yaml`, GitHub Actions y Render.
> "Cada push a main ejecuta GitHub Actions: compila, corre las pruebas y construye la imagen Docker. Render está configurado con `autoDeployTrigger: checksPass`, es decir, solo despliega si la CI pasó."

**Demostración en vivo (recomendada):** cambia la versión en `OpenApiConfig.java` a `1.0.1`, haz `git commit` y `git push`, muestra el job verde en Actions y el deploy automático en Render (puedes cortar la espera en la edición).

## 7. Pruebas en Postman contra Render (8:30 – 10:30)
**Pantalla:** Postman con `baseUrl` = URL de Render.
1. Health → `UP`.
2. Registrar paciente → 201.
3. Registrar médico → 201.
4. Programar cita → 201, estado PROGRAMADA.
5. **Mismo horario otra vez → 422** "El médico ya tiene una cita programada en ese horario". *(Explica la regla.)*
6. Hora 10:15 → 422 (bloques de 30 min).
7. Agenda del médico → aparece la cita.
8. Cancelar → CANCELADA. Atender la cancelada → 422.
9. Ejecuta el **Collection Runner** y muestra las 19 peticiones en verde.
10. Abre `/swagger-ui.html` y muestra la documentación.

## 8. Resultados y cierre (10:30 – 11:30)
> "Como resultado obtuve un microservicio desplegado en la nube que cumple los requisitos funcionales, con pruebas automáticas y despliegue continuo. Como trabajo futuro: autenticación con JWT y cumplimiento de la Ley 1581 de protección de datos, agendas configurables por médico e indicadores de oportunidad según el MGTE. Muchas gracias."
