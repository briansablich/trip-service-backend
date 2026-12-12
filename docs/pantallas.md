# Pantallas

Qué pantallas tiene el sistema y qué muestra cada una. Es la base para el diseño y el
frontend. Lo que el frontend tiene que respetar y no se ve en la API está en "Notas
para el front", al final; se completa en cada paso. Las reglas de negocio están en `docs/dominio.md`. El borrador anterior está
en `docs/pantallas/boceto-pantallas.xlsx` (reemplazado por este documento).

## Principios

- **Celular primero.** El despachador y el dueño usan principalmente el celular. Se
  diseña para el celular y la versión de PC aprovecha el espacio extra.
- **Una sola web adaptable**, no dos aplicaciones ni dos juegos de pantallas. Cada
  pantalla se define una vez y tiene una variante de celular y una de PC (ver tabla al final).
- **Tarjetas con clave y valor** en vez de tablas. En PC las listas pueden verse como tabla.
- **Un viaje, una tarjeta.** Hora, pasajero, zona de origen y destino, chofer y estado
  de un vistazo; el resto en el detalle.
- **Estado con color y con texto** (no solo color).
- **Lista y detalle en el mismo lugar:** tocar una tarjeta abre el detalle y se edita ahí.
  El alta usa el mismo formulario.
- **Alta rápida:** al crear un viaje se piden solo los datos mínimos (pasajero, fecha,
  hora, zona de origen, destino, empresa). El resto se completa después, porque los
  pedidos llegan por WhatsApp con datos a medias.
- **Orden y filtros por fecha** en todas las listas; el backend los recibe como
  parámetros (orden ascendente o descendente, desde, hasta).
- Un viaje **rendido** se muestra bloqueado (sin botón de editar).
- El admin ve solo los últimos 2 meses (aplica a todas las listas y búsquedas).

## Navegación

**Dueño y admin** (barra inferior en el celular, menú lateral en PC):
Hoy · Viajes · Pendientes · Choferes · Más (rendiciones, clientes, empresas,
vehículos, usuarios, perfil).

**Chofer:** Próximos · Historial · Saldo · Mi vehículo · Perfil.

Quien tiene varias agencias (chofer) las elige en un **selector** arriba; la pantalla
Próximos junta las de todas. Un admin que también es chofer tiene un interruptor
**"Modo chofer"** para ver lo suyo.

## Todos los usuarios

| # | Pantalla | Contenido |
|---|---|---|
| T1 | Ingreso | Email y contraseña. Si tiene varias agencias, elige una (o entra a la vista unificada, en el caso del chofer). |
| T2 | Mi perfil | Datos propios, cambio de contraseña, cerrar sesión. Para el chofer: ocultar una agencia. |

## Dueño y admin

