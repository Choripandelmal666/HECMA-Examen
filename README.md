[README.md](https://github.com/user-attachments/files/36338554/README.md)
# HECMA Comercializadora

Tienda de productos de limpieza desarrollada para Desarrollo Fullstack II (DSY1104). Permite explorar el catálogo, armar un carrito, registrar clientes y vendedores, gestionar productos y probar una compra con Webpay Plus.

**Si es tu primera vez**, sigue los pasos 1 a 5. Podrás explorar la tienda y probar cuentas y carrito sin configurar Google, correo ni pagos. Para completar una compra de prueba, continúa en [Servicios externos](#servicios-externos).

| Qué quieres abrir | Dirección una vez iniciado el proyecto |
| --- | --- |
| Tienda | [localhost:5173](http://localhost:5173) |
| Estado del servicio de pedidos | [localhost:8081/api/health](http://localhost:8081/api/health) |
| Productos en formato JSON | [localhost:8081/api/productos](http://localhost:8081/api/productos) |
| Documentación interactiva de las API | [Swagger UI](http://localhost:8081/swagger-ui.html) |

## 1. Prepara tu equipo

Instala [Git](https://git-scm.com/downloads), [Docker con Compose](https://docs.docker.com/get-started/get-docker/), [Node.js 24 con npm](https://nodejs.org/) y [OpenSSL](https://www.openssl.org/). Docker compila los servicios Java e instala MySQL dentro de contenedores. Puedes usar [VS Code](https://code.visualstudio.com/) para editar los archivos.

Los comandos están pensados para macOS y Linux, incluido Arch Linux. En Windows, usa una terminal de Ubuntu en WSL 2 con la integración de Docker Desktop habilitada. Ejecuta todos los pasos en el mismo entorno.

Abre Docker Desktop o inicia el servicio Docker en Linux. Abre una terminal y comprueba las herramientas.

```bash
git --version
docker info
docker compose version
node --version
npm --version
openssl version
```

Si algún comando falla, resuelve ese problema antes de continuar. La primera instalación necesita conexión a Internet.

## 2. Descarga HECMA

En la primera terminal, entra en la carpeta donde quieres guardar el proyecto y ejecuta lo siguiente.

```bash
git clone https://github.com/Choripandelmal666/HECMA-Examen.git
cd HECMA-Examen
```

Si ya descargaste el ZIP de GitHub, descomprímelo y abre la carpeta extraída en VS Code. Selecciona **Terminal → Nueva terminal**. Para comprobar que estás en la raíz del proyecto, ejecuta `ls`. Debes ver estas carpetas juntas.

- [Hecma-BackEnd](Hecma-BackEnd/) contiene Docker Compose, Nginx, los servicios Spring Boot y los scripts de MySQL.
- [Hecma-FrontEnd](Hecma-FrontEnd/) contiene la tienda React, Vite y las pruebas de Vitest.
- [Documentación](Documentación/) contiene el manual de uso, los requisitos, la cobertura y los contratos de las API.

## 3. Configura el backend por primera vez

En la **terminal 1**, desde la raíz del proyecto, ejecuta lo siguiente.

```bash
cd Hecma-BackEnd
test -f .env || cp .env.example .env
```

Abre **Hecma-BackEnd/.env** en el editor. El archivo `.env.example` es la plantilla. Docker leerá la copia llamada `.env`. Si no la ves, ejecuta `ls -a`.

### Base de datos y administrador

Edita las líneas existentes sin duplicarlas. Para una instalación nueva, ejecuta `openssl rand -hex 12` dos veces y usa un resultado distinto para cada contraseña. Guarda los valores en un sitio privado.

| Variable | Qué poner |
| --- | --- |
| `MYSQL_ROOT_PASSWORD` | Primera contraseña generada. Es obligatoria. |
| `MYSQL_FORWARD_PORT` | `3307` |
| `GATEWAY_FORWARD_PORT` | `8081` |
| `ADMIN_EMAIL` | `admin@hecma.com` para la cuenta local de administración. |
| `ADMIN_INITIAL_PASSWORD` | Segunda contraseña generada. Usa entre 12 y 30 caracteres para poder ingresar desde la tienda. |
| `HECMA_FRONTEND_URL` | `http://localhost:5173` |

Guarda el archivo. Si ya tenías una instalación con datos, conserva su contraseña de MySQL. Cambiar el texto de `.env` no actualiza automáticamente la contraseña del volumen existente.

### Claves de sesión

El servicio de autenticación usa una clave privada para firmar los JWT de sesión. Los demás servicios los verifican con la clave pública. En la misma terminal, genera el par una sola vez.

```bash
mkdir -p secrets
if [ ! -e secrets/jwt-private.pem ] && [ ! -e secrets/jwt-public.pem ]; then
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out secrets/jwt-private.pem &&
  openssl pkey -in secrets/jwt-private.pem -pubout -out secrets/jwt-public.pem
fi
ls -l secrets/jwt-private.pem secrets/jwt-public.pem
```

Deben aparecer dos archivos. Si solo existe la clave privada, recupera la pública ejecutando la línea que empieza por `openssl pkey`. Si solo tienes la pública, recupera la privada original o prepara un par nuevo para una instalación limpia.

**Mantén en privado los archivos .env y la carpeta secrets.** El repositorio ya los excluye mediante Git. Usa esta configuración para desarrollo local.

## 4. Inicia el backend

Desde **Hecma-BackEnd**, en la terminal 1, ejecuta lo siguiente.

```bash
docker compose up -d --build
docker compose ps -a
```

La primera compilación puede tardar varios minutos. Se inician seis contenedores. MySQL debe indicar `healthy` y los otros cinco deben mantenerse en ejecución.

| Servicio | Función |
| --- | --- |
| mysql | Guarda la información y ejecuta los scripts iniciales al crear el volumen. |
| auth-service | Gestiona cuentas, perfiles y sesiones. |
| catalog-service | Consulta productos y ofertas. |
| cart-service | Guarda el carrito de cada cuenta. |
| pedidos-service | Procesa órdenes, pagos, correo, noticias y contacto. |
| gateway | Recibe las peticiones en el puerto 8081 y las dirige al servicio correspondiente. |

Abre [el estado de la API](http://localhost:8081/api/health). Cuando Spring Boot termine de iniciar, verás un JSON con `"ok":true`. Comprueba también [la lista de productos](http://localhost:8081/api/productos). Así verificas que el catálogo remoto responde, incluso si React puede mostrar productos guardados en el navegador.

## 5. Inicia la tienda

Abre una **segunda terminal en la raíz del proyecto**. En VS Code puedes usar el botón **+** de la terminal. Asegúrate de que `ls` muestre las dos carpetas del proyecto.

```bash
cd Hecma-FrontEnd
npm ci
VITE_API_URL=http://localhost:8081/api npm run dev -- --strictPort
```

Deja esta terminal abierta. Entra a **[http://localhost:5173](http://localhost:5173)**. La variable `VITE_API_URL` dirige las solicitudes a HECMA en el puerto 8081. Si se omite, el frontend intenta usar 8080 y podría conectarse a otro proyecto.

Para guardar esta configuración, crea el archivo `Hecma-FrontEnd/.env.local` con esta línea y reinicia Vite. Después bastará ejecutar `npm run dev -- --strictPort`.

```dotenv
VITE_API_URL=http://localhost:8081/api
```

### Comprueba que funciona

1. Entra a **Catálogo**, elige un producto y pulsa **Añadir al carrito**. Cambia la cantidad y revisa el total.
2. En **Login → Regístrate**, crea una cuenta de cliente de prueba. Escribe el RUN sin puntos ni guion, un correo de dominio admitido y una contraseña de 8 a 30 caracteres.
3. Inicia sesión y abre **Perfil**. Para revisar el panel de administración, cierra sesión e ingresa con el correo y la contraseña que configuraste en el paso 3.
4. Para probar ventas, crea otra cuenta con el rol **Vendedor**, completa los datos de la tienda e ingresa a **Órdenes**.

## Servicios externos

Configura solo las integraciones que necesitas. Las variables de esta sección van en `Hecma-BackEnd/.env`. Después, aplica los cambios con los comandos al final de la sección.

### Webpay Plus de Transbank

Usa el ambiente de integración y los datos de prueba de [Transbank Developers](https://www.transbankdevelopers.cl/). Verifica que el código de comercio y la clave correspondan al mismo ambiente.

| Variable | Valor |
| --- | --- |
| `TRANSBANK_COMMERCE_CODE` | Código del comercio de integración de Webpay Plus |
| `TRANSBANK_API_KEY` | Clave de integración correspondiente |
| `TRANSBANK_ENVIRONMENT` | `integration` |
| `TRANSBANK_RETURN_URL` | `http://localhost:8081/api/pagos/transbank/retorno` |
| `HECMA_FRONTEND_URL` | `http://localhost:5173` |

La URL de retorno apunta al backend porque allí se confirma el pago. Luego el navegador vuelve a la tienda.

Para probarlo, inicia sesión, agrega un producto y selecciona **Ir a pagar**. Completa nombre, correo y dirección. Pulsa **Pagar con Transbank** una sola vez. Usa exclusivamente una tarjeta de prueba. Al volver, revisa el estado en **Perfil → Mis pedidos**. Si la operación quedó pendiente, comprueba el estado antes de repetirla.

### Inicio de sesión con Google

1. En [Google Cloud](https://console.cloud.google.com/), configura un cliente OAuth de tipo aplicación web y autoriza el origen JavaScript `http://localhost:5173`.
2. Coloca el ID público del cliente en `GOOGLE_CLIENT_ID` del backend. Debe coincidir con la constante `GOOGLE_CLIENT_ID` de [src/data/auth.js](Hecma-FrontEnd/src/data/auth.js). Si creaste un cliente propio, cambia también esa constante.
3. Reinicia Vite después de cambiar el frontend. Usa **Continuar con Google** en la pantalla de acceso.

El frontend solo necesita el identificador público. Mantén cualquier secreto de cliente fuera de React.

### Correo con Gmail

Configura una cuenta de prueba con verificación en dos pasos y genera una [contraseña de aplicación](https://myaccount.google.com/apppasswords) si tu cuenta lo permite.

| Variable | Valor |
| --- | --- |
| `MAIL_HOST` | `smtp.gmail.com` |
| `MAIL_PORT` | `587` |
| `MAIL_USERNAME` y `MAIL_FROM` | Correo de la cuenta que enviará los mensajes |
| `MAIL_PASSWORD` | Contraseña de aplicación sin espacios |
| `HECMA_CONTACT_EMAIL` | Destinatario de las consultas de contacto |

El comprobante de pago llega al correo escrito en el checkout. Si el pedido figura como pagado y el mensaje no llega, revisa spam y los registros de pedidos antes de volver a pagar.

### Aplica los cambios del backend

En la terminal 1, dentro de **Hecma-BackEnd**, recrea los servicios que leen esas variables. Espera a que arranquen y comprueba de nuevo el estado de la API.

```bash
docker compose up -d --force-recreate --no-deps auth-service pedidos-service
docker compose restart gateway
docker compose ps
```

## Ejecuta las pruebas

Abre otra terminal en **Hecma-FrontEnd**. Puedes ejecutar cada comando por separado. Vitest simula las respuestas del inicio de pago, así que estas pruebas no realizan cobros.

| Tarea | Comando |
| --- | --- |
| Todas las pruebas | `npm test` |
| Solo los dos casos de Webpay | `npm test -- test/CheckoutTransbank.test.jsx` |
| Compilar el frontend | `npm run build` |

Para generar el informe de cobertura de todo el frontend, ejecuta lo siguiente y abre `coverage/index.html`.

```bash
npm test -- --coverage --coverage.include='src/**/*.{js,jsx}' --coverage.exclude=src/setupTests.js --coverage.reporter=text --coverage.reporter=html
```

## Detener y volver a iniciar

Para detener React, pulsa **Ctrl + C** en la terminal 2. En la terminal 1, dentro de `Hecma-BackEnd`, ejecuta `docker compose stop`. Los datos de MySQL se conservan. Evita `docker compose down -v` si quieres conservarlos.

La siguiente vez, abre dos terminales en la raíz del repositorio. No necesitas volver a generar las claves.

**Terminal 1**

```bash
cd Hecma-BackEnd
docker compose up -d
```

**Terminal 2**

```bash
cd Hecma-FrontEnd
VITE_API_URL=http://localhost:8081/api npm run dev -- --strictPort
```

Si descargaste cambios del backend, usa `docker compose up -d --build`. Si cambiaron las dependencias del frontend, ejecuta `npm ci` antes de iniciar Vite.

## Si algo falla

Ejecuta los comandos de Docker Compose dentro de `Hecma-BackEnd`, donde está [compose.yaml](Hecma-BackEnd/compose.yaml).

| Síntoma | Qué revisar |
| --- | --- |
| `no configuration file provided` | Ejecuta `pwd` y `ls`. Debes ver `compose.yaml`. |
| Puerto ocupado | Revisa `docker ps`. Comprueba los puertos 5173, 8081 y 3307. Si cambias 8081, actualiza también la URL de React y la de retorno de Webpay. |
| La tienda abre pero la API falla | Revisa `VITE_API_URL`, reinicia Vite y comprueba en la pestaña Red del navegador que la petición llegue a 8081. |
| Error 502 al arrancar | Espera a que los servicios terminen de iniciar. Revisa `docker compose ps -a` y `docker compose logs --tail=60 gateway pedidos-service`. |
| Error 502 solo al pagar | Ejecuta `docker compose exec pedidos-service getent hosts webpay3gint.transbank.cl`. Si no devuelve una dirección, revisa el DNS de Docker. Tras cambiar de red, prueba `docker compose restart pedidos-service gateway`. |
| Error 503 en Google o Webpay | Comprueba los valores en `.env` y recrea los servicios afectados. Verifica que editaste la copia correcta. |
| Error SMTP 535 | Revisa la cuenta remitente y la contraseña de aplicación. Recrea `pedidos-service` para cargar los cambios. |
| Error al leer archivos PEM | Comprueba que ambos archivos del paso 3 existan, sean archivos legibles y pertenezcan al mismo par de claves. |

Si necesitas compartir registros, oculta contraseñas, tokens, cookies y datos personales.
