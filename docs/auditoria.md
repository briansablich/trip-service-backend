# Auditoría (Fase 0)

Comparación entre `db/`, entidades, DTOs, repositorios, servicios y controllers, y lo
que dicen `docs/dominio.md` y `docs/decisiones.md`. Se hizo **solo leyendo el código**
(diciembre de 2026, rama `fase-0-auditoria` desde `main` en `f38da7f`). No se cambió
código ni `db/`, no se ejecutaron scripts SQL y no se tocó ninguna base.

Lo marcado como **(no verificado)** sale de leer el código y conviene confirmarlo con
un test en la Fase 1. Lo marcado como **(confirmado)** se comprobó con un test en la
Fase 1, paso 5 (`ConfirmacionesAuditoriaTests` y `EscriturasTests`).

## Cómo leerlo

- **Severidad.** Alta: rompe una regla que no se puede romper (`CLAUDE.md`), la
  seguridad, el aislamiento entre agencias o el cálculo de plata. Media: comportamiento
  incorrecto o modelo que no alcanza para el dominio. Baja: convenciones, prolijidad o
  riesgos menores.
- **Evidencia.** Las rutas Java son relativas a
  `src/main/java/com/tripservice/tripservice/`. Las de SQL, a la raíz del proyecto.
- **Fase.** La fase de `docs/plan.md` donde se arreglaría.
- Cada hallazgo indica qué decisión hace falta de tu parte. Las reglas de negocio que no
  están definidas se juntan como preguntas al final, sin suponer respuestas.

## Resumen

| ID | Severidad | Hallazgo | Fase |
|---|---|---|---|
| S1 | Alta | Toda la API es pública | 2 |
| S2 | Alta | El login responde 201 aunque la clave sea incorrecta | 2 |
| S3 | Alta | Cualquiera puede registrarse con cualquier rol y agencia | 2 |
| S4 | Alta | Se imprime el hash de la contraseña | 2 |
| S5 | Alta | La API devuelve datos personales de más | 2 / 4 |
| S6 | Media | `application.properties` está versionado y no se pudo revisar | 1 |
| A1 | Alta | Ninguna consulta filtra por agencia | 2 |
| A2 | Alta | La agencia llega en el cuerpo del pedido | 2 |
| A3 | Alta | Personas y domicilios se reutilizan entre agencias y fichas | 2 / 3 |
| A4 | Media | Búsquedas por patente sin agencia | 2 |
| A5 | Media | Nada impide mezclar datos de dos agencias en una fila | 2 / 3 |
| A6 | Media | El procedure de viajes rendidos no filtra por agencia | 2 / 3 |
| U1 | Alta | Usuario atado a una agencia y rol en el usuario | 3.1 |
| U2 | Media | Unicidad del email distinta en SQL y en la entidad | 3.1 |
| U3 | Media | `CHOFERXSISTEMA` duplica y no se usa (resuelto) | 3.2 |
| V1 | Alta | Los viajes se borran físicamente | 2 / 3.5 |
| V2 | Alta | Un viaje rendido se puede modificar | 3.5 |
| V3 | Alta | No se guarda autor ni historial de cambios | 3.5 |
| V4 | Alta | Un viaje tiene un solo chofer: no hay tramos (resuelto) | 3.3 |
| V5 | Alta | `PAGADO` mezcla cobrado y rendido; no se sabe quién cobró (resuelto) | 3.3 |
| V6 | Media | Editar un viaje falla (resuelto) | 3.3 |
| V7 | Media | Un viaje sin estado falla (resuelto) | 3.3 |
| V8 | Media | Factura reducida a un número (resuelto) | 3.3 |
| V9 | Media | El pagador se deduce del pasajero (resuelto) | 3.3 |
| V10 | Media | Faltan datos del viaje del dominio (resuelto) | 3.3 |
| V11 | Media | Las direcciones del viaje no son una copia | 3.7 |
| V12 | Media | La reasignación no deja historial | 3.6 |
| V13 | Media | Filtros por fecha en UTC (resuelto) | 3.3 |
| V14 | Baja | Tipo de viaje y medio de pago como texto libre y obligatorio (resuelto) | 3.3 |
| V15 | Baja | Orden no estable en `/viaje/findpage` (resuelto) | 1 |
| V16 | Media | Crear un viaje sin `domiciliosxviajes` falla (resuelto) | 3.3 |
| P1 | Alta | El saldo del chofer se guarda y llega del pedido (resuelto) | 3.4 |
| P2 | Alta | El total de la rendición llega del pedido (resuelto) | 3.4 |
| P3 | Alta | La rendición no valida estado ni cobro del viaje (resuelto) | 3.4 |
| P4 | Media | La rendición no guarda autor y devuelve la fecha vacía (resuelto) | 3.4 |
| P5 | Media | Clave de `RENDICIONXVIAJES` incompatible con tramos (resuelto) | 3.4 |
| P6 | Media | Comisión sin validación (resuelto) | 3.3 |
| P7 | Baja | Orden no estable de rendiciones y `viajesIds` (resuelto) | 1 |
| B1 | Media | Cambiar estado responde `true` aunque falle | 2 |
| B2 | Media | El estado por defecto en Java es `false` y en SQL `TRUE` | 1 / 2 |
| B3 | Baja | Queda un borrado físico de vehículos sin usar | 2 |
| E1 | Media | Excepciones atrapadas y datos a medias | 2 |
| E2 | Media | Sin manejo global de errores; códigos HTTP incorrectos | 2 |
| E3 | Media | Base en `utf8` (3 bytes) | 1 |
| E4 | Baja | Un controller recibe una entidad | 2 |
| E5 | Baja | Diferencias menores entre SQL, entidades y DTOs | 1 |
| E6 | Baja | Datos de prueba inconsistentes | 1 |
| E7 | Baja | No hay tests | 1 |

## Seguridad

### S1. Toda la API es pública — Alta (resuelto)
- **Resuelto (Fase 2, pasos 2 y 4):** la API pide un token JWT salvo login y renovación,
  y cada endpoint declara qué roles lo pueden usar (D27). Falta la ventana de 2 meses
  del admin (Fase 3.8).
- **Evidencia:** `Config/SecurityConfig.java:22-26` (`csrf.disable()` y
  `anyRequest().permitAll()`).
