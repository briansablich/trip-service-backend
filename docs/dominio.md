# Reglas de negocio

Define cómo funciona el negocio. Si el código y este documento se contradicen,
manda este documento (o se pregunta). Lo marcado como **ABIERTO** todavía no está
decidido: preguntar, no inventar.

Fuente: entrevista con el desarrollador (12/2026), basada en la operación real de
una agencia de viajes con choferes independientes.

## Glosario

| Término | Significado |
|---|---|
| Sistema / agencia | Un negocio independiente (`IDSISTEMA`). Sus datos no se cruzan con los de otro. |
| Dueño | Persona a cargo de la agencia. Uno por sistema. |
| Admin / despachador | Empleado del dueño que carga y asigna viajes. |
| Chofer | Conductor independiente, con auto propio, que toma viajes voluntariamente. |
| Empresa | Quien contrata viajes en forma recurrente (clínica, hotel). Casi siempre paga con factura y a plazo. |
| Cliente | Pasajero. Puede pertenecer a una empresa (paciente, personal) o ser un particular que paga por su cuenta. |
| Pagador | Quien paga el viaje: una empresa o un cliente particular. |
| Reserva | Viaje agendado con uno o varios días de anticipación. |
| Viaje de momento | Viaje pedido para ya; se busca un chofer cercano. |
| Tramo | Parte de un viaje: ida, vuelta, parada previa (ej. laboratorio). |
| Comisión | Importe que se queda la agencia. Normalmente 20 % del total del viaje. |
| Rendición | Liquidación entre la agencia y un chofer que deja su saldo en cero. |
| Saldo | Lo que la agencia le debe al chofer, o él a la agencia, desde la última rendición. |

## Sistema (agencia)

- Cada agencia usa un `IDSISTEMA` distinto y son completamente independientes: misma
  base de datos, ningún dato compartido ni visible entre agencias.
- Hoy hay una sola agencia, pero el diseño debe permitir vender el sistema a otras.
- Un mismo chofer o auto puede trabajar para dos agencias. Cada agencia tiene **su
  propio registro** del chofer y del vehículo; no se reconocen entre sí.
- El chofer ve sus agencias con **una sola cuenta** (email y contraseña globales). No
  acepta invitaciones: cuando una agencia lo da de alta con el email de su cuenta, la
  agencia le aparece sola. Si todavía no tiene cuenta, se crea una y se le avisa.
  La vinculación se hace por email verificado, nunca comparando DNI o patentes, y el
  chofer puede ocultar una agencia de su lista.
- La agencia nunca ve a qué otras agencias pertenece el chofer.
- El sistema (`IDSISTEMA`) sale siempre del usuario autenticado, nunca del cuerpo del
  pedido.
- Cada agencia tiene sus propias personas (nombre y DNI de choferes y clientes). El
  DNI es opcional y, si está, no se repite dentro de la agencia (D30).

## Usuarios y roles

Tres roles. Todos los cambios de datos del viaje guardan **fecha y autor**.

| | Dueño | Admin | Chofer |
|---|---|---|---|
| Cantidad por sistema | 1 | varios | muchos (~200, unos 20 activos) |
| Cargar y asignar viajes | sí | sí | no (en el MVP) |
| Modificar importe y comisión | sí | sí | no |
| Modificar viaje ya realizado | sí, salvo rendido | sí, salvo rendido | no |
| Hacer rendiciones | sí | no, por ahora (D36) | no |
| Crear usuarios y asignar roles | **sí, el único** | no | no |
| Crear otros admins | sí | no | no |
| Historia visible | completa | **solo los últimos 2 meses** | solo la propia |
| Borrar viajes | no (se cancelan) | no | no |

- El dueño también hace viajes como chofer y debe poder anotarlos; en esos casos la
  comisión no importa (se puede dejar en 0).
- El chofer entra al sistema en el MVP. Ve **solo sus viajes y su saldo**, con
  importe y comisión de cada uno. Si la empresa le paga al dueño, ve el importe que
  le corresponde a él. Nunca ve viajes ni saldos de otros choferes. De un viaje
  compartido ve los datos comunes y el nombre del otro chofer, pero no su importe ni el
  total (D34).
