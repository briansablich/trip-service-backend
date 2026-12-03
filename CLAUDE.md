# Trip Service

Backend de gestión de viajes: choferes, vehículos, clientes, empresas, comisiones
y rendiciones. Java 25, Spring Boot 4.2, MySQL 8, MapStruct, Lombok, Maven.

## Documentación

- Reglas de negocio: `docs/dominio.md`. Leerlo antes de tocar viajes, comisiones,
  saldos o rendiciones. Si una regla falta o dice COMPLETAR, preguntar: no inventarla.
- Tareas y problemas conocidos: `docs/pendientes.md`.
- Pruebas antes y después de un cambio: `docs/pruebas.md`.
- Instalación: `README.md`.

## Comandos (Git Bash; en PowerShell usar `.\mvnw.cmd`)

- Compilar: `./mvnw clean compile`
- Tests: `./mvnw test` (hoy necesita MySQL local levantado)
- Levantar: `./mvnw spring-boot:run` (puerto 8080; la base está en el puerto 3307)

## Cambios grandes (versiones, reorganizaciones, refactors)

Antes y después, con la aplicación levantada y la base restaurada:
`scripts/pruebas/capturar.ps1 <nombre>` y `scripts/pruebas/comparar.ps1 <a> <b>`.
Solo hacen `GET`. Las escrituras se prueban con la colección de Postman
`pruebas-manuales`. Detalle en `docs/pruebas.md`.

Hoy el orden de `viajesIds` en las rendiciones y de los viajes con la misma fecha en
`/viaje/findpage` no es estable, así que esas diferencias aparecen sin ser errores.
Una tarea que cambie código no debe mezclarse con una actualización de versiones.

## Estructura actual

Paquete base `com.tripservice.tripservice`, organizado por capas:
`Controller`, `Service/<Modulo>`, `Repository`, `Entity`, `Dto`, `Mapper`,
`Config`, `Exception`. Objetivo a futuro: paquetes por módulo. No reorganizar
sin que se pida.

## Convenciones para código nuevo

- Dominio y mensajes en español.
- Controller → Service → Repository. Los controllers no tienen lógica de negocio.
- La API recibe y devuelve DTOs, nunca entidades. Mapeo con MapStruct.
- Inyección por constructor.
- Importes en `BigDecimal`.
- Errores con excepciones (`ResourceNotFoundException` si algo no existe).
  No devolver `false` ni atrapar excepciones para ocultarlas.
- Logs con SLF4J, sin `System.out`. Nunca loguear contraseñas ni hashes.
- Operaciones que escriben en varias tablas: `@Transactional`.

Parte del código existente no cumple estas convenciones. Seguirlas en lo nuevo y
no corregir lo viejo fuera del alcance de la tarea.

## Hacia dónde va el producto

Contexto para decidir, no tareas a hacer ahora:
- Uso principal: despachadores (el dueño y empleados); después, choferes (unos 200,
  de los cuales unos 20 son los principales); el pasajero recibe solo avisos.
- Previstos: reservas, geolocalización, despacho por cercanía (primero sugerido al
  despachador), datos detallados del servicio, mensajes automáticos al pasajero y
  que el chofer no vea el teléfono del pasajero.
- Frontend: web para el despachador y los administradores; para el chofer, pensada
  primero para el celular.

## Reglas críticas

- Multi-sistema: cada dato pertenece a un sistema (`IDSISTEMA`). Toda consulta
  nueva debe filtrar por sistema. Las existentes todavía no lo hacen.
- El esquema se define en `db/` y `ddl-auto=none`. Si cambia una entidad, cambiar
  también el SQL.
- IMPORTANTE: `db/01-schema.sql` borra la base completa. No ejecutar scripts
  contra ninguna base sin confirmación.
- No subir credenciales al repositorio.
- Datos de pasajeros (teléfonos, direcciones, ubicaciones) son datos personales: no
  loguearlos ni devolverlos de más en la API.

## Cuidados

- El SQL crea las tablas en mayúsculas (`tripServiceDB`) y las entidades usan
  minúsculas (`tripservicedb`). En Windows funciona; en Linux o Docker puede fallar.
- `findViajesRendidos` depende del procedure de `db/02-functions.sql`.
- `pom.xml` fija `mysql.version` en 9.2.0 porque el driver 26.x de Spring Boot 4.2
  no soporta MySQL 8.0. Con MySQL 8.4 o superior se puede quitar.
- `capturar.ps1` guarda sus resultados en `scripts/pruebas/resultados/`, que no se
  sube al repositorio.

## Antes de dar una tarea por terminada

Correr `./mvnw clean compile` y los tests que correspondan, y mostrar el resultado.
Si algo no se pudo verificar, decirlo.
