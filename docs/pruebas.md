# Pruebas

La red de seguridad es `./mvnw test`. Reemplaza a los scripts `capturar`/`comparar` y a
la colección de Postman `pruebas-manuales`, que se retiraron en la Fase 1 (paso 5).

## Cómo correrlas

```bash
./mvnw clean test
```

- Necesita **Docker Desktop corriendo**. Los tests levantan su propio MySQL 8.4 en un
  contenedor (Testcontainers), aplican las migraciones de Flyway y no tocan la base local.
- La primera vez descarga la imagen `mysql:8.4`. Después, el contenedor tarda unos 30
  segundos en arrancar y todos los tests lo comparten.
- Usar siempre `clean`: el IDE puede dejar clases compiladas por él en `target/` y los
  tests fallan con "Unresolved compilation problems".
- Corren con la zona horaria `America/Argentina/Buenos_Aires` (configurada en el
  `pom.xml`), así el resultado no depende de la máquina.

## En GitHub

`.github/workflows/ci.yml` corre `./mvnw -B clean verify` en cada pull request y en cada
push a `main`, en Linux con Java 25. Si algo falla, los reportes quedan como artefacto
`reportes-de-tests` en la corrida (7 días). La protección de `main` exige que pase antes
de mergear.

## Qué cubren

| Clase | Qué prueba |
|---|---|
| `MigracionesFlywayTests` | Migraciones aplicadas, datos fijos, sin el procedure (V4), tablas en `utf8mb4`. |
| `ConsultasGetTests` | Los 36 `GET` que cubría `capturar.ps1`, contra respuestas de referencia. |
| `EscriturasTests` | Las escrituras 01 a 33 que estaban en la colección `pruebas-manuales`, más la 25b. |
| `OrdenListadosTests` | Orden estable de `/viaje/findpage`, rendiciones y `viajesIds`. |
| `ConfirmacionesAuditoriaTests` | Hallazgos de `docs/auditoria.md` confirmados con un test (V6, V7, A3, U2). |
| `ErroresTests` | Formato `ProblemDetail` y códigos 400, 404, 405 y 500. |
| `SeguridadTests`, `ClaveJwtTests`, `AltaAgenciaTests` | Login, tokens, sesiones, registro y alta de agencia. |
| `ConsultasGetConOtraAgenciaTests` | Los mismos 36 `GET` con la agencia 2 cargada: las respuestas no cambian. |
| `AislamientoTests` | Una agencia no ve, no usa ni modifica datos de otra. |
| `PermisosTests` | Cada endpoint con cada rol (dueño, admin, chofer), lo que el chofer solo ve si es suyo, y que ningún endpoint quede sin `@PreAuthorize`. |

Los tests de la API llaman a la aplicación por HTTP, en un puerto aleatorio, igual que
un cliente real. Así las respuestas de error son las mismas que en producción.

## Datos de cada test

`AislamientoTests` y `ConsultasGetConOtraAgenciaTests` cargan además
`src/test/resources/datos/agencia2.sql` (un chofer, cliente, empresa, vehículo, viajes y
una rendición de la agencia 2), aparte para no cambiar ids ni conteos de los demás.

Antes de cada test de la API la base vuelve a tener exactamente los datos de
`db/04-datos-prueba.sql` (D21):

1. `src/test/resources/datos/limpiar.sql` vacía las tablas que no son datos fijos y
   reinicia los `AUTO_INCREMENT`, así los ids son siempre los mismos.
2. Se carga `db/04-datos-prueba.sql` con la hora de la sesión fija en
   **2026-06-15 12:00**: los `NOW()` del archivo dan siempre lo mismo.
3. `src/test/resources/datos/restaurar-hora.sql` vuelve a la hora real.

Cada test es independiente: no depende del orden en que corren.

## Respuestas de referencia (`GET`)

Cada `GET` se compara con su archivo en `src/test/resources/respuestas/<nombre>.json`
(ruta, estado HTTP y cuerpo).

- Los errores salen con el formato `ProblemDetail` (`title`, `status`, `detail`,
  `instance`); `ErroresTests` prueba ese formato y los códigos 400, 404, 405 y 500.
- Todas las respuestas se comparan con el orden de las listas. `OrdenListadosTests`
  prueba además los desempates de `/viaje/findpage` y de las rendiciones (V15, P7).

Si un cambio modifica una respuesta **a propósito**, regenerar las referencias y revisar
el diff de esos archivos en el PR:

```bash
./mvnw clean test -Dtest=ConsultasGetTests -Dactualizar.respuestas=true
```

Un diff inesperado en esos archivos es justamente lo que estos tests buscan detectar.

## Comportamiento incorrecto congelado

Algunos tests fijan lo que hace hoy el código aunque esté mal. Llevan el comentario
"Comportamiento actual incorrecto" y el hallazgo de `docs/auditoria.md` que lo corrige.
Cuando se corrija ese hallazgo, el test se actualiza en la misma tarea, mostrando el
cambio de comportamiento.

| Test | Hoy | Hallazgo |
|---|---|---|
| `p03_domicilioSinProvincia` | Queda una persona sin chofer | E1 |
| `p12_mismaEmpresaRepetida` | Se duplica la empresa con el mismo CUIT | E5 |
| `p19_vehiculoInexistente` | 200 en vez de 404 | B3 (se quita en la Fase 2, paso 5) |
| `p23_validaConTotalArbitrario` | El total llega del pedido | P2 |
| `p24_viajeCancelado` | Rinde un viaje cancelado | P3 |
| `p25b_viajeNuevoSinDomicilios` | 500 si el pedido no trae `domiciliosxviajes` | V16 |
| `p27_borrarViajeSinRendir` | El viaje se borra en vez de cancelarse | V1 |
| `ConfirmacionesAuditoriaTests` | Editar un viaje falla, viaje sin estado falla y DNI vacío repetido rompe el alta (U2 ya está corregido) | V6, V7, A3 |

## Agregar un test

- Tests de la API: extender `PruebaApi` (datos de prueba cargados y cliente HTTP con
  `get`, `post` y `delete`). Cada pedido lleva el token del campo `token`: por defecto,
  el del dueño de la agencia 1. Para otro usuario, `token = tokenDe(ADMIN_1)` (también
  `CHOFER_1` y `DUENIO_2`); para llamar sin token, `token = null`. Los usuarios de
  `db/04-datos-prueba.sql` tienen la clave `CLAVE_DE_PRUEBA`.
- Tests que solo necesitan la aplicación y la base: extender `PruebaIntegracion`.
- No crear otras configuraciones de `@SpringBootTest`: cada configuración distinta
  levanta otro contexto y otro contenedor.

## Probar a mano

La colección `postman/collections/tripservice.postman_collection.json` sirve para
explorar la API con la aplicación levantada contra la base local. Antes, hacer login
(`POST /usuario/loguear`) y usar el `tokenAcceso` como *Bearer Token*. No reemplaza a los
tests.