| # | Pantalla | Contenido y acciones |
|---|---|---|
| A1 | **Hoy** (pantalla principal) | Tarjetas de viajes del día elegido (hoy por defecto, mañana, otra fecha). Filtros rápidos: Todos, Sin asignar, Asignados, Finalizados. Contador de viajes sin asignar, destacados. Botón **+ Viaje** siempre visible. |
| A2 | **Viajes** (búsqueda) | Pestañas: Hoy, Mañana, Reservas, Buscar. Filtros: fechas, estado, chofer, empresa, cliente, con/sin factura, cobrado o no. Orden por fecha. Incluye cancelados. |
| A3 | **Detalle de viaje** | Datos en clave y valor: pasajero, fecha y hora, origen y destino (zona y dirección), pagador, tramos con chofer y parte, importe total, comisión, factura (con/sin, número, hecha o falta, quién la emite), cobro (cobrado, fecha, quién cobró), observaciones, estado. Acciones: Editar, Asignar o reasignar, Emitir, Avisar al cliente, Cancelar. Sección **Historial de cambios** (qué, quién, cuándo). Bloqueado si está rendido. |
| A4 | **Nuevo / editar viaje** | Formulario corto con lo mínimo y un "Más datos" desplegable (tramos, importe, comisión, factura, observaciones). Comisión sugerida al 20 %, editable. |
| A5 | **Asignar chofer** (panel) | Lista de choferes activos con su saldo y si ya tienen viajes ese día. Sirve también para reasignar (queda el historial de quién estuvo asignado). Más adelante: sugerencia por cercanía. |
| A6 | **Emitir viaje** (panel) | Dos pasos. 1) **Publicar:** genera el texto del viaje, sin datos personales del pasajero, para copiar o compartir a los grupos de WhatsApp y que alguien lo tome. 2) **Pasar datos al chofer:** una vez asignado, genera el texto con lo que necesita para hacerlo (hora, direcciones, nombre del pasajero), **sin el teléfono del pasajero**. Manual por ahora; más adelante, automático. |
| A7 | **Avisar al cliente** (panel) | Texto con chofer, vehículo y patente, hora, origen y destino; se puede editar antes de enviar. Es opcional (en viajes de momento no se avisa). Cada aviso queda registrado. |
| A8 | **Pendientes** | Pestañas **Facturas por hacer** y **Cobros por cobrar**. Orden y filtro por fecha, empresa y chofer. Se marca desde la tarjeta: factura hecha, cobrado (con fecha). |
| A9 | **Choferes** | Lista con saldo de cada uno, ordenable. Filtros por estado. |
| A10 | Detalle de chofer | Datos, vehículo, saldo y su composición, viajes, rendiciones. Alta y edición. Dar o quitar el rol de admin (solo el dueño). |
| A11 | **Rendiciones** | Lista, filtrable por chofer y fechas. |
| A12 | **Nueva rendición** | Paso a paso: elegir chofer → ver sus viajes pendientes y elegir cuáles → total **calculado por el sistema** → confirmar, con forma de liquidación (efectivo o transferencia) y fecha. |
| A13 | Detalle de rendición | Viajes incluidos, total, fecha, autor. No se edita. |
| A14 | **Clientes** | Lista, detalle, alta y edición. Empresa opcional (un particular no tiene). Dirección sugerida editable. |
| A15 | **Empresas** | Lista, detalle, alta y edición. Dirección sugerida editable. Sus clientes. |
| A16 | **Vehículos** | Lista, detalle (datos, fotos, choferes que lo usan), alta y edición. |
| A17 | **Usuarios y roles** (solo dueño) | Lista de miembros de la agencia con su rol. Alta de usuarios, dar o quitar admin. |

## Chofer

| # | Pantalla | Contenido y acciones |
|---|---|---|
| C1 | **Próximos** (principal) | Sus próximos viajes ordenados por día, de **todas** sus agencias, con la agencia indicada en cada tarjeta. |
| C2 | Detalle de viaje (solo lectura) | Fecha y hora, origen y destino, importe, comisión y **su parte**. Sin teléfono del pasajero. Si cobra la agencia, ve el importe que le corresponde. |
| C3 | **Historial** | Viajes hechos. Selector de agencia y filtro por fechas. |
| C4 | **Saldo** | Saldo con la agencia elegida y sus movimientos. Nunca suma entre agencias. |
| C5 | Rendiciones | Lista y detalle de sus rendiciones. |
| C6 | **Mi vehículo** | Ver y editar los datos permitidos, entre ellos la foto. Si comparte vehículo con otro chofer, ambos lo ven. |

El chofer no marca nada de cobro ni de factura (lo hace el admin o dueño; puede cambiar
a futuro).

## Celular y PC

| Pantalla | Celular | PC |
|---|---|---|
| Hoy y listas | Tarjetas apiladas, filtros en chips | Tabla con columnas, o tarjetas en cuadrícula |
| Detalle | Pantalla completa, clave y valor | Panel lateral junto a la lista |
| Alta y edición | Pantalla completa, secciones plegables | Formulario en dos columnas en un panel |
| Asignar, emitir, avisar | Hoja que sube desde abajo | Ventana modal |
| Navegación | Barra inferior | Menú lateral |
| Hoy | Un día por vez | Hoy y mañana lado a lado |
| Rendiciones | Paso a paso | Todo en una vista |
| Botón + Viaje | Flotante | En la barra superior |

## Notas para el front

Reglas que salen de los pasos del backend y que las pantallas tienen que respetar. La
API las controla igual (responde 400 con el motivo), pero el formulario debería evitar
el error antes de mandar. Se agregan en cada paso; la decisión de cada una está en
`docs/decisiones.md`.

### Errores de la API
- Todos los errores llegan con el mismo formato (RFC 9457): `title`, `status`,
  `detail` e `instance`. El `detail` está en español y pensado para mostrarse al usuario
  tal cual (por ejemplo, "Faltan datos del viaje: fecha, horaBusqueda."). Conviene un
  solo componente de aviso para todos.
