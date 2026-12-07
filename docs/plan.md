# Plan

Orden de trabajo. Cada tarea va en su rama y es chica. No saltear fases sin hablarlo.
Mientras no haya datos reales, el esquema se puede recrear. Desde que los haya, solo
con migraciones nuevas (Flyway), sin editar las ya aplicadas.

## Fase 0. Auditoría (solo lectura)
- Entregar `docs/auditoria.md`: hallazgos entre base, entidades, DTOs y código, con
  severidad, evidencia (archivo y línea), lo que dice `docs/dominio.md` y la decisión
  necesaria.
- Proponer el orden de arreglo. No cambiar código.

## Fase 1. Red de seguridad
- Flyway: la migración V1 es el esquema actual.
- Testcontainers con MySQL 8.4 (decidir si se quita `mysql.version` del `pom.xml`).
- Tests que congelan el comportamiento actual de los GET y de las escrituras
  principales. Reemplazan a `scripts/pruebas` y a la colección manual.
- Orden estable en `/viaje/findpage` y en las rendiciones.
- Credenciales de la base por variables de entorno (`DB_USER`, `DB_PASSWORD`).
- GitHub Actions: compilar y correr tests en cada push y pull request.

## Fase 2. Seguridad y aislamiento
- Login real y `SecurityConfig` que exija autenticación.
- Dejar de imprimir el hash de la contraseña.
- `IDSISTEMA` siempre desde el usuario autenticado, nunca del cuerpo.
- Filtrar por sistema en todas las consultas (evaluar `@TenantId`).
- Tests: una agencia no ve datos de otra; cada rol solo ve lo suyo.

## Fase 3. Modelo nuevo (según `docs/dominio.md`)
Cada punto con sus tests, escritos primero cuando hay plata de por medio.
1. Cuenta global y membresía por agencia; rol ADMIN independiente de la ficha de chofer.
2. `PERSONAS` con sistema; quitar `CHOFERXSISTEMA`.
3. Viaje con tramos, pagador (empresa o cliente), factura y cobro.
4. Movimientos de saldo y rendiciones. Primero tests con los tres ejemplos de
   `docs/dominio.md`.
5. Auditoría de cambios y bloqueo de lo rendido.
6. Reasignación de chofer con historial.
7. Direcciones sugeridas con copia en el viaje.
8. Ventana de 2 meses para admins.

## Fase 4. MVP operativo
- Endpoints de listas con filtros y orden por fecha.
- Pantallas de `docs/pantallas.md`.
- Pendientes (facturas y cobros), emitir viaje, avisar al cliente.

## Fase 5. Después
Lo de `docs/vision.md`, etapa 3.