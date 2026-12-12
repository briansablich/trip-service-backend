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
| `MigracionPersonasTests` | V6 sobre una base con datos (en una base aparte del mismo contenedor): cada ficha con una persona de su agencia, copias entre agencias, personas sin ficha, DNI vacío, DNI único por agencia y sin `CHOFERXSISTEMA`. |
| `ConsultasGetTests` | 33 `GET` contra respuestas de referencia: los 36 que cubría `capturar.ps1`, menos los 5 listados sin paginar que se quitaron, más `/empresa/getpage` y `/vehiculo/getpage` (Fase 2, paso 5). |
| `EscriturasTests` | Las escrituras 01 a 33 que estaban en la colección `pruebas-manuales`, más la 25b. Sin la 28 y la 29: el borrado de viajes ya no existe (la 27 prueba que la ruta no está). |
| `OrdenListadosTests` | Orden estable de `/viaje/findpage`, rendiciones y `viajesIds`. |
| `ConfirmacionesAuditoriaTests` | Hallazgos de `docs/auditoria.md` confirmados con un test (V6, V7, A3, U2), hoy corregidos. |
| `SaldoYRendicionTests` | Saldo calculado y rendición (D35, D36): los tres ejemplos de `dominio.md`, viaje compartido cobrado por un chofer o por la agencia, comisión repartida, estados que entran, viajes incompletos, total calculado, autor y forma de pago, rendición sin viajes, cada chofer rinde su parte, errores y permisos. |
| `MovimientosYAnulacionTests` | Movimientos manuales y anulación (D38): saldo inicial, pago a cuenta y ajuste de un viaje, validaciones, rendición con viajes y movimientos o solo movimientos, anular (vuelven viajes y movimientos, se puede volver a rendir, nada se borra), errores, otra agencia y permisos. |
| `MigracionRendicionesTests` | V10 sobre una base con una rendición (en una base aparte del mismo contenedor): chofer de cada fila rendida, otro chofer del mismo viaje, rendiciones anteriores sin autor y sin `CHOFERES.SALDO`. |
| `ViajeEdicionTests` | Cambios de estado permitidos y no permitidos, `ASIGNADO` con chofer y bloqueo de lo rendido (D39): tramo del que rindió, viaje entero si rindió el principal, estado, quién cobra y comisión; observaciones siempre; anulada la rendición se edita. Rutas `POST /viajes` y `PUT /viajes/{id}`. |
| `HistorialDeViajesTests` | Historial de cambios (D40): alta con fecha y autor, una fila por dato que cambió, nada si no cambia o se rechaza, importes, tramos que se quitan, ruta vieja, lo que ve el chofer (sin importes ajenos ni los suyos si cobra la agencia), viaje ajeno, inexistente y de otra agencia. |
| `ChoferSinAltaTests` | Chofer sin alta en el sistema (D39): nombre en el tramo, no junto con un chofer del sistema, cuenta para `ASIGNADO`, no cobra, su tramo se marca pagado, no tiene saldo, pasarlo a un chofer del sistema, bloqueo y el CHECK de la base. |
| `ViajeTramosTests` | Tramos del viaje (D34): alta sin tramos, un tramo con todo (ejemplo 1 de `dominio.md`), viaje compartido con la comisión del que factura o repartida a mano (ejemplo 2), partes que no suman, orden, tilde "pagado", edición, lo que ve el chofer y la rendición de un viaje compartido. |
| `MigracionTramosTests` | V9 sobre una base con viajes (en una base aparte del mismo contenedor): un tramo por viaje con su chofer, importe y comisión, y `VIAJES.CHOFER` quitado. |
| `ViajeFacturaCobroTests` | Factura y cobro del viaje: combinaciones permitidas, chofer que emite o cobra, la combinación prohibida, comisión entre 0 y el importe (ejemplo 1 de `dominio.md`) y "rendido" que sale de las rendiciones (D33). Quién cobra antes del cobro (D35). |
| `ViajeDatosTests` | Alta rápida, datos mínimos (zona o dirección), direcciones del viaje y pagador (D32), filtros por día y viajes de una empresa por su pagador, y todo en horario de Argentina: `NOW()`, fechas de creación, sesiones y vencimientos de los tokens (D31). |
| `FichasTests` | Persona y domicilio de cada ficha (A3), persona de la agencia del token y DNI único por agencia (D30), y que un viaje no muestre teléfono, DNI ni email (S5). |
| `ErroresTests` | Formato `ProblemDetail` y códigos 400, 404, 405 y 500 (el 500, llamando al manejador directamente). |
| `SeguridadTests`, `ClaveJwtTests`, `AltaAgenciaTests` | Login, tokens, sesiones, registro y alta de agencia. |
| `ConsultasGetConOtraAgenciaTests` | Los mismos 33 `GET` con la agencia 2 cargada: las respuestas no cambian. |
| `AislamientoTests` | Una agencia no ve, no usa ni modifica datos de otra. |
| `MembresiasTests` | Login con una o varias agencias, cambio de agencia, miembros: dar o quitar admin, baja y reactivación (D28). |
| `PermisosTests` | Cada endpoint con cada rol (dueño, admin, chofer), lo que el chofer solo ve si es suyo, y que ningún endpoint quede sin `@PreAuthorize`. |

Los tests de la API llaman a la aplicación por HTTP, en un puerto aleatorio, igual que
un cliente real. Así las respuestas de error son las mismas que en producción.

## Datos de cada test

`AislamientoTests`, `ConsultasGetConOtraAgenciaTests`, `FichasTests` y `MembresiasTests` cargan además
`src/test/resources/datos/agencia2.sql` (un chofer, cliente, empresa, vehículo, viajes y
una rendición de la agencia 2, y la cuenta `chofer@agencia1.test` como miembro también
de la agencia 2), aparte para no cambiar ids ni conteos de los demás.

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
| `p03_domicilioSinProvincia` | 500 en vez de 400 (ya no queda la persona suelta) | E1 |
| `p08_mismoClienteRepetido` | 500 en vez de 409 (ya no queda el domicilio suelto) | E1 |
| `p12_mismaEmpresaRepetida` | Se duplica la empresa con el mismo CUIT | E5 |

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
