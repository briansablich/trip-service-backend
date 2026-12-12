# Decisiones

Registro de decisiones tomadas y por qué. Se agrega al final; no se reescribe el
pasado (si algo cambia, se agrega una decisión nueva que reemplaza a la anterior).

## D1. Una base de datos para todas las agencias
Un solo esquema, columna `IDSISTEMA` en cada tabla. El sistema sale del usuario
autenticado. Se evalúa `@TenantId` de Hibernate y pruebas que demuestren que una
agencia no ve datos de otra. Una base por agencia solo si un cliente lo exige.

## D2. Cuenta global y membresía por agencia
Una persona tiene una sola cuenta (email, contraseña). Una membresía dice a qué
agencia pertenece y con qué rol, y a qué chofer corresponde. El chofer que trabaja en
varias agencias elige en cuál entrar.

## D3. Agencias aisladas, sin reconocimiento mutuo
Cada agencia tiene sus propios registros de personas, choferes y vehículos. Solo
los une la cuenta del chofer (ver D14).

## D4. Quién cobró, no "comisión negativa"
Cuando la empresa le paga a la agencia en vez de al chofer, no se usa una comisión
negativa: se registra quién cobró el viaje. De eso sale el saldo.

## D5. Un viaje con tramos
El viaje es la unidad comercial (pagador, importe, comisión, factura, cobro). Los
tramos (ida, vuelta, parada previa) llevan chofer y su parte. Permite viajes
compartidos entre dos choferes.

## D6. La plata entre choferes no se modela
Los arreglos entre choferes que comparten un viaje se anotan en observaciones. El
sistema controla solo lo de cada chofer con la agencia. Se reevalúa si crece.
**Reemplazada en parte por D34:** cada tramo lleva un tilde "pagado" que solo registra
que su chofer ya recibió su parte del chofer que cobró.

## D7. Dos estados separados: cobrado y rendido
"Cobrado" = el pagador pagó (con fecha). "Rendido" = ya se liquidó al chofer. Hoy un
solo "pagado" mezcla ambos.

## D8. Saldo calculado, no guardado
El saldo de un chofer es la suma de sus movimientos desde la última rendición. El total
de una rendición lo calcula el sistema.

## D9. Lo rendido no se modifica
Un viaje FINALIZADO se puede corregir; uno rendido, no. Todo cambio de un viaje
guarda fecha y autor.

## D10. Los viajes no se borran
Se cancelan. Lo mismo para choferes, clientes, empresas y vehículos (cambio de estado).

## D11. Roles
Un dueño por sistema, que es el único que crea usuarios y asigna roles. Los admins no
crean admins ni asignan roles, y ven solo los últimos 2 meses. El chofer ve solo lo suyo.

## D12. Direcciones editables, con copia en el viaje
Las fichas de cliente y empresa guardan una dirección sugerida. Cada viaje guarda la que
se usó.

## D13. Cuaderno primero
El MVP reemplaza el cuaderno. Geolocalización, despacho por cercanía, voz y mensajes
automáticos vienen después (ver `docs/vision.md`).

## D14. El chofer se vincula sin invitación
La agencia da de alta al chofer con el email de su cuenta y la agencia le aparece sola.
Riesgo: un email mal escrito mostraría viajes de pasajeros a otra persona. Mitigación:
email verificado, aviso al chofer de la nueva agencia y opción de ocultarla.

## D15. Un admin puede ser chofer
El rol ADMIN es de la membresía y es independiente de tener ficha de chofer. Solo el
dueño lo asigna.

## D16. Pantalla principal del chofer entre agencias
Es la única consulta que cruza agencias: trae los próximos viajes de todas las
membresías de la cuenta, y solo los viajes en los que ese chofer participa. Se
implementa aparte del filtro normal por `IDSISTEMA`, con pruebas propias.

## D17. Avisos al cliente registrados
Cada mensaje al pasajero queda guardado (texto, fecha, autor, resultado).

## D18. Solo datos de prueba por ahora
No hay datos reales cargados. Mientras sea así, el esquema se puede recrear. Cuando
haya datos reales, solo migraciones nuevas con Flyway.

