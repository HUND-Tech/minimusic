# MiniMusic RCRDS

Sistema web para que el departamento de **Artistas y Repertorio (A&R)** de un sello discográfico reciba,
evalúe y dé seguimiento a los demos musicales que envían los artistas.

Segundo avance del proyecto: Web Client and Backend Development Frameworks, ESCOM IPN, grupo 7CM2.
Equipo: Pérez Rodríguez Alexis Gael y Rodríguez Cuautle Irving Axel.

## Stack

| Capa | Tecnología |
|---|---|
| Frontend | Angular 22 (componentes standalone, signals, Reactive Forms) |
| API REST | Java 25, Spring Boot 4.1.1, Spring Web MVC, Bean Validation |
| Persistencia | Spring Data JPA + Hibernate, PostgreSQL en la nube (YugabyteDB Aeon o Supabase) |
| Archivos | Pistas `.mp3`, portadas y contratos guardados como `BYTEA` en la tabla `archivo` |
| Correo | Spring Mail (JavaMailSender + MimeMessageHelper), SMTP de Gmail 587/STARTTLS |
| PDF | OpenPDF 2.0.3: reporte de demos y contrato de grabación |
| Documentación | springdoc-openapi 3.2.1 + Swagger UI |
| Despliegue | Docker multi-etapa (Angular + Spring en una sola imagen) en Render |

```
MiniMusic/
├── backend/                       API Spring Boot (com.ipn.mx.minimusic)
│   └── src/main/resources/db/minimusic.sql   Script DDL + DML (entregable)
├── frontend/                      Aplicación Angular
├── Dockerfile                     Imagen única: compila Angular y lo sirve desde Spring
├── render.yaml                    Blueprint de Render
└── run-local.ps1                  Arranque local contra la base en la nube
```

## Modelo de datos

Son las 10 entidades del primer avance más la tabla `archivo`. Cambios respecto al script de MySQL
(documentados al inicio de `minimusic.sql`):

- Tipos de PostgreSQL: `SERIAL`, `BOOLEAN`, `TIMESTAMP`; `YEAR` pasa a `SMALLINT` con `CHECK`.
- `persona.email`: es el destino de las notificaciones por correo.
- `demo.portada_link`: imagen de portada.
- Tabla `archivo`: guarda en la base de datos el binario del audio, de la portada y de los contratos.
  En Render el disco del contenedor es efímero, así que en disco se perderían.
- El estado actual de un demo sigue saliendo de `logs_estado` (último registro), como en la 3FN del primer avance.

## Funcionalidad

**Lógica de negocio**
- **Alta de demo** (`POST /api/demos/subir`, multipart): guarda el `.mp3` (máx. 20 MB) y la portada
  JPG/PNG/WEBP (máx. 5 MB) y registra el demo con un primer log *Pendiente*. Luego envía un correo de
  confirmación al artista.
- **Validación de archivos por contenido** (número mágico): un `.txt` renombrado a `.mp3` se rechaza.
  El audio admite peticiones `Range`, así que el reproductor puede adelantar la pista.
- **Evaluación** (`POST /api/logs-estado`): solo el personal del sello cambia estados y no se repite el
  estado actual. Cada cambio se notifica al artista por correo.
- **Al aprobar un demo** se genera el **contrato PDF**, se guarda y se envía **adjunto** en el correo.
  Después el artista sube la versión firmada (`POST /api/contratos/{id}/firmado`).
- **Autorización del artista** (`artist_approved`): solo la registra el dueño del demo, una por demo.
- **Reportes**: estado global con conteo y porcentaje por estado (`/api/reportes/global`), filtros por
  estado (`/api/reportes/demos?estado=Aprobado`) y PDF (`/api/reportes/demos/pdf?estado=`).
- **CRUD completo** de géneros, roles, estados, direcciones, personas, cuentas de acceso, demos,
  bitácora, contratos, autorizaciones y archivos: 36 rutas documentadas en Swagger.
- **Errores** en JSON uniforme (`ErrorDTO`): 400 validación, 401 login, 404, 409 regla de negocio o
  llave duplicada/foránea, 413 tamaño, 502 Gmail, 503 correo sin configurar.

