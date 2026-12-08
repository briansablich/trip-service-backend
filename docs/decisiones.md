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
simple. Más adelante puede haber dos tipos de admin (uno con más permisos); se evalúa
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