## D19. Pruebas automáticas antes que seguridad y modelo nuevo
Se construyen primero Flyway, Testcontainers y los tests que congelan el comportamiento
actual, porque el login real y el modelo nuevo cambian las respuestas y rompen los
scripts manuales. Los cálculos de plata se escriben primero como tests.

## D20. Codificación `utf8mb4`
La V1 de Flyway crea la base en `utf8mb4`, para soportar emojis y texto pegado de
WhatsApp. Se decide ahora porque no hay datos reales.

## D21. Datos de prueba aparte de las migraciones
Los datos de prueba viven en un archivo separado que cargan los tests, no en las
migraciones, para que producción nunca los reciba. Se corrigen al empezar la Fase 1
(sin mezclar agencias, sin facturas repetidas, sin totales que no coinciden) y se
vuelven a capturar los resultados de referencia.

## D22. Autenticación con JWT (JJWT)
El login devuelve un token JWT firmado, generado y validado con la librería JJWT
(`io.jsonwebtoken`). La API no guarda sesión: cada pedido lleva el token, y de él salen
la cuenta, la agencia (membresía) con la que se entró y el rol. Por eso CSRF puede quedar
desactivado. La clave de firma va en una variable de entorno, nunca en el repositorio.
**ABIERTO:** duración del token, si hay token de renovación y cómo se cierra la sesión
antes de que venza.

## D23. Alta de agencia y primer dueño
La agencia y su primer dueño no se crean desde la API. Se crean con un proceso que se
corre a mano: la aplicación arrancada con el perfil `alta-agencia`, que toma el nombre
de la agencia, el email y la contraseña de variables de entorno, crea los dos y termina.
No hay endpoint público para esto ni credenciales en el repositorio. Desde ahí, el
dueño crea los demás usuarios (D11).

## D24. El admin ve las rendiciones pero no las crea (provisorio)
Mientras siga **ABIERTO** si el admin puede hacer rendiciones (`dominio.md`), el admin
las consulta y solo el dueño las crea. Es lo más restrictivo y abrirlo después es
simple. **Confirmado en D36 (Q4):** por ahora el admin no hace rendiciones; se revisa
después del MVP. Más adelante puede haber dos tipos de admin (uno con más permisos); se evalúa
cuando haga falta.

## D25. Duración de los tokens y sesiones
Completa lo **ABIERTO** de D22. El token de acceso (JWT) vale 30 minutos. El login abre
una **sesión de 90 días**: el front cambia el token de renovación por tokens nuevos
(`/usuario/renovar`) sin pedirle nada al usuario, y a los 90 días hay que volver a
iniciar sesión. Renovar no extiende la sesión. Cada token de renovación se usa una sola
vez: si llega uno ya usado, se cierran todas las sesiones de ese usuario, porque pudo
haber sido copiado. `/usuario/salir` cierra la sesión. Los tokens de renovación se
guardan como hash en `SESIONES`, nunca en claro. Las duraciones se cambian con
`JWT_DURACIONACCESO` y `JWT_DURACIONSESION`.

## D26. Aislamiento por agencia con `@TenantId`
Completa D1 después de una prueba de concepto. Las entidades con `IDSISTEMA` lo marcan
con `@TenantId` de Hibernate: cada consulta JPQL o derivada y cada `findById` filtran
solas por la agencia del token, y al guardar Hibernate completa la agencia. Lo que
Hibernate no cubre se hace a mano: editar un id de otra agencia responde 404 y las
referencias del cuerpo (por ejemplo, el chofer de un viaje) se verifican con
`VerificadorDeAgencia` (400). El SQL nativo y los procedures no se filtran, por eso no
se usan para datos de agencias. Sin usuario autenticado (login, renovación, alta de
agencia) no se filtra; la seguridad no deja pasar ningún otro pedido sin token.

## D27. Permisos por rol en cada endpoint
Cada método de los controllers declara con `@PreAuthorize` qué roles lo usan, con las
constantes de `Config/Permisos`; un test falla si alguno no lo declara o si falta en la
tabla de `PermisosTests`. Dueño: todo. Admin: todo salvo crear usuarios, crear
rendiciones (D24) y borrar viajes. Chofer: solo lo suyo (sus viajes, su ficha con el
saldo, el vehículo de su ficha y sus rendiciones). Si el chofer pide por id un dato que
no es suyo (un viaje, un vehículo, una rendición), se responde 404, como si no
existiera; si pide los datos de otro chofer por el id del chofer, 403. La ventana de 2
meses del admin es la Fase 3.8.

