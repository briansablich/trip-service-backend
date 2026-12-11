# Alta de una agencia y su dueño

Una agencia nueva y su primer dueño no se crean desde la API (D23). Se crean corriendo
la aplicación una vez con el perfil `alta-agencia`: crea la agencia, la cuenta del dueño
y su membresía OWNER (D28) en la base configurada y termina, sin levantar el servidor web. Después, el dueño entra
con su email y contraseña y crea los demás usuarios con `/usuario/registrar`.

## Antes de empezar

- La base tiene que estar migrada: la aplicación se levantó al menos una vez contra ella.
- Las mismas variables de entorno de siempre: `DB_USER`, `DB_PASSWORD` y `JWT_CLAVE`
  (ver `README.md`).
- Revisar contra qué base apunta la configuración: el alta escribe en esa base.

## Datos del alta

| Variable | Qué es | Reglas |
|---|---|---|
| `ALTA_AGENCIA_NOMBRE` | Nombre de la agencia | Obligatorio, hasta 50 caracteres |
| `ALTA_EMAIL` | Email del dueño, con el que va a iniciar sesión | Único entre todos los usuarios |
| `ALTA_CONTRASENIA` | Contraseña inicial del dueño | Al menos 8 caracteres |

Estas variables se definen solo para el alta, en la misma consola, y se borran al
terminar. No se guardan en ningún archivo del repositorio.

## Git Bash

```bash
ALTA_AGENCIA_NOMBRE="Mi Agencia" ALTA_EMAIL="duenio@miagencia.com" ALTA_CONTRASENIA="una-clave-segura" \
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=alta-agencia
```

## PowerShell

```powershell
$env:ALTA_AGENCIA_NOMBRE = "Mi Agencia"
$env:ALTA_EMAIL = "duenio@miagencia.com"
$env:ALTA_CONTRASENIA = "una-clave-segura"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=alta-agencia"
Remove-Item Env:ALTA_AGENCIA_NOMBRE, Env:ALTA_EMAIL, Env:ALTA_CONTRASENIA
```

## Resultado

- Bien: el log muestra `Agencia creada con id N, con su dueño.` y la aplicación termina.
  El log no muestra el email ni la contraseña.
- Mal: la aplicación termina con error y no crea nada (todo va en una sola transacción).
  El motivo aparece en el log, por ejemplo `Ya existe un usuario con ese email.`

Después, el dueño entra con `POST /usuario/loguear` y conviene que cambie la contraseña
inicial cuando exista esa opción (todavía no está; ver `docs/pendientes.md`).