- Aceptar o rechazar un viaje desde la app del chofer: **futuro**, no en el MVP.
- Los clientes particulares y los pasajeros de empresas no entran al sistema.
- Un **admin puede ser también chofer**: es común que quien queda a cargo cuando el
  dueño no está sea un chofer. Se le asigna el rol ADMIN en su membresía y conserva su
  ficha de chofer: hace viajes, tiene saldo y sus rendiciones son normales. Solo el
  dueño puede dar o quitar el rol.
- Por ahora el admin no hace rendiciones, tampoco la suya (D36); se revisa después del
  MVP.
- El chofer con varias agencias entra a una **pantalla principal** con sus próximos
  viajes ordenados por día, de todas las agencias juntas, indicando a cuál pertenece
  cada uno. Además puede elegir una agencia (desplegable) para ver el detalle de sus
  viajes hechos y su saldo con esa agencia. Los saldos y rendiciones nunca se suman
  entre agencias.

## Empresas y clientes

- La empresa es quien contrata y casi siempre paga. Tiene muchos clientes (pacientes
  que se repiten todos los meses, y a veces personal de la empresa).
- Un cliente puede no estar ligado a ninguna empresa y pagar él mismo el viaje. No
  necesita campos especiales.
- Las direcciones **nunca son definitivamente fijas**: se guardan como valor
  sugerido y se pueden modificar (una empresa se puede mudar). Cada viaje guarda la
  dirección usada en ese momento, para que cambiar la ficha no altere viajes
  pasados.
- Los datos de pacientes pueden revelar información de salud: tratarlos como datos
  sensibles (no loguear, no exponer de más).

## Viajes

Un viaje es la unidad comercial. Tiene:

- **Pagador:** una empresa o un cliente particular.
- **Pasajero** (cliente), día, hora de búsqueda y hora de llegada a destino.
- **Zona o barrio** de origen y destino (referencia, no dirección) y la dirección
  concreta cuando se asigna.
- **Tramos:** uno o más (ida, vuelta, parada previa). Cada tramo tiene chofer,
  origen, destino y su parte del importe. Ver "Tramos".
- **Importe total** y **comisión** (importe).
- **Factura:** si lleva factura, número (texto libre, casi siempre los últimos 3
  dígitos; se puede repetir entre choferes), si **ya está hecha o falta**, y quién la
  emite (normalmente el chofer; para algunas empresas, la agencia).
- **Cobro:** si el pagador ya pagó, fecha de cobro y quién cobró (agencia o chofer).
  Si factura la agencia, no cobra el chofer; las demás combinaciones existen (D33).
- **Observaciones** libres.
- Estado.

### Estados

`SIN_ASIGNAR` (inicial), `ASIGNADO`, `FINALIZADO`, `CANCELADO`, `CANCELADO_CON_COSTO`.

- Una reserva puede estar `SIN_ASIGNAR` hasta cerca de la hora de búsqueda. Es común
  confirmar el chofer la noche anterior, y los viajes cortos o baratos se asignan
  sobre la hora.
- Se puede **reasignar** el chofer (por ejemplo si le pasa algo yendo a buscar al
  pasajero). Conservar quién estuvo asignado y cuándo.
- Los viajes **no se borran**: se pasan a `CANCELADO`.
- `CANCELADO_CON_COSTO` se cobra igual que un viaje hecho (mismas formas de pago); la
  comisión es editable y puede ser 0.
- Un viaje `FINALIZADO` se puede modificar, salvo lo que ya está **rendido**: el tramo
  del chofer que rindió, y el viaje entero si rindió el chofer que factura. Las
  observaciones se pueden cambiar siempre (D39).
- Cambios de estado permitidos: ver la tabla de D39. No hay más estados por ahora.
- Un tramo puede llevar el nombre de un chofer que no está en el sistema (alta rápida).
  Solo un chofer del sistema puede facturar o cobrar el viaje (D39).
