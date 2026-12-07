# Pruebas antes y después de un cambio grande

Dos partes: las consultas (`GET`) se comparan con un script; las escrituras se
prueban a mano en Postman.

**Los resultados esperados salen de leer el código; no se ejecutaron contra la
aplicación.** Si en la primera corrida algo no coincide, anotá lo obtenido: esa es
tu línea base. Avisá si la diferencia parece un error de esta guía.

## Preparación (una sola vez)

> Usar solo con la base local de pruebas: estos pasos la borran.

1. Borrar la base y crearla vacía:
   `DROP DATABASE IF EXISTS tripServiceDB; CREATE DATABASE tripServiceDB CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;`
2. Levantar la aplicación una vez: Flyway crea las tablas, el procedimiento y los datos
   fijos. Detenerla.
3. Cargar `db/04-datos-prueba.sql`.
4. Guardar una copia de ese estado. En PowerShell, desde la raíz del proyecto:

```powershell
mkdir scripts\pruebas\resultados -Force
mysqldump -u root -p --routines --add-drop-database --default-character-set=utf8mb4 --result-file=scripts/pruebas/resultados/base.sql --databases tripServiceDB
```

**Para volver a ese estado** (con la aplicación detenida):

```powershell
mysql -u root -p --default-character-set=utf8mb4 -e "source scripts/pruebas/resultados/base.sql"
```

Si `mysql` o `mysqldump` no se reconocen, están en la carpeta `bin` de la
instalación de MySQL: agregala al `PATH`. No uses `>` para generar la copia, porque
Windows PowerShell cambia la codificación del archivo.

Restaurar la copia, en vez de volver a correr los scripts, mantiene las mismas
fechas e identificadores en las dos corridas.

## Recorrido

| Paso | Antes del cambio | Después del cambio |
|---|---|---|
| 1 | Restaurar la copia y levantar la aplicación | Igual |
| 2 | `capturar.ps1 antes` | `capturar.ps1 despues` |
| 3 | | `comparar.ps1 antes despues` |
| 4 | Pruebas manuales, anotando en "Antes" | Pruebas manuales, anotando en "Después" |

Capturar siempre **antes** de las pruebas manuales, porque estas modifican datos.

```powershell
powershell -ExecutionPolicy Bypass -File scripts\pruebas\capturar.ps1 antes
powershell -ExecutionPolicy Bypass -File scripts\pruebas\capturar.ps1 despues
powershell -ExecutionPolicy Bypass -File scripts\pruebas\comparar.ps1 antes despues
```

Un `500` en la captura no significa que falle el script: puede ser el
comportamiento actual (por ejemplo, un viaje inexistente). Revisá la primera captura
y confirmá que los casos normales respondan `200`.

## Pruebas manuales

Importar en Postman
`postman/collections/pruebas-manuales.postman_collection.json` y ejecutarlas **en
orden**, de a una: varias dependen de las anteriores. Después de cada una, correr la
consulta en MySQL (con `USE tripServiceDB;`). Si la repetís, restaurá primero la copia.

La marca ⚠ indica que el resultado esperado refleja un problema actual. Al migrar
tiene que seguir igual; se corrige después, en otra tarea.


### Chofer

| N.º | Prueba | Respuesta esperada | En la base | Antes | Después |
|---|---|---|---|---|---|
| 01 | Chofer nuevo | `200 true` | choferes 4, personas 9, domicilios 7 | | |
| 02 | Mismo chofer repetido | `500` | Sin cambios: 4, 9, 7 | | |
| 03 | ⚠ Domicilio sin provincia | `500 false` | Queda la persona sin chofer: choferes 4, personas 10, domicilios 7 | | |
| 04 | Cambiar estado del chofer 3 | `200 true` | Chofer 3 con ESTADO 0 | | |
| 05 | Cambiar estado otra vez | `200 true` | Chofer 3 con ESTADO 1 | | |
| 06 | Chofer inexistente | `404 false` | Sin cambios | | |

Consulta para 01, 02, 03:

```sql
SELECT (SELECT COUNT(*) FROM CHOFERES) choferes, (SELECT COUNT(*) FROM PERSONAS) personas, (SELECT COUNT(*) FROM DOMICILIOS) domicilios;
```

Consulta para 04, 05:

```sql
SELECT IDCHOFER, ESTADO FROM CHOFERES WHERE IDCHOFER = 3;
```

### Cliente

| N.º | Prueba | Respuesta esperada | En la base | Antes | Después |
|---|---|---|---|---|---|
| 07 | Cliente nuevo | `200 true` | clientes 6, personas 11, domicilios 8 | | |
| 08 | Mismo cliente repetido | `500 false` | Sin cambios: 6, 11, 8 | | |
| 09 | Cambiar estado del cliente 5 | `200 true` | Cliente 5 con ESTADO 0 | | |
| 10 | Cambiar estado otra vez | `200 true` | Cliente 5 con ESTADO 1 | | |

