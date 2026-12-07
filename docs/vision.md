# Visión y hoja de ruta

Contexto para decidir. Nada de esto se implementa sin que se pida en una tarea.

## Qué es

Un sistema de gestión para agencias de viajes con choferes independientes. Hoy lo usa
una agencia que lleva todo en un cuaderno, WhatsApp y Google Docs. Se construye para
esa agencia, pero con la idea de poder venderlo a otras (cada una completamente
independiente, ver `docs/dominio.md`).

## Para quién

1. **Despachadores** (el dueño y los admins): uso principal. Web.
2. **Choferes** (unos 200 en total, unos 20 principales): segundo término. Pensado
   primero para el celular.
3. **Pasajeros:** no entran al sistema; reciben avisos.

## Etapas

### 1. Base sólida (ahora)

Que lo que existe sea correcto y seguro antes de sumar funciones:

- Aislamiento entre agencias (`IDSISTEMA` desde el usuario autenticado).
- Cuenta global + membresía por agencia.
- Autenticación y roles reales (dueño, admin, chofer).
- Viajes con tramos, comisión, factura y cobro; saldos y rendiciones calculados por
  el sistema.
- Auditoría de cambios (fecha y autor) y bloqueo de lo rendido.
- Esquema con migraciones, pruebas automáticas, orden estable en listados.

### 2. MVP operativo

Reemplazar el cuaderno:

- Carga de viajes y reservas por el despachador (hoja diaria como en el cuaderno).
- Asignación y reasignación de choferes.
- Control de facturas hechas y cobros pendientes.
- Rendiciones con cálculo automático del saldo.
- El chofer entra a ver sus viajes, saldo, importes y comisiones.
- Ventana de 2 meses para admins.
- Pantalla principal del chofer con sus próximos viajes de todas sus agencias.
- Aviso al cliente con los datos del viaje (primero manual; el envío automático es de la etapa 3).

### 3. Después

Ordenado por valor y complejidad; cada uno se discute antes:

- **Carga más rápida de datos:** pegar el texto de WhatsApp y extraer los campos;
  luego comando de voz.
- **Geolocalización y mapa:** direcciones con coordenadas (geocodificación).
- **Despacho por cercanía:** primero como sugerencia al despachador ("estos choferes
  están cerca"), no automático. Requiere ubicación en vivo del chofer (app nativa
  para segundo plano).
- **Aceptar o rechazar viaje** desde la app del chofer.
- **Mensajes automáticos al pasajero** (WhatsApp Business) en vez de llamadas.
- **Que el chofer no vea el teléfono del pasajero:** llamada puenteada por un
  proveedor de telefonía (tiene costo por minuto).
- **Tarifario:** precios por empresa, cliente y zona, en vez de cargar el importe a mano.
- **Datos compartibles** (pasajeros, ubicación, precios): solo con consentimiento y
  revisión legal (ley 25.326); los datos de pacientes son sensibles.

## Decisiones que ya condicionan el diseño

- Direcciones como valor sugerido y editable; el viaje guarda su copia.
- Datos de pasajeros no se loguean ni se devuelven de más.
- El chofer nunca ve datos de otros choferes.
