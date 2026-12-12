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
  - Los tests del email de recupero usan Mailpit (ver "Invitación por email").
- [ ] Borrar las filas viejas de `SESIONES` (anuladas o vencidas) cada tanto.

## Datos y reglas

- [x] Las consultas no filtran por sistema (`@TenantId`, Fase 2, paso 3).
- [ ] La rendición no calcula el total ni valida el estado del viaje.
- [ ] `ChoferService.save` atrapa excepciones y puede dejar datos a medias.
- [ ] `Chofer.estado` es `false` por defecto en Java y `TRUE` en SQL.
- [x] Los filtros por fecha usan UTC (todo en horario de Argentina, D31).
- [x] Desempate en `/viaje/findpage` (`findAllByOrderByFechahoraviajeDescIdDesc`).
- [x] Orden estable de `viajesIds` y de `findAll`/`findByChofer` en rendiciones.
- [x] Respuestas sin datos personales de más y sin listas completas sin paginar (S5).
- [x] Domicilio propio por ficha; persona reutilizada solo dentro de la agencia (A3).
- [x] Sin borrado físico de viajes ni de vehículos (V1, B3).
- [ ] Renombrar las rutas `DELETE .../deleteporid` y `/vehiculo/delete...`, que solo
  activan o desactivan, y la ruta de cancelar viajes (Fase 4, junto con las pantallas).
- [x] Alta de cliente repetido deja un domicilio suelto: `ClienteService` sin
  transacción (E1, Fase 3, paso 2).
- [ ] Alta de un chofer o cliente que ya existe en la agencia (mismo DNI) responde 500;
  debería ser 409.
- [ ] CUIT de empresa único por agencia (la otra mitad de Q18; hoy se duplica, E5).
- [ ] Orden declarado en las otras listas de viajes (por chofer, cliente, empresa y entre
  fechas). Hoy salen por id sin garantía; se resuelve en la Fase 4.

## Modelo de datos (según `docs/dominio.md`)

- [x] Cuenta global + membresía por agencia (V5, D28).
- [x] `PERSONAS` con `IDSISTEMA` y DNI único por agencia; sin `CHOFERXSISTEMA` (V6, D30).
- [ ] Evitar cargar dos veces al mismo pasajero sin DNI: búsqueda de clientes antes del
  alta (Q2, Fase 4).
- [x] Tramos por viaje (chofer, origen, destino, parte del importe, comisión) (D34).
- [x] Rendición de un viaje compartido: cada chofer rinde su parte (D36).
- [ ] Comisión de un viaje compartido que factura la agencia o sin factura: si no se
  reparte a mano, queda sin repartir entre los tramos (D34). Si cobra la agencia, ese
  viaje no se puede rendir hasta repartirla (D36). Ver si conviene una regla.
- [x] Pagador del viaje: empresa o cliente particular (D32).
- [x] Factura: con/sin factura, hecha o falta, quién la emite (D33).
- [x] Cobro: cobrado, fecha de cobro, quién cobró; separado de "rendido" (D33).
- [x] Saldo calculado y total de rendición calculado; rendición por viaje y chofer (D36).
- [x] Movimientos manuales (ajuste, pago a cuenta, saldo inicial) y anular una rendición
  (D38).
- [ ] Listar todos los movimientos de un chofer (también los rendidos): hoy el saldo
  muestra solo los pendientes y la rendición sus ids.
- [ ] Viajes del dueño: marcarlos rendidos como formalidad, para que no queden como
  pendientes (Q3).
- [ ] Lista de choferes con su saldo (pantalla A9): hoy el saldo se pide de a un chofer
  (`/choferes/{id}/saldo`). Con las listas de la Fase 4.
- [x] Bloqueo de lo rendido y cambios de estado permitidos (D39).
- [x] Chofer sin alta en el sistema: nombre en el tramo (D39).
- [x] Historial de cambios de los viajes (fecha, autor, qué cambió); el chofer ve el de
  sus viajes, solo de lo que puede ver (D40).
- [ ] Historial de los cambios de clientes, choferes y empresas (hoy solo viajes).
- [ ] El front pasa a `POST /viajes` y `PUT /viajes/{id}`; después se quita
  `/viaje/guardar`.
- [ ] Reasignación de chofer con historial.
- [ ] Direcciones sugeridas en cliente/empresa y copia en el viaje.
- [ ] **Alta rápida con dirección nueva** (prioridad, a revisar con la Fase 3.7 o antes):
  hoy el viaje solo puede usar una dirección ya guardada (la del cliente, la de la
  empresa), referida por su id. El despachador tiene que poder escribir una dirección
  nueva en el mismo alta. El alta rápida es clave en los momentos de alta demanda y tiene
  que ser flexible: para el origen y el destino alcanza con la zona o la dirección (D32).
- [ ] Admin limitado a los últimos 2 meses; solo el dueño asigna roles.
- [ ] El chofer edita sus datos personales él mismo: teléfono, email, domicilio y
  vehículo (pantalla C6). Más adelante, foto del vehículo. Fase 4.
- [ ] Datos mínimos para dar de alta un chofer en el sistema (para que pueda facturar o
  cobrar). Por definir.
- [x] Rol ADMIN en la membresía, independiente de la ficha de chofer (D28).
- [ ] Bloquear o desbloquear una cuenta entera sin tocar la base (hoy `USUARIOS.ACTIVO`
  se cambia a mano).
- [ ] Renombrar los endpoints viejos según D29 (todos juntos).
- [ ] **Invitación por email al registrar un usuario** (acordado; se hace cuando haya
  envío de emails). Reemplaza la parte de D14 "no acepta invitaciones": registrarlo como
  decisión nueva y actualizar `dominio.md`.
  - El dueño carga email, rol y ficha, sin contraseña, y siempre recibe la misma
    respuesta ("usuario creado, se le envió una invitación"): nunca sabe si el email ya
    tenía cuenta (D3). Hoy responde 409 en ese caso (D28), y eso lo revela.
  - Se crea la membresía pendiente y se manda un email con un enlace. Con cuenta: entra
    con su contraseña y acepta. Sin cuenta: elige su contraseña (esto verifica el email).
  - Hasta aceptar no entra a esa agencia; en `/miembros` figura como pendiente.
  - Sí se informa lo que el dueño ya ve en su agencia: email ya miembro de ella o ficha
    que ya tiene usuario.
  - Falta definir el proveedor de email (SMTP, SendGrid, SES...) y sus credenciales.
  - **Pruebas de emails con Mailpit** (acordado): un contenedor de Mailpit en
    Testcontainers como servidor SMTP de los tests, y los tests leen por su API el email
    recibido (destinatario, asunto, enlace) para seguir el enlace. Vale para la invitación,
    la verificación de email y el recupero de contraseña. Nada sale a un servidor real.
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