Consulta para 07, 08:

```sql
SELECT (SELECT COUNT(*) FROM CLIENTES) clientes, (SELECT COUNT(*) FROM PERSONAS) personas, (SELECT COUNT(*) FROM DOMICILIOS) domicilios;
```

Consulta para 09, 10:

```sql
SELECT IDCLIENTE, ESTADO FROM CLIENTES WHERE IDCLIENTE = 5;
```

### Empresa

| N.º | Prueba | Respuesta esperada | En la base | Antes | Después |
|---|---|---|---|---|---|
| 11 | Empresa nueva | `200 true` | 3 empresas | | |
| 12 | ⚠ Misma empresa repetida | `200 true` | 4 empresas: se duplica, mismo CUIT | | |
| 13 | Cambiar estado de la empresa 1 | `200 true` | Empresa 1 con ESTADO 0 | | |
| 14 | Cambiar estado otra vez | `200 true` | Empresa 1 con ESTADO 1 | | |

Consulta para 11, 12, 13, 14:

```sql
SELECT IDEMPRESA, NOMBRE, ESTADO FROM EMPRESAS;
```

### Vehículo

| N.º | Prueba | Respuesta esperada | En la base | Antes | Después |
|---|---|---|---|---|---|
| 15 | Vehículo nuevo | `201 true` | 6 vehículos | | |
| 16 | Patente repetida | `500 false` | Siguen 6 | | |
| 17 | Cambiar estado por id | `200 true` | Vehículo 4 con ESTADO 0 | | |
| 18 | Cambiar estado por patente | `200 true` | Vehículo 4 con ESTADO 1 | | |
| 19 | ⚠ Vehículo inexistente | `200 false` | Sin cambios (responde 200, no 404) | | |

Consulta para 15, 16, 17, 18, 19:

```sql
SELECT IDVEHICULO, PATENTE, ESTADO FROM VEHICULOS;
```

### Rendición

| N.º | Prueba | Respuesta esperada | En la base | Antes | Después |
|---|---|---|---|---|---|
| 20 | Incluye un viaje de otro chofer | `500` | Solo la rendición 1 (viajes 1, 2, 4). El viaje 5 sigue sin rendir | | |
| 21 | Viaje ya rendido | `500` | Sin cambios | | |
| 22 | Viaje inexistente | `500` | Sin cambios | | |
| 23 | ⚠ Válida, con total arbitrario | `200 true` | Nueva rendición con viajes 5 y 10 y TOTALRENDIDO 1.00 (los viajes suman 2750) | | |
| 24 | ⚠ Viaje cancelado | `200 true` | Se rinde el viaje 3, que está CANCELADO | | |

Consulta para 20, 21, 22, 23, 24:

```sql
SELECT R.IDRENDICION, R.CHOFER, R.TOTALRENDIDO, X.VIAJE FROM RENDICIONESXCHOFER R LEFT JOIN RENDICIONXVIAJES X ON X.IDRENDICION = R.IDRENDICION ORDER BY R.IDRENDICION, X.VIAJE;
```

### Viaje

| N.º | Prueba | Respuesta esperada | En la base | Antes | Después |
|---|---|---|---|---|---|
| 25 | Viaje nuevo | `201 true` | Aparece la factura 9001 | | |
| 26 | Sin importe | `500` | No aparece la factura 9002 | | |
| 27 | Borrar viaje sin rendir | `204 sin cuerpo` | El viaje 17 desaparece | | |
| 28 | Borrar viaje rendido | `500` | El viaje 2 sigue | | |
| 29 | ⚠ Borrar viaje inexistente | `500` | Sin cambios (debería ser 404) | | |

Consulta para 25, 26, 27, 28, 29:

```sql
SELECT IDVIAJE, IMPORTE, ESTADO, FACTURA FROM VIAJES WHERE IDVIAJE IN (2, 17) OR FACTURA >= 9000;
```

### Usuario

| N.º | Prueba | Respuesta esperada | En la base | Antes | Después |
|---|---|---|---|---|---|
| 30 | Registrar | `201` | 1 usuario, largo_hash 60 | | |
| 31 | Email repetido | `500` | Sigue 1 usuario | | |
| 32 | Login correcto | `201` | Sin cambios | | |
| 33 | ⚠ Login con clave incorrecta | `201` | Responde igual que el correcto | | |

Consulta para 30, 31, 33:

```sql
SELECT IDUSUARIO, EMAIL, LENGTH(CONTRASENIA) largo_hash FROM USUARIOS;
```