## D28. Cuenta, membresías y agencia de la sesión
Completa D2 y D15 (Fase 3, paso 1). `USUARIOS` es la cuenta (email único global,
contraseña y `ACTIVO`); `MEMBRESIAS` tiene una fila por cuenta y agencia, con el rol, la
ficha de chofer opcional y `ACTIVA`. El rol y la ficha son independientes: un admin o el
dueño pueden tener ficha y ven lo suyo como chofer además de lo que ve su rol.
- **Login:** con `agencia` opcional; sin ella entra a la activa de id más bajo. La
  respuesta trae la agencia elegida y la lista de agencias activas de la cuenta para el
  selector. `PUT /sesiones/agencia` pasa la sesión a otra agencia sin extenderla.
- **Cambio de rol:** solo el dueño da o quita el admin; se aplica cuando el miembro
  renueva su token (30 minutos como máximo), sin cerrar sus sesiones. Al dueño no se le
  cambia el rol, y a quien no tiene ficha no se le quita el admin (se lo da de baja).
- **Baja:** el dueño da de baja o reactiva una membresía; la baja cierra sus sesiones
  en esa agencia en el momento. `USUARIOS.ACTIVO` bloquea la cuenta entera y por ahora
  se cambia solo a mano en la base.
- **Vincular una cuenta que ya existe** desde otra agencia (D14) espera a la verificación
  de email: hasta entonces, registrar un email que ya tiene cuenta responde 409.
- `Membresia` no lleva `@TenantId`, como `Usuario`: el login y el cambio de agencia leen
  membresías de otras agencias. Donde se listan las de una agencia, se filtra a mano con
  la agencia del token.

## D29. Nomenclatura de los endpoints
Las rutas se escriben en español (el dominio ya lo está y es lo que menos cuesta
cambiar): recursos en plural (`/miembros`, `/sesiones`), la acción la da el método HTTP
(`GET` lee, `POST` crea, `PUT` cambia; nada se borra, D10), los ids en la ruta
(`/miembros/{id}`), los filtros como parámetros (`?desde=...`) y las palabras compuestas
con guion (`/datos-del-servicio`). Las rutas nuevas ya la siguen; las viejas
(`/viaje/getporid/{id}`, `/chofer/deleteporid/{id}`...) se renombran todas juntas más
adelante.

## D30. Personas por agencia, con DNI único
Completa D3 (Fase 3, paso 2; Q18 para personas). `PERSONAS` tiene `IDSISTEMA` y lleva
`@TenantId`: cada agencia tiene sus propias personas. Dentro de una agencia el DNI es
único (`UNIQUE (IDSISTEMA, DNI)`):
- Un alta con el DNI de una persona de la agencia usa esa persona (y descarta el nombre
  enviado), así la ficha de chofer y la de cliente de alguien comparten nombre y DNI.
- Editar una ficha con el DNI de otra persona de la agencia responde 409.
- El mismo DNI en otra agencia es otra persona: las agencias no se reconocen (D3).
- El DNI es opcional y uno en blanco cuenta como sin DNI. Sin DNI siempre se crea una
  persona nueva, así que un pasajero puede quedar cargado dos veces; lo evitará la
  búsqueda de clientes de la Fase 4 (Q2).

La migración V6 dio a cada persona la agencia de sus fichas, copió las que tenían
fichas en dos agencias (una copia por agencia), borró las que no tenían ficha y quitó
`CHOFERXSISTEMA`, que duplicaba `CHOFERES.IDSISTEMA`.

## D31. Todo en horario de Argentina
Cierra el **ABIERTO** de zona horaria (Q10, V13; Fase 3, paso 3a). Todas las fechas y
horas se guardan y se muestran en horario de Argentina: las del viaje, las de creación y
actualización, las de las sesiones y los vencimientos de los tokens.
- La aplicación fija su huso al arrancar (`Config/Horario`) y los tests lo fijan en el
  `pom.xml`.
