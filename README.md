# Trip Service

API REST para la gestión de viajes: choferes, vehículos, clientes, empresas,
comisiones y rendiciones.

**Estado:** en desarrollo. Todavía no tiene autenticación; no exponerla en producción.

**Tecnología:** Java 25, Spring Boot 4.2, MySQL 8, MapStruct, Lombok y Maven.

## Requisitos

- JDK 25 (con `JAVA_HOME` apuntando a la carpeta del JDK, sin `\bin` al final)
- MySQL 8.x
- Docker Desktop corriendo, para los tests (levantan su propio MySQL 8.4)
- Git (en Windows, con Git Bash o PowerShell)

Maven no hace falta instalarlo: el proyecto incluye el wrapper (`mvnw`).

## Base de datos

El esquema lo crea **Flyway** al levantar la aplicación, con las migraciones de
`src/main/resources/db/migration/` (tablas, procedimiento y datos fijos: provincias,
roles y tipos de vehículo). Solo hay que crear la base vacía:

```sql
CREATE DATABASE tripServiceDB CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

Si la base ya tiene tablas creadas sin Flyway, la aplicación no arranca: hay que
borrarla y crearla vacía (mientras solo haya datos de prueba).

Datos de ejemplo (opcional): con la aplicación levantada al menos una vez, ejecutar
`db/04-datos-prueba.sql`.

## Configuración

La conexión está en `src/main/resources/application.properties`. Por defecto usa
`localhost:3307`, la base `tripservicedb` y el usuario `root`. Ajustá el puerto y
las credenciales a tu instalación de MySQL, y no subas credenciales reales al
repositorio.

## Ejecución

```bash
./mvnw clean compile      # compilar
./mvnw spring-boot:run    # levantar en http://localhost:8080
./mvnw test               # tests (requiere Docker; no usan la base local)
```

En PowerShell, reemplazar `./mvnw` por `.\mvnw.cmd`.

## API

Recursos: `/viaje`, `/chofer`, `/cliente`, `/empresa`, `/vehiculo`,
`/rendicionxchofer` y `/usuario`.

Para probarlos a mano, importar en Postman
`postman/collections/tripservice.postman_collection.json`.

## Pruebas antes de un cambio grande

Antes de actualizar versiones o reorganizar código, guardar el comportamiento actual
y compararlo después. Con la aplicación levantada:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\pruebas\capturar.ps1 antes
powershell -ExecutionPolicy Bypass -File scripts\pruebas\capturar.ps1 despues
powershell -ExecutionPolicy Bypass -File scripts\pruebas\comparar.ps1 antes despues
```

Las escrituras se prueban con la colección
`postman/collections/pruebas-manuales.postman_collection.json`. El procedimiento
completo, con la copia y restauración de la base, está en [`docs/pruebas.md`](docs/pruebas.md).

## Documentación

- [`docs/dominio.md`](docs/dominio.md): reglas de negocio (con puntos por completar)
- [`docs/pendientes.md`](docs/pendientes.md): tareas y problemas conocidos
- [`docs/pruebas.md`](docs/pruebas.md): pruebas antes y después de un cambio
- `CLAUDE.md`: instrucciones para Claude Code

## Estructura

```
db/                  datos de prueba
docs/                reglas de negocio, pendientes, pruebas y pantallas
postman/             colecciones de Postman
scripts/pruebas/     captura y comparación de respuestas de la API
src/main/java/       código de la aplicación
src/main/resources/  configuración y migraciones (db/migration)
```
