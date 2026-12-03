# Trip Service

API REST para la gestión de viajes: choferes, vehículos, clientes, empresas,
comisiones y rendiciones.

**Estado:** en desarrollo. Todavía no tiene autenticación; no exponerla en producción.

**Tecnología:** Java 25, Spring Boot 4.2, MySQL 8, MapStruct, Lombok y Maven.

## Requisitos

- JDK 25 (con `JAVA_HOME` apuntando a la carpeta del JDK, sin `\bin` al final)
- MySQL 8.x
- Git (en Windows, con Git Bash o PowerShell)

Maven no hace falta instalarlo: el proyecto incluye el wrapper (`mvnw`).

## Base de datos

> `db/01-schema.sql` **borra y vuelve a crear** la base `tripServiceDB`.

Ejecutar en este orden, desde MySQL Workbench o la consola:

| Script | Contenido |
|---|---|
| `db/01-schema.sql` | Tablas y restricciones |
| `db/02-functions.sql` | Procedimientos almacenados |
| `db/03-datos-fijos.sql` | Provincias, roles y tipos de vehículo |
| `db/04-datos-prueba.sql` | Datos de ejemplo (opcional) |

## Configuración

La conexión está en `src/main/resources/application.properties`. Por defecto usa
`localhost:3307`, la base `tripservicedb` y el usuario `root`. Ajustá el puerto y
las credenciales a tu instalación de MySQL, y no subas credenciales reales al
repositorio.

## Ejecución

```bash
./mvnw clean compile      # compilar
./mvnw spring-boot:run    # levantar en http://localhost:8080
./mvnw test               # tests (requiere la base levantada)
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
db/                  scripts SQL
docs/                reglas de negocio, pendientes, pruebas y pantallas
postman/             colecciones de Postman
scripts/pruebas/     captura y comparación de respuestas de la API
src/main/java/       código de la aplicación
src/main/resources/  configuración
```