- La conexión a MySQL usa `-03:00` y lo impone a la sesión, así `NOW()` y los valores
  por defecto también son hora argentina. Es un huso fijo porque el MySQL de Docker no
  trae los husos con nombre; Argentina no tiene horario de verano desde 2009. Si volviera,
  se cambia en `application.properties`.
- El día y las horas del viaje se guardan sin huso (`DATE` y `TIME`): un viaje de las
  22:30 es de ese día y los filtros por día no se corren.
- Las respuestas muestran los instantes con su huso (`2026-06-15T12:30:00-03:00`).
- Las fechas guardadas antes de V7 no se corrigieron: mezclaban UTC y la hora del
  servidor y no se puede saber cuál era cuál. La base solo tenía datos de prueba.

## D32. Datos del viaje, pagador y alta rápida
Fase 3, paso 3a (V9, V10, V14, V16, Q9, Q11).
- **Pagador:** cada viaje dice quién lo paga, una empresa o un cliente, nunca los dos. Ya
  no se deduce de la empresa del pasajero: los viajes de una empresa son los que paga
  ella. V7 completó los viajes existentes con la empresa del pasajero o, si no tenía, con
  el pasajero.
- **Datos:** día, hora de búsqueda, hora de llegada (casi siempre vacía), zona de origen y
  de destino (texto de referencia) y observaciones. La dirección concreta sigue en los
  domicilios del viaje hasta la Fase 3.7.
- **Alta rápida:** obligatorios el pasajero, el pagador, el día, la hora de búsqueda, y
  para el origen y el destino la zona **o** la dirección (no hacen falta las dos); 400 con
  lo que falta. Importe, comisión, medio de pago, tipo, chofer y hora de llegada pueden
  faltar y se completan al editar. Sin estado, el viaje empieza `SIN_ASIGNAR`.
- **Direcciones del viaje:** la de orden 1 es el origen, la de orden más alto el destino
  y las del medio, paradas. Se guardan con el viaje (antes se descartaban sin aviso) y al
  editar se reemplazan. Por ahora solo se puede usar una dirección ya guardada; escribir
  una nueva en el alta queda pendiente (ver `pendientes.md`).
- **Valores fijos:** tipo de viaje `RESERVA` o `DE_MOMENTO`; medio de pago `EFECTIVO`,
  `TRANSFERENCIA`, `TARJETA` o `CUENTA_CORRIENTE`. Otro valor responde 400. Los textos
  libres anteriores que no coincidían quedaron vacíos.
- La factura puede faltar (antes, 0 hacía de "sin factura" y V7 lo pasó a vacío) y
  `pagado` sin valor es `false`, hasta que el paso 3b los reemplace por factura y cobro
  (D33).
- Las transiciones entre estados quedan para la Fase 3.5.

## D33. Factura, cobro y comisión del viaje
Fase 3, paso 3b (V5, V8, P6, Q7, Q8, Q16). Reemplaza `FACTURA` y `PAGADO`.
- **Factura:** si lleva factura, su número, si ya está hecha o falta, y quién la emite:
  la agencia o un chofer. El número es texto libre (casi siempre los últimos 3 dígitos)
  y se puede repetir, porque cada chofer factura con su CUIT. Sin factura, el viaje no
  lleva número, emisor ni "hecha".
- **Cobro:** si el pagador ya pagó, la fecha de cobro y quién cobró: la agencia o un
  chofer. Un viaje sin cobrar no lleva fecha ni quién cobró; uno cobrado dice quién
  cobró (la fecha puede faltar).
- **Combinaciones:** existen todas menos "factura la agencia y cobra el chofer", que
  responde 400 (Q7).
- Si emite o cobra un chofer, se indica cuál y tiene que ser el del viaje; si es la
  agencia, no se indica chofer. Con los tramos (paso 3c) pasa a ser un chofer de algún
  tramo.
- **Rendido** ya no se guarda en el viaje: la respuesta lo muestra según si el viaje
  está en una rendición, y no se recibe en el pedido. Cobrado y rendido son
  independientes (D7).
- **Comisión:** entre 0 y el importe del viaje, inclusive (Q16). Sin importe todavía
  (alta rápida), solo se controla que no sea negativa. El importe no puede ser negativo.
