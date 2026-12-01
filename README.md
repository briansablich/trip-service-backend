# Trip Service

API REST para la gestión de viajes: choferes, vehículos, clientes, empresas,
comisiones y rendiciones.

**Estado:** en desarrollo. Todavía no tiene autenticación; no exponerla en producción.

## Requisitos

- JDK 17 o superior
- MySQL 8
- Git (en Windows, con Git Bash)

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
`localhost:3306`, usuario `root` y contraseña `root`.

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

Para probarlos, importar en Postman
`postman/collections/tripservice.postman_collection.json`.

## Estructura

```
db/                  scripts SQL
docs/                reglas de negocio, pendientes y pantallas
postman/             colección de pruebas
src/main/java/       código de la aplicación
src/main/resources/  configuración
```
