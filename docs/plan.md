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
Una rama y un pedido por paso. Al terminar cada paso, mostrar el resultado y esperar
aprobación antes del siguiente.
1. Credenciales de la base por variables de entorno (`DB_USER`, `DB_PASSWORD`). Quitar
   el `System.out` y el hash impreso en `UsuarioService` (S4, no cambia respuestas).
2. Corregir los datos de prueba (E6, A5) y volver a capturar la referencia.
3. Flyway: V1 = esquema actual, incluido el procedure, en `utf8mb4`.
4. Testcontainers con MySQL 8.4; decidir si se quita `mysql.version` del `pom.xml`.
5. Tests que congelan el comportamiento actual, incluidos los casos marcados en
   `docs/pruebas.md`. Más tests que confirmen o descarten V6, V7, A3 (`findByDni` con
   DNI vacío) y U2.
6. Orden estable (V15, P7).
7. GitHub Actions: en cada pull request y en cada push a `main`.
Los scripts `capturar` y `comparar` se retiran cuando existan los tests del paso 5. Hecho en el paso 5,
con la colección `pruebas-manuales`.

## Fase 2. Seguridad y aislamiento
Sobre el modelo actual (un usuario, una agencia, un rol); la membresía es la Fase 3.1.
Un paso por rama, cada uno con sus tests.
1. Formato de errores con `ProblemDetail` y códigos HTTP correctos (E2).
2. Login real con JWT (JJWT, D22) y `SecurityConfig` que exija autenticación. Registro
   de usuarios solo para el dueño; alta de agencia y primer dueño (D23). Email único
   global. Guía de alta de agencia.
3. `IDSISTEMA` siempre desde el usuario autenticado, nunca del cuerpo. Filtrar por
   sistema en todas las consultas (evaluar `@TenantId`), validar la agencia de las
   referencias y reemplazar el procedure por JPQL. Tests: una agencia no ve datos de otra.
4. Permisos por rol (D11, D24). Tests: cada rol solo ve lo suyo.
5. Respuestas sin datos personales de más y sin listas completas sin paginar (S5);
   domicilio propio por ficha (A3); quitar el borrado físico de viajes y vehículos
   (V1, B3). Persona reutilizada solo si ya es chofer o cliente de la agencia con ese
   DNI; nuevas rutas `/empresa/getpage` y `/vehiculo/getpage`.

Errores silenciosos y estados (E1, B1, B2, E4) se corrigen cuando la Fase 3 toque cada
servicio.

## Fase 3. Modelo nuevo (según `docs/dominio.md`)
Cada punto con sus tests, escritos primero cuando hay plata de por medio.
1. Cuenta global y membresía por agencia; rol ADMIN independiente de la ficha de chofer.
   Login con agencia, cambio de agencia, baja de membresías y nomenclatura de rutas
   nuevas (D28, D29).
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