- **Migración (V8):** la factura vieja pasó a "lleva factura, hecha, la emite el chofer
  del viaje", con su número. `PAGADO = 1` pasó a "cobrado por el chofer del viaje, sin
  fecha", porque no se sabe cuándo ni quién cobró en realidad.

## D34. Tramos del viaje
Fase 3, paso 3c (V4, Q6). Un viaje tiene uno o más tramos (ida, vuelta, parada previa).
El chofer deja de ser un dato del viaje: cada tramo tiene el suyo.
- **Tramo:** orden (desde 1, sin saltos ni repetidos), chofer (puede faltar hasta
  asignarlo), zona de origen y de destino (vacías: las del viaje), su parte del importe,
  la comisión que le toca y el tilde "pagado". Se guardan con el viaje y al editarlo se
  reemplazan. Como las direcciones del viaje, no llevan agencia: se leen desde el viaje.
- **Alta rápida:** sin tramos, el viaje queda con uno sin chofer.
- **Importe:** un viaje de un solo tramo le pasa todo el importe y toda la comisión. Con
  varios, cuando todas las partes están cargadas tienen que sumar el importe del viaje
  (400 si no); mientras falte alguna, no se compara.
- **Comisión (Q6):** la del viaje es el total. Si no se reparte a mano, la asume el
  tramo del chofer que factura y los demás llevan 0, cobre quien cobre. Se puede
  repartir a mano entre cualquiera de los tramos; entonces los que no tienen comisión
  llevan 0 y la suma tiene que dar la del viaje. Si no factura un chofer (factura la
  agencia o no hay factura) y no se reparte a mano, queda sin repartir.
- **Pagado (reemplaza D6 en parte):** el chofer del tramo ya recibió su parte de quien
  cobró. Solo registra el hecho y no mueve el saldo. Lo marcan el dueño o el admin, y
  solo se puede si el viaje lo cobró un chofer distinto del de ese tramo: si cobró la
  agencia, a cada chofer se le paga en la rendición.
- **Factura y cobro:** el chofer que emite la factura o cobra tiene que tener un tramo
  del viaje.
- **Lo que ve el chofer (decisión B a):** los viajes en que tiene algún tramo, con los
  datos comunes y el nombre del chofer de cada tramo. No ve el importe del viaje ni el
  importe, la comisión y el tilde de los tramos de otros. La comisión del viaje que se
  le muestra es la de sus tramos, 0 si no le toca nada.
- **Rendición:** acepta un viaje en que el chofer tiene algún tramo. Desde D36 cada
  chofer rinde su parte por separado.
- **Migración (V9):** cada viaje pasó a tener un tramo con su chofer (o ninguno), todo
  el importe y toda la comisión; `VIAJES.CHOFER` se quitó.

## D35. Quién cobra, separado de "cobrado"
Fase 3, paso 4a. Cambia una parte de D33. Para calcular el saldo de un viaje que el
pagador todavía no pagó hace falta saber quién lo va a cobrar.
- **Quién cobra** (la agencia o un chofer) se puede indicar en cualquier momento, antes o
  después del cobro. Si no se indica, **cobra el que factura**: es lo normal.
- **Cobrado** (con su fecha) solo dice que el pagador ya pagó. Un viaje sin cobrar no
  lleva fecha de cobro; uno cobrado necesita saber quién cobra (indicado o el que
  factura).
- Se puede indicar otro que el que factura, por ejemplo factura el chofer y cobra la
  agencia (ejemplo 3). Sigue sin existir "factura la agencia y cobra el chofer".
- El tilde "pagado" de un tramo (D34) usa la misma regla: solo si el viaje lo cobra un
  chofer distinto del de ese tramo.

## D36. Saldo calculado y rendición por viaje y chofer
Fase 3, paso 4a (P1 a P5; Q3, Q4, Q5, Q12, Q13, Q15). Aplica D8.
- **Qué entra:** los viajes `FINALIZADO` y `CANCELADO_CON_COSTO` en que el chofer tiene
  algún tramo y que todavía no rindió. Si el pagador ya pagó o no, no importa (Q13).
