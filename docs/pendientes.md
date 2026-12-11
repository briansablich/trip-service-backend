# Pendientes

## Notas propias

- En imagen de vehículo, chequear el número de orden antes de agregar; si ya hay
  imagen, asignar el siguiente número.
- Falta agregar la lógica de ID SISTEMA en todo.
- Configurar variables de entorno `DB_USER` y `DB_PASSWORD`.
- Se tiene que poder hacer una rendición eligiendo por viaje.
- (01/2026) Faltan probar saves de usuario. Chequear bien los get de rendiciónxchofer
  y rendiciónxviaje (probablemente armar más métodos).

## Seguridad

- [x] `/usuario/loguear` ignora el resultado y responde 201 aunque falle.
- [x] `SecurityConfig` permite todas las peticiones (JWT, Fase 2, paso 2).
- [x] `UsuarioService.registrarUsuario` imprime el hash de la contraseña.
- [ ] Límite de intentos de login (fuerza bruta).
- [ ] Cambiar la contraseña propia y recuperar la contraseña olvidada.
- [ ] Borrar las filas viejas de `SESIONES` (anuladas o vencidas) cada tanto.

## Datos y reglas

- [x] Las consultas no filtran por sistema (`@TenantId`, Fase 2, paso 3).
- [ ] La rendición no calcula el total ni valida el estado del viaje.
- [ ] `ChoferService.save` atrapa excepciones y puede dejar datos a medias.
- [ ] `Chofer.estado` es `false` por defecto en Java y `TRUE` en SQL.
- [ ] Los filtros por fecha usan UTC.
- [x] Desempate en `/viaje/findpage` (`findAllByOrderByFechahoraviajeDescIdDesc`).
- [x] Orden estable de `viajesIds` y de `findAll`/`findByChofer` en rendiciones.
- [x] Respuestas sin datos personales de más y sin listas completas sin paginar (S5).
- [x] Domicilio propio por ficha; persona reutilizada solo dentro de la agencia (A3).
- [x] Sin borrado físico de viajes ni de vehículos (V1, B3).
- [ ] Renombrar las rutas `DELETE .../deleteporid` y `/vehiculo/delete...`, que solo
  activan o desactivan, y la ruta de cancelar viajes (Fase 4, junto con las pantallas).
- [ ] Alta de cliente repetido deja un domicilio suelto: `ClienteService` sin
  transacción (E1, Fase 3).
- [ ] Orden declarado en las otras listas de viajes (por chofer, cliente, empresa y entre
  fechas). Hoy salen por id sin garantía; se resuelve en la Fase 4.

## Modelo de datos (según `docs/dominio.md`)

- [x] Cuenta global + membresía por agencia (V5, D28).
- [ ] `PERSONAS` con `IDSISTEMA`; quitar `CHOFERXSISTEMA` (duplica `CHOFERES.IDSISTEMA`).
- [ ] Tramos por viaje (chofer, origen, destino, parte del importe).
- [ ] Pagador del viaje: empresa o cliente particular.
- [ ] Factura: con/sin factura, hecha o falta, quién la emite.
- [ ] Cobro: cobrado, fecha de cobro, quién cobró; separado de "rendido".
- [ ] Movimientos de saldo; saldo calculado; total de rendición calculado.
- [ ] Auditoría de viajes (fecha, autor, qué cambió) y bloqueo de viajes rendidos.
- [ ] Reasignación de chofer con historial.
- [ ] Direcciones sugeridas en cliente/empresa y copia en el viaje.
- [ ] Admin limitado a los últimos 2 meses; solo el dueño asigna roles.
- [ ] **Pregunta:** qué datos de su vehículo puede editar el chofer (pantalla C6). Hoy
  solo lo ve.
- [x] Rol ADMIN en la membresía, independiente de la ficha de chofer (D28).
- [ ] Bloquear o desbloquear una cuenta entera sin tocar la base (hoy `USUARIOS.ACTIVO`
  se cambia a mano).
- [ ] Renombrar los endpoints viejos según D29 (todos juntos).
- [ ] Alta de chofer por email de cuenta, sin invitación (verificar email; aviso al chofer).
  Hasta entonces, registrar un email que ya tiene cuenta responde 409 (D28).
- [ ] Consulta de próximos viajes del chofer entre agencias (cruza `IDSISTEMA`, con pruebas).
- [ ] Registro de avisos enviados al cliente (DTOs de mensaje, plantilla, estado de envío).

## Base técnica

- [x] Migraciones con Flyway.
- [x] Tests con Testcontainers.
- [ ] Unificar mayúsculas de tablas y base entre SQL y entidades.
- [x] Reemplazar el procedure `GetViajesRendidos` por una consulta JPQL (V4).
- [x] Manejo global de errores (`ProblemDetail`).
- [ ] Validaciones de los pedidos.
- [ ] Paquetes por módulo.
- [ ] Actualizar a MySQL 8.4
- [x] GitHub Actions: compilar y correr tests en cada pull request y push a `main`.
- [x] Reemplazar `scripts/pruebas` y la colección manual por tests automáticos.