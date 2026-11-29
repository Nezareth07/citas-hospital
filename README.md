# API de Agendamiento de Citas — E.S.E. Hospital Departamental de Sabanalarga

Microservicio REST (JSON) para gestionar **pacientes, médicos y citas de consulta externa**, construido con
**Java 21 + Spring Boot 3** bajo **arquitectura hexagonal (puertos y adaptadores)** en tres capas
(dominio, aplicación e infraestructura), con **PostgreSQL**, pruebas automáticas y **CI/CD (GitHub Actions + Render)**.

> Trabajo Colaborativo Contextualizado — Ingeniería de Software, Universidad de Cartagena.
> Autor: Nezareth Niño.

## Arquitectura

```
src/main/java/co/edu/unicartagena/citas
├── domain                      ← Núcleo: Java puro, sin frameworks
│   ├── model                   (Paciente, Medico, Cita, enums)
│   ├── exception               (ReglaNegocioException, ...)
│   └── port/out                (PacienteRepositoryPort, MedicoRepositoryPort, CitaRepositoryPort)
├── application                 ← Casos de uso
│   ├── port/in                 (ProgramarCitaUseCase, GestionarPacienteUseCase, ...)
│   └── service                 (CitaService, PacienteService, MedicoService)
└── infrastructure              ← Adaptadores
    ├── adapter/in/rest         (controladores REST, DTOs, manejo de errores)
    ├── adapter/out/persistence (entidades JPA, repositorios Spring Data, adaptadores)
    └── config                  (ensamblaje de beans, OpenAPI, DATABASE_URL de Render)
```

La dependencia siempre apunta hacia adentro: infraestructura → aplicación → dominio.

## Reglas de negocio

- Horario de consulta: lunes a sábado, 7:00 a 17:00, en bloques de 30 minutos (última cita 16:30).
- Solo se agenda a futuro y con máximo 60 días de anticipación.
- Un médico no puede tener dos citas programadas en el mismo bloque (validado en la aplicación **y** con un índice único parcial en PostgreSQL).
- Un paciente no puede tener dos citas programadas el mismo día.
- Un médico inactivo no recibe citas.
- Una cita solo se cancela con al menos 2 horas de anticipación y con un motivo.
- Solo las citas PROGRAMADAS pueden cancelarse o marcarse como atendidas.
- No se elimina un paciente que tenga citas programadas.

## Endpoints (`/api/v1`)

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/pacientes` | Registrar paciente |
| GET | `/pacientes` · `/pacientes/{id}` | Listar / consultar |
| PUT | `/pacientes/{id}` | Actualizar contacto |
| DELETE | `/pacientes/{id}` | Eliminar (sin citas programadas) |
| GET | `/pacientes/{id}/citas` | Historial de citas |
| POST | `/medicos` | Registrar médico |
| GET | `/medicos?especialidad=PEDIATRIA` · `/medicos/{id}` | Listar / consultar |
| PUT | `/medicos/{id}` | Actualizar |
| PATCH | `/medicos/{id}/estado` | Activar / inactivar |
| GET | `/medicos/{id}/agenda?fecha=2026-12-15` | Agenda del día |
| POST | `/citas` | Programar cita |
| GET | `/citas` · `/citas/{id}` | Listar / consultar |
| PATCH | `/citas/{id}/cancelar` | Cancelar con motivo |
| PATCH | `/citas/{id}/atender` | Marcar atendida |

Documentación interactiva: **`/swagger-ui.html`** · Salud: **`/actuator/health`**

Códigos de respuesta: `201` creado, `200` OK, `204` eliminado, `400` datos inválidos, `404` no existe,
`409` duplicado, `422` regla de negocio violada.

## Ejecutar en el computador

Requisitos: JDK 21 y Maven 3.9 (o Docker Desktop).

```bash
# Opción A: sin instalar PostgreSQL (H2 en memoria)
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Opción B: con PostgreSQL real usando Docker
docker compose up --build
```

Luego abrir http://localhost:8080/swagger-ui.html

## Pruebas

```bash
mvn verify
```

- Pruebas unitarias de casos de uso con repositorios en memoria (sin Spring ni base de datos).
- Prueba de integración de punta a punta con MockMvc + H2.
- Colección Postman en `postman/` (19 peticiones con aserciones automáticas).

## CI/CD

- **CI** (`.github/workflows/ci.yml`): en cada push a `main` compila, ejecuta las pruebas y construye la imagen Docker.
- **CD** (`render.yaml`): Render crea la base de datos PostgreSQL y el servicio web Docker; con
  `autoDeployTrigger: checksPass` despliega automáticamente cada commit **solo si el CI pasó**.

Guía paso a paso: [`docs/GUIA_DESPLIEGUE_RENDER.md`](docs/GUIA_DESPLIEGUE_RENDER.md)