- 400: dato inválido; el `detail` dice qué corregir. 409: conflicto (por ejemplo, un DNI
  que ya existe en la agencia, D30). 401: sin sesión o vencida: volver al ingreso.
  403: el rol no puede hacer eso: no ofrecer la acción en vez de mostrar el error.
- 404 también cuando el dato es de otra agencia o de otro chofer: no hay que
  distinguirlo de "no existe".
- Un 500 no trae detalles: mensaje genérico y reintentar.

### Observaciones de diseño
- Los campos de texto con valores fijos (tipo de viaje, medio de pago, quién emite,
  quién cobró) son selectores, nunca texto libre: la API rechaza otros valores.
- Como al editar se manda el viaje completo, el formulario tiene que partir del viaje
  leído y devolverlo entero; si no, se pierden tramos o direcciones.
- Las respuestas del chofer traen campos vacíos a propósito (importe total, partes de
  otros): reutilizar la misma tarjeta del viaje para el chofer, pero ocultando lo vacío.

### Fechas y horas (D31)
- Todo en horario de Argentina. El día del viaje (`fecha`) y las horas
  (`horaBusqueda`, `horaLlegada`) llegan sin huso: se muestran tal cual, sin convertir.
- Los instantes (creación, vencimiento de los tokens) llegan con huso
  (`2026-06-15T12:30:00-03:00`).

### Alta y edición del viaje (A1, A4; D32)
- Obligatorios: pasajero, pagador, día, hora de búsqueda, y para el origen y el destino
  la zona **o** la dirección (no las dos). El resto (importe, comisión, medio de pago,
  tipo, tramos, hora de llegada) se completa después.
- Pagador: una empresa **o** un cliente, nunca los dos. Conviene proponer la empresa
  del pasajero, o el pasajero si es particular, y dejar cambiarlo.
- Direcciones del viaje: la de orden 1 es el origen, la de orden más alto el destino y
  las del medio, paradas. Al editar se mandan todas: las que faltan se borran.
- Por ahora solo se elige una dirección ya guardada; escribir una nueva en el alta está
  pendiente (ver `pendientes.md`). El alta rápida tiene que ser flexible: es la pantalla
  más usada en los momentos de mucha demanda.
- Valores fijos: tipo `RESERVA` o `DE_MOMENTO`; medio de pago `EFECTIVO`,
  `TRANSFERENCIA`, `TARJETA` o `CUENTA_CORRIENTE`.
- Sin estado, el viaje empieza `SIN_ASIGNAR`; al editar sin estado, queda el que tenía.
- Editar manda el viaje completo (también tramos y direcciones), no solo lo que cambió.
- Usar las rutas nuevas: `POST /viajes` (201) y `PUT /viajes/{id}` (200). Las dos
  devuelven el viaje guardado, con los nombres: no hace falta pedirlo de nuevo.
  `/viaje/guardar` se va a quitar.

### Estados y bloqueo de lo rendido (A3, A4; D39)
- El selector de estado ofrece solo los permitidos desde el actual:
  - `SIN_ASIGNAR`: `ASIGNADO`, `CANCELADO`.
  - `ASIGNADO`: `SIN_ASIGNAR`, `FINALIZADO`, `CANCELADO`, `CANCELADO_CON_COSTO`.
  - `FINALIZADO`: `ASIGNADO`, `CANCELADO_CON_COSTO`.
  - `CANCELADO_CON_COSTO`: `FINALIZADO`, `CANCELADO`.
  - `CANCELADO`: `SIN_ASIGNAR`.
- `ASIGNADO` pide chofer en algún tramo. Conviene pasarlo a `ASIGNADO` solo al elegir el
  chofer, sin que el despachador tenga que cambiar el estado aparte.
- Lo rendido se muestra en solo lectura:
  - el tramo del chofer que ya rindió;
  - el viaje entero si rindió el que factura (o, sin factura, el que cobra);
  - si rindió otro, además: estado (solo entre `FINALIZADO` y `CANCELADO_CON_COSTO`) y
    quién cobra; y las comisiones, si el que rindió es el que cobra.
- Las observaciones se editan siempre.
- Cada tramo trae `rendido` (su chofer ya rindió); el viaje trae `rendido` cuando
  rindieron todos. Con eso y quién factura y cobra, el front sabe qué bloquear.
