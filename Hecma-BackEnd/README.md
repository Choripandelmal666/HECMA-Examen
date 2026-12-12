# Pagos con Transbank

El checkout usa Webpay Plus. Configura estas variables en el entorno de Docker Compose o en el entorno del servicio `hecma-pedidos`:

```env
TRANSBANK_COMMERCE_CODE=<codigo-de-comercio>
TRANSBANK_API_KEY=<llave-secreta>
TRANSBANK_ENVIRONMENT=integration
TRANSBANK_RETURN_URL=http://localhost:8080/api/pagos/transbank/retorno
HECMA_FRONTEND_URL=http://localhost:5173
```

Obtén las credenciales de integración desde Transbank. Para producción, cambia `TRANSBANK_ENVIRONMENT` a `production` y configura `TRANSBANK_RETURN_URL` con una URL HTTPS pública que llegue al gateway; configura `HECMA_FRONTEND_URL` con el dominio público del frontend. No guardes las llaves en el repositorio.

## Correos

El backend envía un comprobante al correo ingresado en el checkout cuando Transbank confirma el pago, y notifica los mensajes de contacto a `rodrigoneiraosses@gmail.com`.

Para activar los envíos con Gmail:

1. En la cuenta Gmail que enviará los correos, activa la verificación en dos pasos.
2. En la configuración de seguridad de esa cuenta, genera una contraseña de aplicación.
3. En el `.env` ubicado junto a `compose.yaml`, pega la contraseña de aplicación:

```env
MAIL_PASSWORD=tu-contraseña-de-aplicación
```

El proyecto ya usa `rodrigoneiraosses@gmail.com` como cuenta remitente y destinatario de los avisos. `MAIL_PASSWORD` es la contraseña de aplicación de esa cuenta, no la contraseña normal de Gmail ni las credenciales de Transbank. Si Google muestra la contraseña separada por espacios, escríbela sin espacios. Mantén `.env` fuera del repositorio y reinicia el servicio con `docker compose up --build` después de cambiarla.