**Frontend**
- Inicio de sesión por rol.
- Catálogo de demos con portada, filtros por estado y género.
- Formulario de subida con vista previa del audio y la portada.
- Detalle del demo: reproductor, bitácora en línea de tiempo, evaluación, contrato y autorización.
- Tablero de reportes con PDF.
- Administración de personas y catálogos.
- Envío de correos con adjunto.

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin.carlos` | `admin000` | Administrador |
| `diego.marroquin` | `eval1234` | Evaluador A&R |
| `nova.ray` | `pass1234` | Artista |

Las contraseñas se guardan como hash SHA-256. Los correos de las personas de prueba son `@example.com`;
para recibir las notificaciones de verdad, edita el correo de un artista (pantalla *Personas*) y pon uno real.

## Ejecución local

Requisitos: Java 25, Node 22+ y una base PostgreSQL (la de la nube o una local).

```powershell
# Backend (pide las contraseñas sin mostrarlas). -CargarScript crea y puebla las tablas la primera vez.
.\run-local.ps1 -DbUrl "jdbc:postgresql://<host>:5433/yugabyte?sslmode=require" -DbUser admin -Correo tu_correo@gmail.com -CargarScript

# Frontend (otra terminal): http://localhost:4200, reenvía /api a http://localhost:8080
cd frontend; npm install; npx ng serve
```

Swagger UI: http://localhost:8080/swagger-ui.html · OpenAPI: http://localhost:8080/v3/api-docs

Pruebas unitarias: `cd backend; .\mvnw.cmd test`

### Variables de entorno

| Variable | Uso |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexión JDBC a PostgreSQL / YugabyteDB / Supabase |
| `DB_INIT` | `always` ejecuta `minimusic.sql` al arrancar (**borra y repuebla**); por defecto `never` |
| `MAIL_USER`, `MAIL_PASSWORD` | Cuenta de Gmail y su contraseña de aplicación |
| `PUBLIC_URL` | URL pública del API (la usa Swagger UI) |
| `CORS_ORIGINS` | Orígenes permitidos si el frontend se sirve desde otro dominio |
| `PORT` | Puerto HTTP (Render lo define solo) |

## Despliegue

1. **Base de datos (YugabyteDB Aeon)**: en el clúster, abre *Cloud Shell → YSQL* y ejecuta
   `backend/src/main/resources/db/minimusic.sql`. En *Network Access*, agrega `0.0.0.0/0` a la lista
   de IPs permitidas, porque Render no tiene una IP de salida fija.
   Con Supabase: *SQL Editor*, pega el script y usa la cadena del *Session pooler*.
2. **Repositorio**: sube este proyecto a GitHub.
3. **Render**: *New → Blueprint* y elige el repositorio, que detecta `render.yaml`. O bien *New → Web Service*
   con *Runtime: Docker*. Captura las variables `DB_*`, `MAIL_*` y `PUBLIC_URL`.
4. Al terminar, la misma URL sirve la aplicación (`/`), el API (`/api/...`) y Swagger (`/swagger-ui.html`).

El plan gratuito de Render duerme el servicio tras 15 minutos sin uso; la primera petición después tarda ~1 minuto.

## Entregables (rúbrica)

| Criterio | Dónde está |
|---|---|
| BD en la nube | `minimusic.sql` ejecutado en YugabyteDB; datos de conexión en el documento de credenciales |
| Script SQL | `backend/src/main/resources/db/minimusic.sql` (DDL + DML) |
| CRUD de todas las entidades | Paquetes `catalogo`, `persona`, `auth`, `demo`, `bitacora`, `contrato`, `autorizacion`, `archivo` |
| Gestión de archivos | `archivo/` + `POST /api/demos/subir`, `/api/archivos` |
| Correo SMTP Gmail | `correo/` + notificaciones automáticas al subir, evaluar y aprobar |
| Swagger | `/swagger-ui.html`, todos los endpoints con parámetros y respuestas |
| Despliegue | `Dockerfile` + `render.yaml` |
| Informe PDF | Capturas de Swagger, del correo recibido (con contrato adjunto) y de la subida de un `.mp3` |
| Credenciales | URL de Render, host/puerto/usuario/BD de Yugabyte y los usuarios de prueba de esta tabla |