- Tipo de viaje: reserva o de momento. Medio de pago: efectivo, transferencia, tarjeta o
  cuenta corriente (D32).
- **Alta rápida:** se carga con el pasajero, el pagador, el día, la hora de búsqueda y,
  para el origen y el destino, la zona o la dirección; el resto se completa después. Es
  clave en los momentos de alta demanda y tiene que ser flexible. La hora de llegada casi
  siempre queda vacía (D32).

### Tramos

- Un viaje de ida y vuelta es un solo viaje con dos tramos. Los tramos pueden tener
  choferes distintos (viaje compartido).
- El precio de cada tramo es el mismo si el destino es el mismo. Si el pasajero vuelve
  a otra dirección, el precio puede cambiar.
- Si hay una parada previa (laboratorio), el importe se divide en tres tramos según
  distancia y demora.
- Si solo se hace un tramo, cada chofer cobra su parte aunque la factura la haya hecho
  el otro (ver ejemplo 2).
- Los arreglos entre dos choferes que comparten viaje se anotan en observaciones. El
  sistema **no** registra plata entre choferes; solo controla lo de cada chofer con la
  agencia. La excepción es el tilde **"pagado"** de cada tramo: el chofer de ese tramo
  ya recibió su parte del chofer que cobró. No mueve el saldo; lo marcan el dueño o el
  admin (D34).
- Un viaje de un solo tramo le pasa todo el importe. Con varios, las partes suman el
  importe del viaje cuando están todas cargadas.
- El chofer ve los viajes en que tiene un tramo: los datos comunes, el nombre del chofer
  de cada tramo, y el importe y la comisión solo de los suyos; no ve el importe total.

### Precios

Hoy el importe lo pone el dueño o el admin en cada viaje y puede variar según el
cliente. Los precios viven en Google Docs, sin ser completos. Una tarifa por
empresa/cliente o zona es posible a futuro (ver `docs/vision.md`); por ahora el
importe se carga a mano.

## Comisiones

- Es un **importe por viaje**, que fija el dueño o el admin. Lo habitual es el 20 %
  del total, pero puede variar en cada viaje.
- Se calcula sobre el total del viaje, sin descontar peajes, combustible ni otros costos.
- Solo el dueño y los admins pueden cambiarla, y cada cambio deja fecha y autor.
- En viajes del dueño, no importa (puede ser 0).
- Va de 0 al importe del viaje, inclusive (D33).

### Quién cobra y cómo se genera el saldo

La factura la hace un chofer (o, para algunas empresas, la agencia). El pago llega a
uno de los dos:

| Quién cobra | Efecto en el saldo |
|---|---|
| El chofer (empresa le paga directo, o efectivo) | El chofer **debe** la comisión a la agencia: saldo a favor de la agencia. |
| La agencia (la empresa le paga al dueño) | La agencia **debe** a cada chofer su parte neta (importe de sus tramos menos comisión): saldo a favor del chofer. |

- Cuando dos choferes comparten un viaje y uno factura, **el que factura asume toda
  la comisión** y le paga el neto al otro (menos movimiento de dinero). Vale también si
  cobra la agencia. El dueño o el admin pueden repartirla a mano entre cualquiera de los
  tramos (D34).
- El saldo no se guarda como un número suelto: se calcula sumando los movimientos
  desde la última rendición.
- Hay más casos de saldo a favor del chofer que de la agencia.

### Ejemplos reales

1. **Berazategui–Centro, ida y vuelta.** Factura 151.000, comisión 30.200 (20 %). El
   chofer facturó y cobra la empresa. Pendiente de cobro y sin rendir: cuando cobre,
   debe 30.200 a la agencia.
2. **Morón–Centro, ida y vuelta, el chofer A hizo solo la ida.** Factura 146.000
   (la hizo A), comisión 29.200, la asume A. A le transfirió al chofer B (vuelta)
   58.400, que es la mitad del neto (146.000 − 29.200 = 116.800; ÷ 2).