- Si igual llega un 400, trae el motivo ("El tramo 2 ya está rendido: no se puede
  cambiar.", "...(cambió: fecha, horaBusqueda)."): mostrarlo tal cual, con la opción de
  ir a la rendición para anularla (solo el dueño).

### Factura y cobro (A3, A8; D33)
- Sin "lleva factura", los campos de número, emisor y "hecha" se ocultan o se vacían.
- El número de factura es texto libre; casi siempre se escriben los últimos 3 dígitos.
- Emisor y quien cobró: la agencia o un chofer. Si es un chofer, se elige entre los
  choferes de los tramos del viaje; si es la agencia, no se elige chofer.
- **Si factura la agencia, no puede cobrar un chofer:** esa opción no se ofrece.
- **Quién cobra** y **cobrado** son dos cosas (D35). Quién cobra se puede elegir siempre,
  antes del cobro; vacío quiere decir "el que factura" y conviene mostrarlo así ("Cobra:
  el que factura (Juan Pérez)"). Cobrado es el tilde con su fecha; sin el tilde no se
  pide fecha. La fecha de cobro puede faltar.
- Comisión entre 0 y el importe del viaje. La sugerencia del 20 % es solo del front.
- `rendido` solo se muestra (sale de las rendiciones): no se edita. Un viaje rendido se
  muestra bloqueado.

### Tramos (A3, A4, C2; D34)
- El viaje ya no tiene `chofer`: cada tramo tiene el suyo. La tarjeta muestra el chofer
  de cada tramo (o "sin asignar").
- Un viaje sin tramos se guarda con uno sin chofer. Lo normal es un tramo; "Más datos"
  permite agregar vuelta o parada previa.
- Los tramos van numerados desde 1, sin saltos. Sin zonas propias, se muestran las del
  viaje.
- Con un solo tramo no se pide su importe ni su comisión: lleva los del viaje.
- Con varios: las partes tienen que sumar el importe del viaje cuando están todas.
  Conviene mostrar cuánto falta repartir.
- Comisión con varios tramos: si no se toca, la asume el tramo del chofer que factura.
  Se puede repartir a mano; entonces la suma tiene que dar la comisión del viaje (los
  que quedan vacíos valen 0).
- Tilde **"pagado"** por tramo: solo se ofrece si el viaje lo cobró un chofer y en los
  tramos de los **otros** choferes. Lo marca el dueño o el admin.
- **Chofer sin alta** (D39): en el selector de chofer del tramo, si el nombre no está,
  dejar escribirlo y mandarlo como `choferSinAlta` (sin `chofer`). Es clave para el
  alta rápida: no obliga a dar de alta al chofer. Mostrarlo distinto (por ejemplo "sin
  alta") y ofrecer cambiarlo por uno del sistema cuando exista.
- Un chofer sin alta no factura ni cobra: no ofrecerlo en "quién factura" ni en "quién
  cobra". Tampoco tiene saldo ni rendiciones.

### Historial de cambios (A3, C2; D40)
- `GET /viajes/{id}/cambios` (paginado, del más nuevo al más viejo): cada cambio trae
  `fecha`, `autor` (id y email), `campo`, `antes` y `despues`, como texto.
- `campo` es el nombre del dato en la API, `direcciones`, `tramo N: dato` o `alta`.
  Conviene una tabla de nombres para mostrarlos en castellano ("Hora de búsqueda",
  "Tramo 2: chofer") y agrupar los cambios con la misma fecha y autor como una sola
  edición.
- Las referencias vienen por id (choferes, pasajero, pagador, direcciones): el front
  arma el nombre con lo que ya tiene o lo pide. El historial no copia nombres.
- El alta (`campo: "alta"`) da la fecha y el autor de creación del viaje. Los viajes
  cargados antes de este cambio no tienen historial.
- El chofer ve el historial de sus viajes, sin los importes que no ve en el viaje.

### Saldo del chofer (A9, A10, C4; D36)
- `GET /choferes/{id}/saldo` trae el saldo y la lista de viajes pendientes de rendir con
  lo que cada uno suma o resta. La ficha del chofer ya no trae `saldo`.
- También trae `movimientos`: los manuales sin rendir (saldo inicial, pago a cuenta,
  ajuste), que suman al saldo. Mostrarlos junto a los viajes, con tipo, fecha, motivo y,
  si hay, el viaje.
- Positivo: la agencia le debe al chofer. Negativo: el chofer le debe a la agencia.
  Conviene decirlo con palabras ("La agencia le debe $ 23.500" / "Debe a la agencia
  $ 30.200") además del signo y el color.
- `cobra` de cada viaje, visto desde ese chofer: `AGENCIA`, `EL_CHOFER` u `OTRO_CHOFER`
  (en ese caso el importe es 0: se arreglan entre choferes).
- Un viaje con `falta` (quién cobra, el importe o la comisión de su tramo) no suma al
  saldo: mostrarlo marcado, con lo que falta y un acceso a editar el viaje.
- Solo entran viajes finalizados o cancelados con costo; los demás no aparecen.
- El chofer ve solo su saldo. La lista de choferes con saldo (A9) todavía no existe: se
  pide de a uno.

### Rendiciones (A11 a A13, C5; D36)
- Nueva rendición: **solo el dueño**; al admin no se le ofrece. Partir del saldo del
  chofer: se eligen viajes de sus pendientes. Los que tienen `falta` no se pueden elegir.
- El total lo calcula el sistema: el front puede mostrar la suma de lo elegido como
  adelanto, pero el que vale es el de la respuesta. Total negativo: el chofer le paga a
  la agencia; positivo: la agencia le paga al chofer.
- Se pide la forma de pago (efectivo o transferencia; puede quedar vacía, por ejemplo con
  total 0) y observaciones. Una rendición sin viajes es válida (para compensar).
- `POST /rendiciones` responde 201 con la rendición creada (id, fecha, total, autor,
  viajes). Si un viaje no se puede rendir, 400 con el motivo y no se guarda nada.
- El detalle muestra fecha, autor (email), forma de pago y total. Las rendiciones
  anteriores al sistema nuevo no tienen autor ni forma de pago.
- En un viaje compartido cada chofer rinde su parte: el viaje figura `rendido` recién
  cuando rindieron todos; al chofer se le muestra rendido cuando rindió la suya.
- La ruta vieja `/rendicionxchofer/guardar` ya no existe; las consultas
  `/rendicionxchofer/...` siguen hasta renombrarlas (D29).
- La rendición también puede llevar movimientos manuales (`movimientos`: sus ids), por
  ejemplo un pago a cuenta para compensar.

### Movimientos manuales y anulación (A10, A12, A13; D38)
- Cargar un movimiento: **solo el dueño**, desde el detalle del chofer o su saldo. Tipo
  (selector: saldo inicial, pago a cuenta, ajuste), importe, motivo obligatorio, fecha
  (hoy por defecto) y, opcional, un viaje del chofer.
- El signo es el del saldo, y es fácil confundirlo: mejor pedir la dirección con palabras
  ("La agencia le paga / El chofer paga") y mandar el importe con el signo que
  corresponde. Un pago a cuenta de la agencia al chofer es negativo.
- Un movimiento no se edita ni se borra: para corregirlo se carga otro. Conviene que la
  pantalla lo diga antes de confirmar.
- Anular una rendición: **solo el dueño**, desde su detalle, con motivo obligatorio y una
  confirmación. `PUT /rendiciones/{id}/estado` con `{"estado": "ANULADA", "motivo"}`.
  Sus viajes y movimientos vuelven a pendientes y el saldo cambia: avisarlo.
- Una rendición anulada se sigue mostrando, marcada como anulada, con fecha, autor y
  motivo de la anulación. No se puede anular dos veces ni volver a vigente.

### Lo que ve el chofer (C1 a C3; D34, D37)
- Ve los viajes en que tiene algún tramo, también los compartidos.
- Si cobra la agencia, en sus tramos ve lo que le corresponde (ya sin comisión) y la
  comisión en 0, como en el cuaderno (D37). Si cobra él, ve su parte y la comisión.
- No recibe el importe total del viaje (llega vacío). La comisión que recibe es la
  suya: la de sus tramos, o 0.
- De los tramos de otros choferes solo recibe el orden, el nombre del chofer y las
  zonas; importe, comisión y "pagado" llegan vacíos. La pantalla no tiene que mostrar
  esos campos vacíos como "0".

## Pendiente de definir

- **ABIERTO:** qué datos del vehículo puede editar el chofer (sugerencia: fotos,
  color y observaciones; no patente ni tipo).
- **ABIERTO:** formato exacto de los textos de "Emitir" para los grupos de WhatsApp.
- **ABIERTO:** si un viaje "emitido" necesita un estado propio o alcanza con una marca.
- **Fuera del MVP:** mapa en el detalle del viaje, sugerencia de chofer por cercanía,
  envío automático, aceptar o rechazar viaje por el chofer.