- **Dominio:** tres roles con permisos distintos; el chofer solo ve lo suyo; el admin,
  los últimos 2 meses; solo el dueño crea usuarios (`dominio.md:47-73`, D11).
- **Decisión:** resuelta en D22: JWT con JJWT, sin sesión; CSRF puede quedar
  desactivado.

### S2. El login responde 201 aunque la clave sea incorrecta — Alta (resuelto)
- **Resuelto (Fase 2, paso 2):** 200 con tokens, o 401.
- **Evidencia:** `Controller/UsuarioController.java:22-26` ignora el `boolean` de
  `UsuarioService.loguear` (`Service/Usuario/UsuarioService.java:33-39`). Confirmado en
  la prueba manual 33 de `docs/pruebas.md`.
- **Dominio:** login con email y contraseña (`pantallas.md`, T1).
- **Decisión:** ninguna nueva; se resuelve con S1.

### S3. Cualquiera puede registrarse con cualquier rol y agencia — Alta (resuelto)
- **Resuelto (Fase 2, paso 2):** solo el dueño registra, en su agencia, usuarios ADMIN
  o CHOFER. La agencia y el primer dueño se crean con el perfil `alta-agencia` (D23).
- **Evidencia:** `Controller/UsuarioController.java:28-32` (público por S1);
  `UsuarioService.java:25-30` toma `rol` e `idsistema` del cuerpo (`Dto/UsuarioDto.java:24-25`).
  Hoy se puede crear un usuario `OWNER` de cualquier agencia sin estar autenticado.
- **Dominio:** solo el dueño crea usuarios y asigna roles; un dueño por agencia
  (`dominio.md:51-58`, D11). No existe ninguna restricción de un solo `OWNER` por sistema.
- **Decisión:** cómo se crea el **primer dueño** de una agencia (script de alta,
  endpoint de administración del producto, u otro). Ver pregunta Q1.

### S4. Se imprime el hash de la contraseña — Alta
- **Evidencia:** `Service/Usuario/UsuarioService.java:28`; además `:36` usa `System.out`.
- **Dominio:** `CLAUDE.md`: nunca loguear contraseñas ni hashes.
- **Decisión:** se adelantó a la Fase 1, paso 1. Resuelto.

### S5. La API devuelve datos personales de más — Alta (resuelto en la Fase 2)
- **Resuelto (Fase 2, paso 5):** un viaje muestra del chofer solo `id`, `nombres` y
  `apellidos`, y del cliente lo mismo más la empresa (`id` y `nombre`). La rendición
  muestra el chofer igual, y el cliente, su empresa como `{id, nombre}`. Los pedidos
  siguen mandando `{"id": N}`. Se quitaron `/viaje/findall`, `/chofer/getall`,
  `/empresa/getall`, `/vehiculo/getall` y `/rendicionxchofer/getall`; se agregaron
  `/empresa/getpage` y `/vehiculo/getpage`. Test: `FichasTests.DatosPersonalesEnViajes`.
  Quedan para la Fase 4 los DTOs por pantalla (por ejemplo, el teléfono del pasajero
  cuando haya datos del servicio).
- **Evidencia:** `Dto/ViajeDto.java:28-29` incrusta el `ChoferDto` y el `ClienteDto`
  completos (DNI, teléfono, email y domicilio: `Dto/ChoferDto.java:22-30`,
  `Dto/ClienteDto.java:21-28`). `/viaje/findall` (`Controller/ViajeController.java:25-28`)
  devuelve todos los viajes, sin paginar, con esos datos. Lo mismo `/chofer/getall`.
- **Dominio:** datos de pasajeros y pacientes son sensibles, no se devuelven de más; el
  chofer no ve el teléfono del pasajero (`dominio.md:91-92`, `dominio.md:213-215`,
  `pantallas.md` C2 y A6).
- **Decisión:** DTOs de respuesta por pantalla y por rol (por ejemplo, viaje para el
  chofer sin teléfono del pasajero). ¿Se quitan los `findall`/`getall` sin paginar?

### S6. `application.properties` está versionado y no se pudo revisar — Media
- **Evidencia:** `git ls-files` incluye `src/main/resources/application.properties`. La
  configuración de permisos de esta sesión no permitió leerlo.
- **Dominio:** `CLAUDE.md`: no subir credenciales al repositorio.
- **Decisión:** revisá si tiene usuario y contraseña de la base. Si los tiene, ¿se
  cambian esas credenciales además de pasarlas a variables de entorno (Fase 1)? El
  historial de git las conserva.

## Aislamiento entre agencias

### A1. Ninguna consulta filtra por agencia — Alta (resuelto)
- **Resuelto (Fase 2, paso 3):** `@TenantId` en las 8 entidades con `IDSISTEMA` (D26).
- **Evidencia:** todos los repositorios (`Repository/*.java`), por ejemplo
  `Repository/ViajeRepository.java:20-34`, y los `findAll` de
  `Service/Chofer/ChoferService.java:105,111`, `Service/Empresa/EmpresaService.java:82`,
  `Service/Vehiculo/VehiculoService.java:65`, `Service/Viaje/ViajeService.java:118`,
  `Service/Rendicion/RendicionService.java:101,119`. Los `findById` tampoco verifican
  agencia.
- **Dominio:** ningún dato se comparte ni es visible entre agencias (`dominio.md:30-31`, D1).
- **Decisión:** `@TenantId` de Hibernate o filtro explícito en cada consulta (D1 dice
  "se evalúa"). Recomiendo decidirlo con una prueba de concepto al inicio de la Fase 2.

### A2. La agencia llega en el cuerpo del pedido — Alta (resuelto)
- **Resuelto (Fase 2, paso 3):** la agencia sale del token; los mappers ignoran la del cuerpo.
- **Evidencia:** campo `idsistema` en `Dto/ChoferDto.java:27`, `ClienteDto.java:25`,
  `EmpresaDto.java:27`, `VehiculoDto.java:20`, `ViajeDto.java:25`,
  `RendicionesxchoferDto.java:28`, `UsuarioDto.java:25`, `DomicilioDto.java:26`; los
  mappers lo copian a la entidad.
- **Dominio:** el sistema sale siempre del usuario autenticado (`dominio.md:41-42`, D1).
- **Decisión:** ninguna nueva; depende de S1.