3. **Paternal–Centro, solo ida, la empresa le paga al dueño.** El chofer anota
   23.500 a su favor: es su parte neta, ya sin comisión.

## Rendiciones

- Es dejar el saldo de un chofer en cero. Hoy se calcula a mano barriendo el cuaderno
  desde la última rendición y anotando "rendido en tal fecha".
- No tiene frecuencia fija: cada chofer a su ritmo (semanal, mensual, o cuando junta
  saldo). Se liquida en efectivo o por transferencia, y se compensa contra lo
  pendiente del otro lado.
- Es **de un chofer** y se hace eligiendo viaje por viaje.
- El **total lo calcula el sistema** desde los movimientos; nunca llega del pedido.
- Cada chofer rinde su parte una sola vez. Lo rendido **no se puede modificar** (D39).
- Cobrado y rendido son independientes (D7). Entran los viajes `FINALIZADO` y
  `CANCELADO_CON_COSTO`; si el pagador ya pagó o no, no importa (D36).
- En un viaje compartido, cada chofer rinde su parte por separado (D36).
- Puede no tener viajes, para compensar.
- No se edita: se anula con fecha, autor y motivo, y sus viajes y movimientos vuelven a
  quedar pendientes (D38). Lo rendido no se edita (D39).
- La hace solo el dueño (D36).

## Saldo del chofer

- Positivo: la agencia le debe al chofer.
- Negativo: el chofer le debe a la agencia.
- Lo modifican: viajes cobrados por la agencia (suma la parte neta), viajes cobrados
  por el chofer (resta la comisión), y rendiciones (lo dejan en cero).
- Cuenta con quién **cobra**, no con si ya se cobró: si no se indica, cobra el que
  factura (D35).
- El que cobra debe toda la comisión del viaje, aunque esté repartida entre los tramos;
  si cobra otro chofer, con la agencia no hay movimiento (D36).
- Se calcula, no se guarda. Arranca en cero; el saldo del cuaderno, los pagos a cuenta y
  los ajustes van como movimientos manuales, con motivo y autor (D38).
- Si cobra la agencia, el chofer ve en el viaje lo que le corresponde y la comisión en 0,
  como en el cuaderno (D37).
- Los viajes del dueño también generan saldo.

## Avisos al cliente

- Se debe poder enviar al cliente (pasajero) los datos de su viaje: chofer, vehículo
  y patente, hora de búsqueda, origen y destino. Por ahora puede ser manual y luego
  automático; **ABIERTO:** canal (WhatsApp, SMS u otro) y qué dispara el aviso.
- Cada aviso queda registrado: viaje, texto, fecha, quién lo mandó y resultado.
- No se incluye el teléfono del chofer mientras se mantenga la regla de que choferes y
  pasajeros no intercambian números.
- Un aviso puede revelar información de salud (destino: una clínica). Tratarlo como dato sensible.

## Auditoría

- Todo cambio de un dato de viaje guarda **fecha y autor**, y se puede consultar el
  historial (qué cambió, quién y cuándo) (D40).
- El chofer ve el historial de sus viajes, solo de lo que ve en el viaje (D40).
- Las rendiciones guardan fecha y autor.

## Bajas

- Nada de lo comercial se borra: viajes se cancelan; choferes, clientes, empresas y
  vehículos cambian de estado.

## Fechas y zona horaria

- La operación es en Argentina (`America/Argentina/Buenos_Aires`).
- Todo se guarda y se muestra en horario de Argentina (D31).

## Canales de entrada (contexto)

- Los viajes llegan casi siempre por WhatsApp (reservas y de momento); pocos por
  llamada. Los datos (dirección, teléfono, nombre) vienen en mensajes reenviados.
- Hoy las anotaciones están en un cuaderno físico, con una hoja por día. Columnas:
  hora de llegada, cliente, chofer, zona de origen, destino, hora de búsqueda,
  empresa, factura, observaciones, comisión, importe final. Se tilda la factura
  cuando el chofer ya la hizo y la envió.
