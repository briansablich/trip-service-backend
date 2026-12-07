# Pantallas

Qué pantallas tiene el sistema y qué muestra cada una. Es la base para el diseño y el
frontend. Las reglas de negocio están en `docs/dominio.md`. El borrador anterior está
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

## Pendiente de definir

- **ABIERTO:** qué datos del vehículo puede editar el chofer (sugerencia: fotos,
  color y observaciones; no patente ni tipo).
- **ABIERTO:** formato exacto de los textos de "Emitir" para los grupos de WhatsApp.
- **ABIERTO:** si un viaje "emitido" necesita un estado propio o alcanza con una marca.
- **Fuera del MVP:** mapa en el detalle del viaje, sugerencia de chofer por cercanía,
  envío automático, aceptar o rechazar viaje por el chofer.