### A3. Personas y domicilios se reutilizan entre agencias y fichas — Alta (resuelto)
- **Resuelto (Fase 2, paso 5),** en `Service/Comun/DatosDeFicha.java`:
  - Persona, al crear: se reusa solo si ya es chofer o cliente de la misma agencia con
    ese DNI (`PersonaRepository.findDeLaAgenciaPorDni`, filtrada por `@TenantId` en las
    subconsultas). Sin DNI siempre se crea una nueva. Al editar se actualiza la persona
    de la ficha.
  - Domicilio: nunca se modifica uno guardado. Al crear se guarda uno nuevo; al editar,
    si no cambió se deja el mismo y, si cambió, se guarda uno nuevo.
  - Tests: `FichasTests` y `ConfirmacionesAuditoriaTests.a3_…`. Efecto conocido: el alta
    de un cliente repetido deja un domicilio suelto porque `ClienteService` no es
    transaccional (E1, prueba p08).
  - **Fase 3, paso 2:** `PERSONAS` tiene `IDSISTEMA` con `@TenantId` y DNI único por
    agencia (V6, D30); la búsqueda por DNI ya no necesita las subconsultas.
    `ClienteService.save` es transaccional y p08 ya no deja el domicilio suelto.
- **Evidencia:**
  - `PERSONAS` no tiene `IDSISTEMA` (`db/01-schema.sql:62-67`).
    `Service/Chofer/ChoferService.java:47-52` y `Service/Cliente/ClienteService.java:48-53`
    buscan la persona por DNI en todas las agencias y, si existe, usan esa y **descartan
    el nombre enviado**. Si el DNI llega vacío, `findByDni(null)` busca `DNI IS NULL` y,
    con más de una persona sin DNI, falla (confirmado: "Query did not return a unique
    result: 2 results"; el alta responde 500 `false`).
  - `Repository/DomicilioRepository.java:12` busca domicilio por dirección, localidad y
    provincia sin agencia; `ChoferService.java:58-66`, `ClienteService.java:59-73` y
    `EmpresaService.java:38-51` reutilizan esa fila. Un mismo domicilio queda
    compartido entre choferes, clientes y empresas, incluso de otra agencia.
- **Dominio:** cada agencia tiene sus propios registros de personas y no se reconocen
  entre sí; nunca se vincula por DNI (`dominio.md:33-40`, D3). Las direcciones son
  editables y cada ficha tiene la suya (D12).
- **Decisión:** ¿cada ficha tiene su propio domicilio (sin deduplicar)? Recomendado, por
  D12. Para personas, ver Q2.

### A4. Búsquedas por patente sin agencia — Media (resuelto)
- **Resuelto (Fase 2, paso 3):** la misma patente en dos agencias se resuelve por agencia.
- **Evidencia:** `Repository/VehiculoRepository.java:14-18`; usadas en
  `Service/Vehiculo/VehiculoService.java:35-40,54-60`. La patente es única por agencia
  (`db/01-schema.sql:208`): con la misma patente en dos agencias, `findByPatente`
  falla o cambia el estado del vehículo de la otra agencia (no verificado).
- **Dominio:** un mismo auto puede estar en dos agencias, cada una con su registro
  (`dominio.md:33-34`).
- **Decisión:** ninguna nueva; entra en A1.

### A5. Nada impide mezclar datos de dos agencias en una fila — Media (resuelto)
- **Resuelto (Fase 2, paso 3):** `VerificadorDeAgencia` rechaza con 400 las referencias a otra agencia (validación en el servicio, sin claves compuestas).
- **Evidencia:** las claves foráneas no incluyen `IDSISTEMA`, así que un chofer de la
  agencia 1 puede apuntar a un domicilio de la agencia 2. Pasa en los datos de prueba:
  domicilio 3 con agencia 2 (`db/04-datos-prueba.sql:19`) usado por el chofer 3 de la
  agencia 1 (`db/04-datos-prueba.sql:41`). La rendición valida el chofer de cada viaje
  pero no la agencia (`Service/Rendicion/RendicionService.java:59-66`).
- **Dominio:** agencias completamente independientes (`dominio.md:30-31`).
- **Decisión:** ¿validar en el servicio o también con claves foráneas compuestas
  (`IDSISTEMA` + id)? Las compuestas lo garantizan en la base, pero son más trabajo
  con JPA.

### A6. El procedure de viajes rendidos no filtra por agencia — Media (resuelto)
- **Resuelto (Fase 2, paso 3):** JPQL filtrada; V4 quita el procedure.
- **Evidencia:** `db/02-functions.sql:6-27`, usado por
  `Repository/ViajeRepository.java:30-34`. Tampoco mira el estado del viaje.
- **Dominio:** D1; `pendientes.md` ya propone pasarlo a JPQL.
- **Decisión:** confirmar que se reemplaza por JPQL (pasa a ser una consulta más del
  filtro de A1).

## Usuarios, roles y membresías

### U1. Usuario atado a una agencia y rol en el usuario — Alta (resuelto)
- **Resuelto (Fase 3, paso 1):** V5 separa la cuenta (`USUARIOS`) de las membresías por
  agencia (`MEMBRESIAS`, con rol, ficha y estado); login con agencia, cambio de agencia
  y gestión de miembros por el dueño (D28). Tests: `MembresiasTests`.
- **Evidencia:** `USUARIOS` tiene `IDSISTEMA`, `ROL` y `CHOFER UNIQUE`
  (`db/01-schema.sql:177-186`); `Entity/Usuario.java:27-37`.
- **Dominio:** una cuenta global; una membresía por agencia con rol y ficha de chofer;
  el rol ADMIN es independiente de ser chofer (D2, D15, `dominio.md:35-39,70-73`).
- **Decisión:** ninguna nueva (Fase 3.1). Ver Q3 sobre el dueño que también es chofer.

### U2. Unicidad del email distinta en SQL y en la entidad — Media (resuelto)
- **Resuelto (Fase 2, paso 2):** V3 hace el email único global, como la entidad y D2.
- **Evidencia:** SQL: único por `(IDSISTEMA, EMAIL)` (`db/01-schema.sql:233`). Entidad:
  único global (`Entity/Usuario.java:12`). `Repository/UsuarioRepository.java:10`
  devuelve `Object` y `UsuarioService.java:34` lo castea: con el mismo email en dos
  agencias, el login falla (confirmado: los dos registros se aceptan y el login da 500
  por `NonUniqueResultException`).
- **Dominio:** email global único (D2); la entidad está más cerca del dominio que el SQL.
- **Decisión:** ninguna nueva; se resuelve con U1.

### U3. `CHOFERXSISTEMA` duplica y no se usa — Media (resuelto)
- **Resuelto (Fase 3, paso 2):** V6 quita la tabla y se borraron su entidad, DTO, mapper
  y repositorio.
- **Evidencia:** `db/01-schema.sql:195-202`, `Entity/Choferxsistema.java`,
  `Repository/ChoferxsistemaRepository.java:7` (sin métodos ni servicio).
- **Dominio:** `dominio.md:43-45` lo marca para quitar.
- **Decisión:** ninguna nueva (Fase 3.2).

## Viajes

### V1. Los viajes se borran físicamente — Alta (resuelto)
- **Resuelto (Fase 2, paso 5):** se quitó `DELETE /viaje/deleteporid/{id}` y
  `ViajeService.deleteById`. Cancelar un viaje queda para la Fase 3.5. Test:
  `EscriturasTests.Viaje.p27_borrarUnViajeYaNoEsPosible`.
- **Evidencia:** `Service/Viaje/ViajeService.java:139-148` y
  `Controller/ViajeController.java:66-71`. Un viaje rendido no se borra solo porque lo
  impide la clave foránea de `RENDICIONXVIAJES` (prueba 28 de `docs/pruebas.md`).
- **Dominio:** los viajes no se borran, se cancelan (`dominio.md:120`, D10).
- **Decisión:** el plan no lo ubica en una fase concreta. ¿Lo quitamos en la Fase 2
  (junto con los permisos) o en la 3.5? Recomiendo la Fase 2, porque es una regla que no
  se puede romper y hoy cualquiera puede borrar.

### V2. Un viaje rendido se puede modificar — Alta
- **Evidencia:** `Service/Viaje/ViajeService.java:124-137` guarda lo que llega, con o sin
  id, sin mirar si está rendido. Tampoco controla quién cambia importe o comisión.
- **Dominio:** lo rendido no se modifica; importe y comisión, solo dueño y admin
  (`dominio.md:55-56,123-124`, D9).
- **Decisión:** ninguna nueva (Fase 3.5). Ver Q5 sobre qué cuenta como "rendido" con tramos.

### V3. No se guarda autor ni historial de cambios — Alta
- **Evidencia:** `Entity/EntidadBase.java:21-27` solo tiene fechas; no hay
  `@CreatedBy`/`@LastModifiedBy` ni `AuditorAware`. `VIAJES` no tiene autor
  (`db/01-schema.sql:118-136`). No existe tabla de historial.
- **Dominio:** todo cambio de un viaje guarda fecha y autor, con historial consultable
  (`dominio.md:217-221`, D9).
- **Decisión:** forma del historial: tabla propia de cambios (qué campo, valor anterior y
  nuevo) o una herramienta como Hibernate Envers. Recomiendo decidirlo en la Fase 3.5.

### V4. Un viaje tiene un solo chofer: no hay tramos — Alta (resuelto)
- **Resuelto (Fase 3, paso 3c):** tramos con chofer, zonas, parte del importe y comisión
  (D34). Tests: `ViajeTramosTests`, `MigracionTramosTests`.
- **Evidencia:** `VIAJES.CHOFER` (`db/01-schema.sql:120`), `Entity/Viaje.java:45-47`.
- **Dominio:** un viaje con uno o más tramos, cada uno con chofer, origen, destino y su
  parte del importe (`dominio.md:102-140`, D5).
- **Decisión:** ninguna nueva (Fase 3.3). Ver Q6 y Q7.

### V5. `PAGADO` mezcla cobrado y rendido; no se sabe quién cobró — Alta (resuelto)
- **Resuelto (Fase 3, paso 3b):** cobrado con fecha y quién cobró; rendido sale de las
  rendiciones (D33). Tests: `ViajeFacturaCobroTests`.
- **Evidencia:** `db/01-schema.sql:129`, `Entity/Viaje.java:79-81`. No hay fecha de cobro
  ni quién cobró.
- **Dominio:** cobrado y rendido separados; del "quién cobró" sale el saldo (D4, D7,
  `dominio.md:157-171`). Sin esto no se puede calcular ningún saldo.
- **Decisión:** ninguna nueva (Fase 3.3).

### V6. Editar un viaje falla — Media (resuelto)
- **Resuelto (Fase 3, paso 3a):** `FECHAHORACREACION` no se actualiza al editar.
  Test: `ConfirmacionesAuditoriaTests.v6_editarUnViaje`.
- **Evidencia:** `ViajeDto` no tiene fecha de creación; al guardar con id, `save` hace
  `merge` y copia `fechaHoraCreacion = null` (`Entity/EntidadBase.java:21-23`, sin
  `updatable = false`). La columna es `NOT NULL` (`db/01-schema.sql:127`). Confirmado:
  responde 500 con `Column 'FECHAHORACREACION' cannot be null` y no cambia nada. Además `ViajeDto.fechahorapedidoviaje`
  (`Dto/ViajeDto.java:35`) no existe en la entidad: siempre sale vacío.
- **Dominio:** un viaje finalizado y no rendido se puede corregir (`dominio.md:123-124`).
- **Decisión:** congelado en `v6_editarUnViajeFalla`; se arregla en la Fase 3.5.

### V7. Un viaje sin estado falla — Media (resuelto)
- **Resuelto (Fase 3, paso 3a):** sin estado, el viaje empieza `SIN_ASIGNAR` (D32).
- **Evidencia:** `Entity/Viaje.java:63-65` no tiene valor por defecto en Java. Confirmado:
  Hibernate rechaza el guardado (`not-null property references a null or transient
  value ... Viaje.estado`), `ViajeService` lo atrapa y responde 500 `false`.
- **Dominio:** el estado inicial es `SIN_ASIGNAR` (`dominio.md:113`).
- **Decisión:** ninguna; congelado en `v7_crearUnViajeSinEstadoFalla`.

### V8. Factura reducida a un número — Media (resuelto)
- **Resuelto (Fase 3, paso 3b):** lleva factura, número libre, hecha y quién la emite
  (D33).
- **Evidencia:** `FACTURA INT UNSIGNED NOT NULL DEFAULT 0` (`db/01-schema.sql:130`); 0
  hace las veces de "sin factura". En los datos de prueba se repite la 1004
  (`db/04-datos-prueba.sql:64-65`).
- **Dominio:** con o sin factura, número, si está hecha o falta, y quién la emite
  (`dominio.md:105-106`).
- **Decisión:** formato del número (Q8) y si puede repetirse.

### V9. El pagador se deduce del pasajero — Media (resuelto)
- **Resuelto (Fase 3, paso 3a):** pagador propio del viaje (D32).
- **Evidencia:** `Repository/ViajeRepository.java:24-25` busca los viajes de una empresa
  por la empresa del cliente. No hay campo pagador.
- **Dominio:** el pagador es una empresa o un cliente particular, propio de cada viaje
  (`dominio.md:98`). Un paciente de una empresa podría pagar un viaje por su cuenta.
- **Decisión:** ninguna nueva (Fase 3.3).

### V10. Faltan datos del viaje del dominio — Media (resuelto)
- **Resuelto (Fase 3, paso 3a):** día, horas, zonas y observaciones (D32).
- **Evidencia:** `VIAJES` (`db/01-schema.sql:118-136`) tiene una sola fecha y hora y no
  tiene observaciones, zona o barrio de origen y destino, ni hora de llegada.
- **Dominio:** día, hora de búsqueda, hora de llegada, zonas, observaciones
  (`dominio.md:96-109`).
- **Decisión:** ver Q9 sobre qué campos son obligatorios en el alta rápida.

### V11. Las direcciones del viaje no son una copia — Media
- **Evidencia:** `DOMICILIOSXVIAJE` apunta a la misma fila de `DOMICILIOS` que usan las
  fichas (`db/01-schema.sql:139-146`). Sumado a A3, editar un domicilio cambia viajes
  pasados de otras fichas.
- **Dominio:** cada viaje guarda la dirección usada (`dominio.md:87-90`, D12).
- **Decisión:** ninguna nueva (Fase 3.7).

### V12. La reasignación no deja historial — Media
- **Evidencia:** solo existe `VIAJES.CHOFER`; cambiarlo pisa el anterior.
- **Dominio:** conservar quién estuvo asignado y cuándo (`dominio.md:118-119`).
- **Decisión:** ninguna nueva (Fase 3.6).

### V13. Filtros por fecha en UTC — Media (resuelto)
- **Resuelto (Fase 3, paso 3a):** todo en horario de Argentina (D31).
- **Evidencia:** `Service/Viaje/ViajeService.java:73-74,82-83` usan `ZoneOffset.UTC`. Un
  viaje entre las 21 y las 24 de Argentina cae en el día siguiente. `Viaje.fechahoraviaje`
  es `Instant` sobre `DATETIME`, y `EntidadBase` usa `LocalDateTime`: dos criterios.
- **Dominio:** **ABIERTO** (`dominio.md:228-231`).
- **Decisión:** Q10.

### V14. Tipo de viaje y medio de pago como texto libre — Baja (resuelto)
- **Resuelto (Fase 3, paso 3a):** valores fijos (D32).
- **Evidencia:** `TIPOVIAJE VARCHAR(15)`, `MEDIODEPAGO VARCHAR(25) NOT NULL`
  (`db/01-schema.sql:122,131`).
- **Dominio:** valores **ABIERTO** (`dominio.md:126`).
- **Decisión:** Q11.

### V15. Orden no estable en `/viaje/findpage` — Baja (resuelto)
- **Evidencia:** `Repository/ViajeRepository.java:21` ordena solo por fecha. El método con
  desempate que menciona `pendientes.md:26` todavía no existe.
- **Dominio:** listas ordenadas por fecha (`pantallas.md:22-23`).
- **Decisión:** ninguna (Fase 1).
- **Resuelto** en la Fase 1, paso 6: fecha descendente y, si empata, id descendente.
  Las otras listas de viajes (por chofer, cliente, empresa, entre fechas) quedan para la
  Fase 4 (`pendientes.md`).

### V16. Crear un viaje sin `domiciliosxviajes` falla — Media (resuelto)
- **Resuelto (Fase 3, paso 3a):** el pedido puede no traer domicilios (alta rápida).
- **Evidencia:** `Mapper/ViajeMapper.java:12-14` recorre `getDomiciliosxviajes()` sin
  mirar si es nulo. Si el pedido no trae ese campo, queda nulo, da
  `NullPointerException`, `ViajeService.save` lo atrapa (`:129-136`) y responde 500
  `false`. Encontrado en la Fase 1, paso 5: la prueba manual 25 de Postman no mandaba el
  campo y se esperaba 201. Con `"domiciliosxviajes": []` el alta funciona. Congelado en
  `p25b_viajeNuevoSinDomicilios`.
- **Dominio:** alta rápida con los datos mínimos (`pantallas.md:19-21`).
- **Decisión:** ninguna nueva; se resuelve al rehacer el alta de viaje (Fase 3.3).

## Plata: saldo, comisión y rendiciones

### P1. El saldo del chofer se guarda y llega del pedido — Alta (resuelto)
- **Resuelto (Fase 3, paso 4a):** D36. Tests: `SaldoYRendicionTests`, `MigracionRendicionesTests`.
- **Evidencia:** `CHOFERES.SALDO` (`db/01-schema.sql:74`), `Entity/Chofer.java:34-36`,
  `Dto/ChoferDto.java:24`: el alta y la edición de chofer aceptan cualquier saldo.
  Además la entidad declara default `0` y el SQL no tiene default.
- **Dominio:** el saldo se calcula sumando movimientos desde la última rendición; nunca
  llega del pedido (D8, `dominio.md:169-170,200-205`).
- **Decisión:** Q12 (saldo inicial al pasar del cuaderno al sistema).

### P2. El total de la rendición llega del pedido — Alta (resuelto)
- **Resuelto (Fase 3, paso 4a):** D36. Tests: `SaldoYRendicionTests`, `MigracionRendicionesTests`.
- **Evidencia:** `Service/Rendicion/RendicionService.java:50` mapea `totalrendido` desde
  `Dto/RendicionesxchoferDto.java:26`. La prueba 23 de `docs/pruebas.md` guarda 1,00
  con viajes que suman 2750.
- **Dominio:** el total lo calcula el sistema (`dominio.md:192`, D8).
- **Decisión:** ninguna nueva (Fase 3.4, con los tres ejemplos como tests).

### P3. La rendición no valida estado ni cobro del viaje — Alta (resuelto)
- **Resuelto (Fase 3, paso 4a):** D36. Tests: `SaldoYRendicionTests`, `MigracionRendicionesTests`.
- **Evidencia:** `Service/Rendicion/RendicionService.java:59-80` solo valida que el viaje
  exista y sea del chofer. Rinde viajes cancelados (prueba 24) y viajes sin cobrar. Una
  rendición sin viajes también se acepta; con `viajesIds` nulo da error 500.
- **Dominio:** solo se rinden viajes con el cobro resuelto; detalle **ABIERTO**
  (`dominio.md:194-195`). Un viaje se rinde una sola vez: esto sí se cumple, por la clave
  primaria de `RENDICIONXVIAJES`.
- **Decisión:** Q13, Q14 y Q15.

### P4. La rendición no guarda autor y devuelve la fecha vacía — Media (resuelto)
- **Resuelto (Fase 3, paso 4a):** D36. Tests: `SaldoYRendicionTests`, `MigracionRendicionesTests`.
- **Evidencia:** `RENDICIONESXCHOFER` no tiene autor (`db/01-schema.sql:149-158`).
  `RendicionesxchoferDto.fecharendicion` (`Dto/RendicionesxchoferDto.java:25`) no
  corresponde a ningún campo de la entidad (que usa `fechaHoraCreacion`), así que la API
  siempre la devuelve vacía. Tampoco guarda la forma de liquidación.
- **Dominio:** las rendiciones guardan fecha y autor (`dominio.md:221`); se liquidan en
  efectivo o por transferencia (`dominio.md:189-190`, `pantallas.md` A12).
- **Decisión:** ninguna nueva (Fase 3.4).

### P5. Clave de `RENDICIONXVIAJES` incompatible con tramos — Media (resuelto)
- **Resuelto (Fase 3, paso 4a):** D36. Tests: `SaldoYRendicionTests`, `MigracionRendicionesTests`.
- **Evidencia:** la clave primaria es solo `VIAJE` (`db/01-schema.sql:165`). En un viaje
  compartido entre dos choferes, la rendición de uno bloquearía la del otro.
- **Dominio:** la rendición es de un chofer; los tramos pueden tener choferes distintos
  (`dominio.md:130-131,191`).
- **Decisión:** ¿la rendición incluye tramos o movimientos de saldo, en vez de viajes? Lo
  recomendado es movimientos, por D8. Ver también Q5.

### P6. Comisión sin validación — Media (resuelto)
- **Resuelto (Fase 3, paso 3b):** entre 0 y el importe (D33).
- **Evidencia:** `COMISION DECIMAL(10,2) NOT NULL DEFAULT 0`; solo se valida
  `IMPORTE >= 0` (`db/01-schema.sql:123-124,135`). No hay validación en el servicio.
- **Dominio:** la comisión es un importe por viaje, editable, puede ser 0
  (`dominio.md:149-155`). No dice si puede ser negativa o mayor que el importe.
- **Decisión:** Q16.

### P7. Orden no estable de rendiciones y `viajesIds` — Baja (resuelto)
- **Evidencia:** `Mapper/RendicionesxchoferMapper.java:21-26` arma la lista desde un `Set`
  sin orden; `RendicionService.java:113,119` sin orden.
- **Dominio:** — (ya en `pendientes.md:27`).
- **Decisión:** ninguna (Fase 1).
- **Resuelto** en la Fase 1, paso 6: rendiciones de la más reciente a la más vieja
  (desempate por id) en `findpage`, `getpagexchofer` y `getall`; `viajesIds` en orden
  cronológico por fecha del viaje (desempate por id).

## Bajas y estados

### B1. Cambiar estado responde `true` aunque falle — Media
- **Evidencia:** `cambiarEstado` llama a `save` e ignora su resultado:
  `Service/Chofer/ChoferService.java:86-94`, `Service/Cliente/ClienteService.java:100-108`,
  `Service/Empresa/EmpresaService.java:63-71`, `Service/Vehiculo/VehiculoService.java:43-61`.
  Además cada llamada alterna el estado: dos `DELETE` seguidos reactivan.
- **Dominio:** las bajas son cambios de estado (D10).
- **Decisión:** ¿se reemplaza el `DELETE` que alterna por acciones explícitas de dar de
  baja y reactivar?

### B2. El estado por defecto en Java es `false` y en SQL `TRUE` — Media
- **Evidencia:** `Entity/Chofer.java:43`, `Cliente.java:38`, `Empresa.java:42`,
  `Vehiculo.java:41,45` (también `TAXI`), `Imagenxvehiculo.java:36`, `Sistema.java:29`,
  `Choferxsistema.java:30`; los DTOs repiten `false` (`Dto/ChoferDto.java:26`, etc.). Un
  alta sin estado queda inactiva. `pendientes.md:24` lo anota solo para el chofer.
- **Dominio:** —
- **Decisión:** confirmar que un alta nace activa (lo que dice el SQL).

### B3. Queda un borrado físico de vehículos sin usar — Baja (resuelto)
- **Resuelto (Fase 2, paso 5):** se quitó `VehiculoRepository.deleteByPatente`.
  `/vehiculo/delete/{id}` y `/vehiculo/deleteporpatente/{patente}` (que solo activan o
  desactivan) responden 404 si el vehículo no existe o es de otra agencia, en vez de
  200 `false`. Renombrar esas rutas queda para la Fase 4 (`docs/pendientes.md`).
- **Evidencia:** `Repository/VehiculoRepository.java:18` (`deleteByPatente`), y
  `ON DELETE CASCADE` de imágenes (`db/01-schema.sql:38`, `Entity/Imagenxvehiculo.java:23`).
- **Dominio:** los vehículos no se borran (D10).
- **Decisión:** Q17 sobre imágenes.

## Errores, convenciones y base técnica

### E1. Excepciones atrapadas y datos a medias — Media
- **Evidencia:** `try/catch` que devuelve `false` y usa `System.err`:
  `ChoferService.java:41-83`, `ClienteService.java:42-83`, `EmpresaService.java:33-60`,
  `VehiculoService.java:85-92`, `ViajeService.java:129-136`. `ClienteService.save` no es
  `@Transactional` (`:40-41`). La prueba 03 de `docs/pruebas.md` deja una persona sin
  chofer.
- **Dominio:** `CLAUDE.md`: no atrapar excepciones para ocultarlas; `@Transactional` en
  escrituras de varias tablas.
- **Decisión:** el plan no lo ubica. ¿Va en la Fase 2 junto con el manejo global de
  errores (E2)?

### E2. Sin manejo global de errores; códigos HTTP incorrectos — Media (resuelto)
- **Resuelto (Fase 2, paso 1):** `Exception/ManejadorDeErrores.java` responde con
  `ProblemDetail` en español; "no existe" da 404 y un error no previsto da 500 sin
  detalles internos. Quedan los controllers que atrapan la excepción y responden
  `false` (E1, B1) y el borrado de vehículos (B3), que se tratan aparte.
- **Evidencia:** no hay `@ControllerAdvice`. `ResourceNotFoundException` termina en 500
  (prueba 29). `VehiculoService.java:30,37` lanza `RuntimeException` (500 en vez de
  404); `VehiculoController.java:49-59` responde 200 `false` para un vehículo
  inexistente. Se mezclan `ResponseStatusException` y `ResourceNotFoundException`.
- **Dominio:** `CLAUDE.md`: `ResourceNotFoundException` si algo no existe.
- **Decisión:** formato de error de la API (por ejemplo, `ProblemDetail` de Spring).

### E3. Base en `utf8` (3 bytes) — Media
- **Evidencia:** `db/01-schema.sql:4-5` (`utf8`, que en MySQL es `utf8mb3`). Texto
  pegado de WhatsApp con emojis en observaciones fallaría al guardar (no verificado).
- **Dominio:** los datos llegan por WhatsApp (`dominio.md:233-236`).
- **Decisión:** ¿pasar a `utf8mb4` en la V1 de Flyway? Hoy es gratis porque no hay datos
  reales (D18).

### E4. Un controller recibe una entidad — Baja
- **Evidencia:** `Controller/VehiculoController.java:44` (`@RequestParam TiposVehiculo`).
- **Dominio:** `CLAUDE.md`: la API recibe y devuelve DTOs.
- **Decisión:** ninguna.

### E5. Diferencias menores entre SQL, entidades y DTOs — Baja
- **Evidencia:**
  - Mayúsculas de base y tablas (ya en `CLAUDE.md`).
  - `Usuario.contrasenia` con largo 60 y `VARCHAR(255)` en SQL (`Entity/Usuario.java:24`,
    `db/01-schema.sql:180`).
  - `DomicilioDto` no tiene latitud ni longitud (`Dto/DomicilioDto.java:19-27` contra
    `Entity/Domicilio.java:37-41`).
  - `RendicionesxchoferDto` repite `@Getter`/`@Setter` con `@Data` (`:15-17`).
  - `EmpresaService.save` devuelve `false` sin explicación si falta el domicilio
    (`:35,55`); `EMPRESAS.CUIT` no es único (prueba 12 duplica la empresa).
- **Dominio:** —
- **Decisión:** Q18 sobre unicidad de CUIT.

### E6. Datos de prueba inconsistentes — Baja
- **Evidencia:** `db/04-datos-prueba.sql`: domicilio de otra agencia (ver A5); clientes 4 y
  5 comparten domicilio con el chofer 1 y la empresa 1 (`:55-56`); factura repetida
  (`:64-65`); saldos de choferes cargados a mano (`:39-41`); total de la rendición 1
  (19.900) que no coincide con sus viajes (`:82`); nombres de agencias en `:3-5`.
- **Dominio:** `CLAUDE.md`: nada real en los datos de prueba.
- **Decisión:** confirmar que los nombres de agencias de `:3-5` no son datos reales.
  ¿Se corrigen los datos de prueba cuando se armen los tests (Fase 1), aunque cambien
  las capturas actuales?

### E7. No hay tests — Baja (por ahora)
- **Evidencia:** solo `src/test/.../TripServiceApplicationTests.java:9-11`
  (`contextLoads`); `pom.xml` no tiene Flyway ni Testcontainers.
- **Dominio:** D19.
- **Decisión:** la del plan: si se quita `mysql.version` del `pom.xml`.

## Preguntas de negocio (no están definidas)

Q1. ¿Cómo se crea el primer dueño de una agencia nueva, si solo el dueño crea usuarios?
¿Quién da de alta una agencia?

Q2. Personas: ¿un pasajero puede no tener DNI? Si no lo tiene, ¿cómo se evita cargar
dos veces al mismo cliente dentro de una agencia? (Por agencia, nunca entre agencias.)
**Respuesta (D30):** el DNI es opcional; evitar el duplicado queda para la búsqueda de
clientes de la Fase 4.

Q3. El dueño también hace viajes: ¿tiene ficha de chofer, saldo y rendiciones como
cualquiera, o sus viajes no generan saldo?
**Respuesta (D36):** sus viajes generan saldo como los de cualquiera; marcarlos rendidos como formalidad queda pendiente.

Q4. ¿El admin puede hacer rendiciones? ¿Un admin que es chofer puede hacer la suya?
(**ABIERTO** en `dominio.md:57,74,198`.)
**Respuesta (D36):** por ahora no, tampoco la suya; se revisa después del MVP.

Q5. Con tramos: ¿un viaje está "rendido" cuando se rindió el tramo de un chofer, o
cuando se rindieron todos? Define qué se bloquea para editar.
**Respuesta (D36):** cada chofer rinde su parte; el viaje figura rendido cuando rindieron todos.

Q6. Si cobra la agencia en un viaje compartido, ¿cómo se reparte la comisión entre
los choferes? La regla de "el que factura asume la comisión" (`dominio.md:167-168`)
está escrita para el caso en que cobra el chofer.
**Respuesta (D34):** la asume el que factura; se puede repartir a mano entre los tramos.

Q7. ¿Qué pasa si la factura la emite la agencia y el pago lo recibe el chofer (o al
revés)? ¿Qué combinaciones de "quién factura" y "quién cobra" existen?
**Respuesta (D33):** todas menos "factura la agencia y cobra el chofer".

Q8. Número de factura: ¿formato (punto de venta y número, letra A/B/C)? ¿Puede
repetirse entre choferes, ya que cada uno factura con su CUIT?
**Respuesta (D33):** texto libre (casi siempre los últimos 3 dígitos) y se puede repetir.

Q9. Alta rápida: `pantallas.md` pide solo pasajero, fecha, hora, zonas y empresa, pero
hoy importe y medio de pago son obligatorios. ¿Se pueden dejar vacíos importe, comisión
y medio de pago hasta completar el viaje? ¿Cuál hora es obligatoria, la de búsqueda o la
de llegada? **Respuesta (D32).**

Q10. Zona horaria: ¿se guarda en UTC y se muestra en hora argentina? (**ABIERTO**,
`dominio.md:231`.) **Respuesta (D31):** todo en horario de Argentina.

Q11. Valores de tipo de viaje y de medio de pago. Transiciones permitidas entre estados.
(**ABIERTO**, `dominio.md:125-126`.) **Respuesta parcial (D32):** los valores; las
transiciones, en la Fase 3.5.

Q12. Al pasar del cuaderno al sistema, cada chofer tiene un saldo pendiente. ¿Se carga
como un movimiento inicial, o se arranca con todos rendidos?
**Respuesta (D36, D38):** se arranca en cero; si hace falta, un movimiento manual de saldo inicial.

Q13. ¿Qué viajes entran en una rendición: `FINALIZADO` y `CANCELADO_CON_COSTO`
cobrados? ¿Y un viaje cobrado por el chofer (él debe la comisión) aunque la empresa
todavía no le haya pagado? (**ABIERTO**, `dominio.md:194-195`.)
**Respuesta (D36):** FINALIZADO y CANCELADO_CON_COSTO; si el pagador ya pagó o no, no importa.

Q14. Cómo se anula o corrige una rendición (**ABIERTO**, `dominio.md:196-197`).
**Respuesta (D38):** no se edita: se anula con fecha, autor y motivo y lo que tenía vuelve a quedar pendiente; lo rendido no se edita (Fase 3.5).

Q15. ¿Puede existir una rendición sin viajes (por ejemplo, un pago a cuenta)?
**Respuesta (D36):** sí, para compensar.

Q16. Comisión: ¿puede ser mayor que el importe del viaje? ¿Puede ser negativa?
**Respuesta (D33):** va de 0 al importe, inclusive.

Q17. ¿Las fotos de un vehículo se pueden borrar, o también se dan de baja?

Q18. ¿El CUIT de una empresa es único dentro de la agencia? ¿El DNI de un chofer?
**Respuesta parcial (D30):** el DNI de una persona es único por agencia. El CUIT queda
para cuando se toquen las empresas.

Q19. Ventana de 2 meses del admin: ¿se cuenta por la fecha del viaje o por la de carga?
¿Aplica también a rendiciones y a saldos (que pueden arrastrar viajes más viejos)?

## Orden de arreglo propuesto

Sigue `docs/plan.md` sin saltear fases. Lo marcado con **(decidir)** cambia el plan o
el orden y necesita tu aprobación.

### Fase 1. Red de seguridad (sin cambiar comportamiento)
1. Revisar `application.properties` (S6) y pasar las credenciales a variables de entorno.
2. Flyway con V1 = esquema actual, incluido el procedure. **(decidir)** si la V1 ya usa
   `utf8mb4` (E3), y si los datos de prueba van como migración solo para tests o como
   carga de Testcontainers.
3. Testcontainers con MySQL 8.4 y decisión sobre `mysql.version` (E7).
4. Tests que congelan el comportamiento actual, incluidos los casos ⚠ de
   `docs/pruebas.md`. Agregar tests que confirmen o descarten V6, V7, A3 (`findByDni`
   con DNI vacío) y U2.
5. Orden estable (V15, P7).
6. GitHub Actions.
7. **(decidir)** adelantar S4 (una línea, no cambia respuestas). **(decidir)** corregir
   los datos de prueba (E6, A5).

### Fase 2. Seguridad y aislamiento
1. Login real y `SecurityConfig` con autenticación (S1, S2). Formato de errores y
   `@ControllerAdvice` (E2), porque 401, 403 y 404 tienen que salir bien desde el
   principio.
2. S4 si no se adelantó.
3. Registro de usuarios solo para el dueño, con el alta inicial resuelta (S3, Q1).
4. `IDSISTEMA` desde el usuario autenticado (A2); filtro por agencia en todas las
   consultas (A1, A4, A6) con prueba de concepto de `@TenantId`; validación de agencia
   en las referencias (A5).
5. Domicilios propios por ficha, sin deduplicar entre agencias (A3).
6. DTOs de respuesta sin datos de más; quitar `findall`/`getall` sin paginar (S5).
7. **(decidir)** quitar el borrado de viajes y de vehículos (V1, B3), en vez de esperar a
   la Fase 3.5.
8. **(decidir)** errores silenciosos y estados (E1, B1, B2, E4).
9. Tests de aislamiento entre agencias y de permisos por rol.

### Fase 3. Modelo nuevo (en el orden del plan)
1. Cuenta global y membresía (U1, U2). Necesita Q3.
2. `PERSONAS` con agencia; quitar `CHOFERXSISTEMA` (A3, U3). Necesita Q2 y Q18.
3. Viaje con tramos, pagador, factura y cobro (V4, V5, V8, V9, V10, V14, P6). Necesita
   Q6 a Q9, Q11 y Q16.
4. Movimientos de saldo y rendiciones, con los tres ejemplos de `docs/dominio.md` como
   tests escritos primero (P1 a P5). Necesita Q4, Q5, Q12 a Q15.
5. Auditoría de cambios y bloqueo de lo rendido (V2, V3, V6). Necesita la decisión de V3.
6. Reasignación con historial (V12).
7. Direcciones sugeridas con copia en el viaje (V11).
8. Ventana de 2 meses para admins. Necesita Q19.

La zona horaria (V13, Q10) conviene decidirla antes de la Fase 3.3, porque cambia cómo
se guardan las fechas del viaje nuevo.

### Fase 4 en adelante
Sin hallazgos nuevos: los endpoints de listas con filtros y las pantallas parten del
modelo de la Fase 3.
