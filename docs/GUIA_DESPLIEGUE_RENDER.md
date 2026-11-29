# Guía de despliegue CI/CD en Render (paso a paso)

Tiempo estimado: 20–30 minutos. Todo es gratis (plan Free de Render).

## 1. Subir el proyecto a GitHub (desde Git Bash)

1. En GitHub crea un repositorio **público** llamado `citas-hospital` (sin README, sin .gitignore).
2. En Git Bash, dentro de la carpeta del proyecto:

```bash
git init
git add .
git commit -m "feat: microservicio de citas con arquitectura hexagonal"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/citas-hospital.git
git push -u origin main
```

3. En GitHub abre la pestaña **Actions**: verás el flujo **CI** ejecutándose.
   Debe terminar en verde ✅ (compila, corre las pruebas y construye la imagen Docker).
   Toma captura de pantalla: es evidencia de la **CI** para el documento y el video.

## 2. Crear la cuenta en Render

1. Entra a https://render.com y elige **Get Started** → **GitHub** (inicia sesión con tu cuenta de GitHub).
2. Autoriza a Render para ver tus repositorios (puedes limitarlo solo a `citas-hospital`).

## 3. Desplegar con el Blueprint (render.yaml)

1. En el panel de Render: **New +** → **Blueprint**.
2. Selecciona el repositorio `citas-hospital` y dale **Connect**.
3. Render lee `render.yaml` y te muestra lo que creará:
   - `citas-db` (PostgreSQL, Free)
   - `citas-hospital-api` (Web Service, Docker, Free)
4. Pon un nombre al Blueprint (ej. `citas-hospital`) y pulsa **Deploy Blueprint / Apply**.
5. Espera: la base de datos se crea en ~1 min; el servicio web compila la imagen Docker (5–10 min la primera vez).
   Puedes ver los **Logs** del servicio. Al final debe decir algo como `Started CitasHospitalApplication`.

> Si Render no acepta el Blueprint, alternativa manual:
> 1. **New + → Postgres** (nombre `citas-db`, plan Free) → crear.
> 2. **New + → Web Service** → repo `citas-hospital` → Language: **Docker** → plan Free.
> 3. En **Environment** agrega `DATABASE_URL` = la *Internal Database URL* de `citas-db`.
> 4. En **Settings → Health Check Path**: `/actuator/health`.
> 5. En **Settings → Auto-Deploy**: **After CI Checks Pass**.

## 4. Verificar

Render te da una URL como `https://citas-hospital-api.onrender.com`.

- `https://TU-URL.onrender.com/actuator/health` → `{"status":"UP"}`
- `https://TU-URL.onrender.com/swagger-ui.html` → documentación interactiva

⚠️ En el plan Free el servicio "se duerme" tras 15 minutos sin uso; la primera petición puede tardar ~1 minuto en despertarlo. **Antes de grabar el video, abre la URL de health para despertarlo.**

## 5. Probar con Postman

1. Postman → **Import** → `postman/citas-hospital.postman_collection.json`.
2. En la colección → pestaña **Variables** → cambia `baseUrl` a tu URL de Render (sin `/` al final).
3. Clic derecho en la colección → **Run collection** → **Run**. Las 19 peticiones deben pasar ✅.
   Toma captura: es la evidencia de pruebas funcionales.

## 6. Demostrar el CD (para el video)

1. Haz un cambio pequeño, por ejemplo en `OpenApiConfig.java` cambia la versión `"1.0.0"` por `"1.0.1"`.
2. ```bash
   git add .
   git commit -m "chore: versión 1.0.1"
   git push
   ```
3. Muestra en GitHub → Actions que el CI corre y pasa.
4. Muestra en Render → **Events** que se inicia un deploy automático después de que pasa el CI.
5. Abre `/swagger-ui.html` y muestra la nueva versión 1.0.1.

## Problemas comunes

| Síntoma | Solución |
|---|---|
| CI en rojo | Abre el job en Actions y lee el error; corrígelo y vuelve a hacer push. |
| Render: `Connection refused` a la BD | Verifica que `DATABASE_URL` exista en Environment y que `citas-db` esté *Available*. |
| Render: `Out of memory` | Ya está limitado con `-XX:MaxRAMPercentage=75`; reinicia el deploy (Manual Deploy). |
| 502 al primer intento | El servicio estaba dormido; espera 1 minuto y repite. |
| La BD Free expira | Render elimina las bases de datos Free unos 30 días después de creadas: entrega el trabajo a tiempo o crea una nueva. |
