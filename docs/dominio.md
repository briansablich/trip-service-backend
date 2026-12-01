# ==============  revisar y ver todo esto ============================ #
# ==================================================================== #
# Reglas de negocio

"Hoy" describe lo que se ve en el código y el SQL. Lo marcado con **COMPLETAR**
lo tiene que definir el dueño del proyecto.

## Sistema

Hoy: casi todos los datos pertenecen a un sistema (`IDSISTEMA`). La patente es
única por sistema, igual que el email de usuario. Una persona puede ser chofer
una sola vez y cliente una sola vez en cada sistema.

- COMPLETAR: ¿qué representa un sistema? (una agencia, un dueño, una flota)
- COMPLETAR: ¿un chofer puede trabajar en varios? Existen `CHOFERES.IDSISTEMA` y
  la tabla `CHOFERXSISTEMA`: ¿cuál vale?

## Usuarios y roles

Hoy: roles OWNER, ADMIN y CHOFER. Un usuario puede estar vinculado a un chofer.

- COMPLETAR: qué puede ver y hacer cada rol.

## Viajes

Hoy: tiene chofer y cliente (ambos opcionales), importe, comisión, fecha y hora,
medio de pago, número de factura, indicador de pagado y varios domicilios ordenados.

Estados: `SIN_ASIGNAR` (inicial en SQL), `ASIGNADO`, `FINALIZADO`, `CANCELADO`,
`CANCELADO_CON_COSTO`.

- COMPLETAR: cambios de estado permitidos (de cuál a cuál).
- COMPLETAR: qué datos son obligatorios en cada estado.
- COMPLETAR: qué significa "pagado" (¿pagó el cliente? ¿se le pagó al chofer?).
- COMPLETAR: valores posibles de tipo de viaje y medio de pago.
- COMPLETAR: zona horaria en la que se guardan las fechas.

## Comisiones

Hoy: `comision` es un importe que se guarda en cada viaje.

- COMPLETAR: cómo se calcula (porcentaje o fijo; según chofer, cliente o tipo).
- COMPLETAR: quién la cobra a quién.
- COMPLETAR: cuánto corresponde en `CANCELADO_CON_COSTO`.
- COMPLETAR: un ejemplo con números.

## Rendiciones

Hoy: una rendición es de un chofer y agrupa viajes de ese chofer. Un viaje puede
estar en una sola rendición. El total llega en el pedido.

- Se tiene que poder rendir eligiendo viaje por viaje.
- COMPLETAR: qué estados de viaje se pueden rendir.
- COMPLETAR: fórmula del total, según el medio de pago.
- COMPLETAR: un ejemplo con números.
- COMPLETAR: ¿se puede anular o editar una rendición?

## Saldo del chofer

Hoy: existe el campo `saldo`; no se encontró lógica que lo actualice.

- COMPLETAR: qué significa un saldo positivo y uno negativo.
- COMPLETAR: qué operaciones lo modifican.

## Bajas

Hoy: choferes, clientes, empresas y vehículos cambian de estado en vez de borrarse;
los viajes se borran.

- COMPLETAR: qué se puede borrar de verdad.
