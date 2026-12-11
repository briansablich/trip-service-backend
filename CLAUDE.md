# Trip Service

Backend de gestión de viajes: choferes, vehículos, clientes, empresas, comisiones
y rendiciones. Java 25, Spring Boot 4.2, MySQL 8, MapStruct, Lombok, Maven.

## Documentación

- Reglas de negocio: `docs/dominio.md`. Leerlo antes de tocar viajes, comisiones,
  saldos, rendiciones, usuarios o roles. Si una regla falta o dice ABIERTO, preguntar:
  no inventarla.
- Visión y etapas del producto: `docs/vision.md`.
- Decisiones ya tomadas y su motivo: `docs/decisiones.md`. No contradecirlas; si hay
  que cambiar una, proponerlo y agregar una decisión nueva.
- Plan y orden de trabajo: `docs/plan.md`. No saltear fases.
- Pantallas: `docs/pantallas.md`.
- Tareas y problemas conocidos: `docs/pendientes.md`.
- Pruebas antes y después de un cambio: `docs/pruebas.md`.
- Instalación: `README.md`.

## Comandos (Git Bash; en PowerShell usar `.\mvnw.cmd`)

- Compilar: `./mvnw clean compile`
- Tests: `./mvnw test` (necesita Docker corriendo; usan un MySQL 8.4 descartable,
  no la base local)
- Levantar: `./mvnw spring-boot:run` (puerto 8080; la base está en el puerto 3307;
  necesita `JWT_CLAVE`, ver `README.md`)

## Cambios grandes (versiones, reorganizaciones, refactors)

Correr `./mvnw clean test` antes y después. Los tests congelan las respuestas de
los `GET` y las escrituras principales (detalle en `docs/pruebas.md`). Si una respuesta
cambia a propósito, regenerar las referencias y mostrar su diff; nunca regenerarlas
para que un test pase sin entender por qué cambió.
Una tarea que cambie código no debe mezclarse con una actualización de versiones.

## Pruebas automáticas

- Todo cálculo de importes, comisiones o saldos tiene tests con los ejemplos de
  `docs/dominio.md`, escritos antes del código.
- Las reglas de aislamiento entre agencias y de permisos por rol tienen tests.
- Los tests que necesitan base usan Testcontainers (MySQL real, no una base en memoria).
- Los tests de la API extienden `PruebaApi`; los demás de integración, `PruebaIntegracion`
  (un solo contexto y un solo contenedor para todos).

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
- Todo endpoint nuevo lleva `@PreAuthorize` con una constante de `Config/Permisos` y una
  fila en la tabla de `PermisosTests` (el test falla si falta). Lo que el chofer solo
  puede ver si es suyo se filtra en el servicio con `Permisos` (D27).

Parte del código existente no cumple estas convenciones. Seguirlas en lo nuevo y
no corregir lo viejo fuera del alcance de la tarea.

## El negocio en pocas líneas

Agencia de viajes con choferes independientes. Los viajes (reservas o de momento)
los paga una empresa o un cliente particular. La agencia se queda una comisión
(importe por viaje, normalmente 20 %). Cada tanto se hace una **rendición** con cada
chofer para dejar su saldo en cero. Detalle y ejemplos en `docs/dominio.md`.

Reglas que no se pueden romper:
- Un viaje rendido no se modifica. Nada se borra: los viajes se cancelan.
- Todo cambio de un viaje guarda fecha y autor.
- El saldo y el total de una rendición los calcula el sistema, no llegan en el pedido.
- El chofer solo ve sus propios viajes y saldo; el admin solo ve los últimos 2 meses.
- Solo el dueño crea usuarios y asigna roles.

## Hacia dónde va el producto

Contexto para decidir, no tareas a hacer ahora (detalle en `docs/vision.md`):
- Uso principal: despachadores (el dueño y empleados); después, choferes (unos 200,
  de los cuales unos 20 son los principales); el pasajero recibe solo avisos.
- Previstos: reservas, geolocalización, despacho por cercanía (primero sugerido al
  despachador), datos detallados del servicio, mensajes automáticos al pasajero y
  que el chofer no vea el teléfono del pasajero.
- Frontend: web para el despachador y los administradores; para el chofer, pensada
  primero para el celular.

## Reglas críticas

- Multi-sistema: cada dato pertenece a un sistema (`IDSISTEMA`), que sale del token
  del usuario, nunca del cuerpo (D26). Hibernate filtra solo con `@TenantId`:
  - Una entidad nueva con `IDSISTEMA` lleva `@TenantId` como las demás (campo `agencia`
    más la relación `idsistema` de solo lectura) y su mapper ignora los dos al recibir.
  - El SQL nativo y los procedures **no** se filtran: no usarlos para datos de agencias.
  - Editar por id y las referencias del cuerpo se verifican con `VerificadorDeAgencia`.
  - `Usuario` y `Membresia` no se filtran (el login busca por email antes de saber la
    agencia, y el cambio de agencia lee otras membresías de la cuenta). Al listar las
    membresías de una agencia, filtrar a mano con la agencia del token (D28).
- Rutas nuevas con la nomenclatura de D29 (español, recursos en plural, la acción en el
  método HTTP).
- El esquema se define en las migraciones de Flyway
  (`src/main/resources/db/migration/`) y `ddl-auto=none`. Si cambia una entidad, agregar
  una migración nueva; nunca editar una ya aplicada.
- IMPORTANTE: no ejecutar scripts ni migraciones contra ninguna base sin confirmación.
- No subir credenciales al repositorio.
- Datos de pasajeros (teléfonos, direcciones, ubicaciones) son datos personales: no
  loguearlos ni devolverlos de más en la API.
  - Hoy la base solo tiene datos de prueba. Nada real (nombres, DNI, teléfonos,
  direcciones de pasajeros) va a `db/04-datos-prueba.sql` ni a ningún archivo del repo.
- Desde que haya datos reales, los cambios de esquema son solo migraciones nuevas; no
  se editan las ya aplicadas.

## Cuidados

- El SQL crea las tablas en mayúsculas (`tripServiceDB`) y las entidades usan
  minúsculas (`tripservicedb`). En Windows funciona; en Linux o Docker falla, por eso
  el contenedor de los tests usa `--lower-case-table-names=1`.
- `pom.xml` fija `mysql.version` en 9.2.0 porque el driver 26.x de Spring Boot 4.2
  no soporta MySQL 8.0. Con MySQL 8.4 o superior se puede quitar.

## Cómo trabajar una tarea

1. Leer lo que corresponda de `docs/` y el código involucrado.
2. Proponer un plan corto y esperar aprobación antes de cambiar código si la tarea
   toca reglas de negocio, el esquema o la seguridad.
3. Hacer cambios chicos, en una rama por tarea; no mezclar con actualizaciones de versiones.
4. Si cambia el comportamiento, mostrar qué tests cambiaron y el diff de las respuestas
   de referencia.
5. Si algo del negocio no está definido, preguntar.

## Antes de dar una tarea por terminada

Correr `./mvnw clean compile` y los tests que correspondan, y mostrar el resultado.
Si algo no se pudo verificar, decirlo.