- **Movimiento de cada viaje** para cada chofer (positivo: la agencia le debe; negativo:
  él le debe a la agencia):
  - cobra la agencia: + sus partes menos sus comisiones (ejemplo 3: +23.500);
  - cobra él: − toda la comisión del viaje, aunque esté repartida entre los tramos,
    porque la factura se la pagan a él (ejemplos 1 y 2);
  - cobra otro chofer: 0 con la agencia; se arreglan entre ellos (D6).
  Si falta un dato para calcularlo (quién cobra, el importe o la comisión), el viaje
  figura en el saldo con lo que falta, no suma y no se puede rendir.
- **Saldo:** la suma de esos movimientos. No se guarda; `CHOFERES.SALDO` se quitó (P1).
  Todos arrancan en cero (Q12). `GET /choferes/{id}/saldo` lo muestra con el detalle; el
  chofer ve solo el suyo.
- **Rendición:** la crea solo el dueño (Q4) con `POST /rendiciones`: el chofer, los viajes
  que se le rinden, la forma de pago (efectivo o transferencia) y observaciones. El total
  lo calcula el sistema (P2) y se guardan la fecha y el autor (P4). Cada viaje rendido
  guarda su movimiento. Puede no tener viajes, para compensar (Q15). Si un viaje no se
  puede rendir, responde 400 y no guarda nada (P3). La ruta vieja
  `/rendicionxchofer/guardar` se quitó; las consultas viejas siguen.
- **Viaje compartido:** cada chofer rinde su parte por separado (P5). El viaje figura
  rendido cuando todos los choferes de sus tramos rindieron; al chofer se le muestra
  rendido cuando rindió la suya (Q5).
- **Viajes del dueño** (Q3): generan saldo como los de cualquiera. Marcarlos rendidos
  como formalidad queda pendiente.
- **Flexibilidad:** los casos que no sigan la regla se corrigen con movimientos manuales
  (D38), sin cambiar la regla.
- Anular una rendición y los movimientos manuales: D38. El bloqueo de lo rendido es de la
  Fase 3.5 (Q14).
- **Migración (V10):** las filas rendidas antes quedaron con el chofer de su rendición y
  sin importe; las rendiciones anteriores, sin autor ni forma de pago.

## D37. Si cobra la agencia, el chofer ve lo suyo sin comisión
Fase 3, paso 4b. Completa D34 para la vista del chofer, como se maneja hoy en el
cuaderno: cuando cobra la agencia, el chofer ve en sus tramos lo que le corresponde (su
parte menos su comisión) y la comisión en 0. No ve la comisión ni el importe total. Si
cobra él, sigue viendo su parte y la comisión que debe.

## D38. Movimientos manuales y anulación de rendiciones
Fase 3, paso 4b (Q12, Q14, Q15).
- **Movimientos manuales** del saldo de un chofer: saldo inicial (lo del cuaderno, Q12),
  pago a cuenta o ajuste. Llevan tipo, fecha (hoy si no se indica), importe distinto de
  0, motivo, autor y, si corresponde, el viaje al que se refieren (con un tramo del
  chofer). Mismo signo que el saldo: positivo, la agencia le debe al chofer; negativo, el
  chofer le debe a la agencia. No se editan ni se borran: un error se corrige con otro
  movimiento. Son la forma de flexibilizar los casos que no siguen la regla (D36).
- Suman al saldo mientras no se rindan y se rinden como los viajes: la rendición puede
  llevar viajes, movimientos o ninguno (Q15).
- **Anular una rendición** (Q14): no se edita ni se borra. Queda `ANULADA` con fecha,
  autor y motivo, y sus viajes y movimientos vuelven a quedar pendientes para rendirlos
  de nuevo. La fila de cada viaje rendido se conserva (con `VIGENTE` vacío), así un viaje
  puede estar en varias rendiciones de un chofer pero en una sola vigente. Un movimiento
  guarda la última rendición que lo incluyó.
- Solo el dueño carga movimientos y anula rendiciones, igual que las crea (Q4).
- Rutas: `POST /choferes/{id}/movimientos` y `PUT /rendiciones/{id}/estado` con
  `{"estado": "ANULADA", "motivo": ...}`. El saldo trae los movimientos pendientes.

