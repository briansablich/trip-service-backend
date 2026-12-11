# Trip Service

API REST para la gestión de viajes: choferes, vehículos, clientes, empresas,
comisiones y rendiciones.

**Estado:** en desarrollo. Tiene login con JWT, datos separados por agencia, permisos
por rol y respuestas sin datos personales de más (Fase 2 de `docs/plan.md`). Todavía
falta el modelo de negocio de la Fase 3 (saldos, rendiciones calculadas, auditoría de
viajes); no exponerla en producción.

**Tecnología:** Java 25, Spring Boot 4.2, MySQL 8, MapStruct, Lombok y Maven.

## Requisitos

- JDK 25 (con `JAVA_HOME` apuntando a la carpeta del JDK, sin `\bin` al final)
- MySQL 8.x
- Docker Desktop corriendo, para los tests (levantan su propio MySQL 8.4)
- Git (en Windows, con Git Bash o PowerShell)

Maven no hace falta instalarlo: el proyecto incluye el wrapper (`mvnw`).

## Base de datos

El esquema lo crea **Flyway** al levantar la aplicación, con las migraciones de
`src/main/resources/db/migration/` (tablas y datos fijos: provincias,
roles y tipos de vehículo). Solo hay que crear la base vacía:

```sql
CREATE DATABASE tripServiceDB CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

Si la base ya tiene tablas creadas sin Flyway, la aplicación no arranca: hay que
borrarla y crearla vacía (mientras solo haya datos de prueba).

Datos de ejemplo (opcional): con la aplicación levantada al menos una vez, ejecutar
`db/04-datos-prueba.sql`. Trae usuarios de prueba (por ejemplo `duenio@agencia1.test`),
todos con la clave `clave-de-prueba`.

Para una agencia real con su dueño, seguir [`docs/alta-agencia.md`](docs/alta-agencia.md).

## Configuración

La conexión está en `src/main/resources/application.properties`. Por defecto usa
`localhost:3307`, la base `tripservicedb` y el usuario `root`. Ajustá el puerto y
las credenciales a tu instalación de MySQL, y no subas credenciales reales al
repositorio.

Variables de entorno:

| Variable | Para qué |
|---|---|
| `DB_USER`, `DB_PASSWORD` | Usuario y clave de MySQL |
| `JWT_CLAVE` | Clave de firma de los tokens: Base64 de al menos 32 bytes al azar. **Obligatoria**: sin ella la aplicación no arranca |

Generar una `JWT_CLAVE` (una vez por instalación; si cambia, todos los tokens dejan de
valer y hay que volver a iniciar sesión):

```bash
openssl rand -base64 32          # Git Bash
```

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

Opcionales: `JWT_DURACIONACCESO` (por defecto `30m`) y `JWT_DURACIONSESION` (por
defecto `90d`).

## Ejecución

```bash
./mvnw clean compile      # compilar
./mvnw spring-boot:run    # levantar en http://localhost:8080
./mvnw test               # tests (requiere Docker; no usan la base local)
```

En PowerShell, reemplazar `./mvnw` por `.\mvnw.cmd`.

## API

Recursos: `/viaje`, `/chofer`, `/cliente`, `/empresa`, `/vehiculo`,
`/rendicionxchofer`, `/usuario`, `/sesiones` y `/miembros`. Las rutas nuevas siguen la
nomenclatura de D29; las viejas se renombran más adelante.

**Autenticación** (D22, D25, D28):

1. `POST /usuario/loguear` con `{"email", "contrasenia"}` (y `"agencia"` opcional)
   devuelve `tokenAcceso` (vale 30 minutos), `tokenRenovacion`, `venceSesion` (90 días
   desde el login), `agencia` (en la que se entró) y `agencias` (todas las de la cuenta).
2. Cada pedido lleva `Authorization: Bearer <tokenAcceso>`. Sin token, o con uno
   vencido o inválido, la respuesta es 401.
3. Cuando el token de acceso vence, `POST /usuario/renovar` con `{"tokenRenovacion"}`
   devuelve tokens nuevos. El token de renovación usado deja de valer: guardar siempre
   el último. Pasados los 90 días hay que volver a iniciar sesión.
4. `PUT /sesiones/agencia` con `{"agencia", "tokenRenovacion"}` pasa la sesión a otra
   agencia de la cuenta, sin extenderla.
5. `POST /usuario/salir` con `{"tokenRenovacion"}` cierra la sesión.

**Usuarios y roles** (solo el dueño, D11, D28):

- `POST /usuario/registrar` crea una cuenta `ADMIN` o `CHOFER` en su agencia:
  `{"email", "contrasenia", "rol", "idChofer"}`.
- `GET /miembros` lista los miembros de la agencia.
- `PUT /miembros/{id}/rol` con `{"rol": "ADMIN" | "CHOFER"}` da o quita el admin.
- `PUT /miembros/{id}/estado` con `{"activa": false | true}` da de baja o reactiva.

Los errores siguen el formato `ProblemDetail`: `title`, `status`, `detail` e `instance`.

Para probarlos a mano, importar en Postman
`postman/collections/tripservice.postman_collection.json`, hacer login y poner el
`tokenAcceso` como *Bearer Token* en la autorización de la colección.

## Pruebas

`./mvnw clean test` (con Docker corriendo) congela el comportamiento actual de la API:
respuestas de los `GET`, escrituras principales y migraciones. Detalle, y cómo
actualizar las respuestas de referencia, en [`docs/pruebas.md`](docs/pruebas.md).

GitHub Actions (`.github/workflows/ci.yml`) compila y corre todos los tests en cada pull
request y en cada push a `main`. Un PR con los tests en rojo no se mergea.

## Documentación

- [`docs/dominio.md`](docs/dominio.md): reglas de negocio (con puntos por completar)
- [`docs/pendientes.md`](docs/pendientes.md): tareas y problemas conocidos
- [`docs/pruebas.md`](docs/pruebas.md): tests automáticos
- [`docs/alta-agencia.md`](docs/alta-agencia.md): cómo crear una agencia y su dueño
- `CLAUDE.md`: instrucciones para Claude Code

## Estructura

```
db/                  datos de prueba
docs/                reglas de negocio, pendientes, pruebas y pantallas
postman/             colecciones de Postman
src/main/java/       código de la aplicación
src/main/resources/  configuración y migraciones (db/migration)
src/test/            tests, datos de cada test y respuestas de referencia
```