## D39. Cambios de estado y bloqueo de lo rendido
Fase 3, paso 5a (Q5, Q11, V2).
- **Cambios de estado permitidos** (quedarse en el mismo siempre se puede):

  | Desde | Puede pasar a |
  |---|---|
  | `SIN_ASIGNAR` | `ASIGNADO`, `CANCELADO` |
  | `ASIGNADO` | `SIN_ASIGNAR`, `FINALIZADO`, `CANCELADO`, `CANCELADO_CON_COSTO` |
  | `FINALIZADO` | `ASIGNADO` (para corregir un error), `CANCELADO_CON_COSTO` |
  | `CANCELADO_CON_COSTO` | `FINALIZADO`, `CANCELADO` |
  | `CANCELADO` | `SIN_ASIGNAR` (reactivarlo) |

  Al crear se puede indicar cualquier estado (un viaje de momento se carga después);
  sin estado, empieza `SIN_ASIGNAR`, y al editar sin estado queda el que tenía.
  `ASIGNADO` pide chofer en algún tramo, no en todos. No hay más estados por ahora.
- **Lo rendido no se cambia, por tramo:** el chofer rinde su parte (D36), así que se
  bloquea lo suyo y no el viaje entero:
  - El tramo de un chofer que rindió no se cambia ni se quita.
  - Si rindió el **chofer principal** (el que factura; sin factura, el que cobra), el
    viaje entero queda fijo. Si factura la agencia no hay principal.
  - Si rindió otro chofer, el viaje no sale de `FINALIZADO` o `CANCELADO_CON_COSTO` y no
    cambia quién cobra, porque las dos cosas cambian su cuenta. Si el que rindió es el
    que cobra, tampoco cambian las comisiones: las debe todas (D36).
  - Las **observaciones** se pueden cambiar siempre.
  - Para corregir algo bloqueado, se anula la rendición (D38).
- **Rutas nuevas** (D29): `POST /viajes` (201) y `PUT /viajes/{id}` (200), que devuelven
  el viaje guardado. `/viaje/guardar` sigue igual, con las mismas reglas, hasta que el
  front use las nuevas. Un error al guardar ya no responde `false`: sale como error (E1).
- **Chofer sin alta en el sistema** (paso 5b): un tramo lleva un chofer del sistema o el
  nombre (`choferSinAlta`, hasta 100 letras) de uno que no está, no los dos; cuenta para
  `ASIGNADO`. Solo un chofer del sistema puede facturar o cobrar el viaje; el sin alta no
  tiene saldo ni rinde, y su tramo se puede marcar pagado si cobra otro chofer. Si
  después se da de alta, sus viajes viejos se pasan a mano.

## D40. Historial de cambios de los viajes
Fase 3, paso 5c (V3). Tabla propia, sin Hibernate Envers: es más simple de consultar y de
filtrar para el chofer.
- `CAMBIOSXVIAJE`: una fila por cada dato que cambió, con fecha (hora de Argentina),
  autor, campo y valores de antes y de después como texto. El alta es una fila con el
  campo `alta`, así la fecha y el autor del alta salen del mismo historial. No se edita
  ni se borra. Un pedido que no cambia nada no deja filas; uno rechazado, tampoco.
- Campos: los del viaje con su nombre en la API (`fecha`, `importe`, `cobrador`...),
  `direcciones` (orden:id) y cada dato de cada tramo por separado (`tramo 2: chofer`,
  `tramo 1: importe`). Las referencias van por id (pasajero, pagador, choferes,
  direcciones): no se copian nombres ni textos de direcciones, que son datos personales.
  Las observaciones se guardan completas, como el viaje.
- `GET /viajes/{id}/cambios`, paginado, del más nuevo al más viejo. El dueño y los admins
  ven todo. El chofer ve el de los viajes en que tiene un tramo, y solo lo que ve en el
  viaje: no el importe ni la comisión del viaje, ni la plata de los tramos de otros, ni la
  de los suyos si cobra la agencia (D34, D37). Se decide con los tramos y quién cobra de
  hoy.
- La ventana de 2 meses del admin (Fase 3.8) también va a aplicar acá.
