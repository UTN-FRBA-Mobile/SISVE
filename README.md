# 🚑 SISVE

Sistema de Información y Seguimiento de Vehículos de Emergencia (SISVE)

**Gestioná los servicios de tu ambulancia desde una sola app.**

SISVE es una app para Android pensada para equipos de ambulancia. Recibí solicitudes de la central, consultá los datos de cada emergencia y seguí el recorrido en el mapa. Durante el servicio, la app comparte la ubicación de la ambulancia con la central.

- **Vinculá tu ambulancia** escaneando su código QR e ingresá con tu PIN.
- **Respondé a los despachos**: recibí notificaciones y aceptá o rechazá las solicitudes de servicio.
- **Consultá el recorrido** hasta el lugar de la emergencia y, si corresponde, hasta el centro de salud.
- **Revisá el historial** de servicios de tu unidad.

## Capturas de pantalla

<p>
  <img src="docs/screenshots/image-login.png" alt="Inicio de sesión con PIN" width="200">
  <img src="docs/screenshots/image-en-servicio.png" alt="Ambulancia en servicio" width="200">
  <img src="docs/screenshots/image-recorrido.png" alt="Recorrido de la ambulancia en el mapa" width="200">
  <img src="docs/screenshots/image-historial.png" alt="Historial de servicios de la ambulancia" width="200">
</p>

> Proyecto desarrollado en el marco de la materia Desarrollo de Aplicaciones para Dispositivos Móviles de la Universidad Tecnológica Nacional - Facultad Regional Buenos Aires (UTN.FRBA).
> 
> Integrantes del Equipo:
> + Dalessio Poisson, Pedro
> + García Frigo, Manuel
> + Herrera, Federico
> + Jugo, Germán Ignacio
> + Martínez, Julián Ezequiel
> + Scarazzato, Ruben Omar


## Objetivos

Los principales objetivos del proyecto son:

Gestionar la identidad de cada ambulancia.

Proporcionar un mecanismo de autenticación mediante PIN.

Registrar los accesos a la aplicación.

Mantener actualizado el estado de la ambulancia.

Obtener y transmitir periódicamente la ubicación GPS.

Recibir despachos de emergencia mediante notificaciones push.

Permitir aceptar o rechazar un despacho.

Mostrar la ubicación de la ambulancia y el destino en un mapa.

Mantener información local cuando no existe conexión a Internet.

Sincronizar automáticamente los datos pendientes cuando se restablece la conexión.

## Funcionalidades
- Autenticación
- Identificación de ambulancia
- Geolocalización
- Despachos de emergencia
- Registro de accesos
- Mapa y seguimiento
- Comunicación con el servidor

## APIs

### APIs del sistema
Como parte del proyecto se utilizan distintas APIs y funcionalidades provistas por el sistema operativo Android:

- Cámara: Captura de fotografía durante el login
- Geolocalización: Obtención periódica de la posición
- Push Notifications: Recepción de despachos
- Foreground Service: Seguimiento de ubicación en segundo plano

### APIs externas

- **Firebase Cloud Messaging (FCM):** recepción de notificaciones de nuevos despachos.
- **OSRM:** cálculo de los recorridos que se muestran en el mapa.
- **CARTO:** imágenes del mapa base.

## UserFlow
![User Flow](docs/UserFlow.png)


## Instalación

Clonar el repositorio:

git clone https://github.com/UTN-FRBA-Mobile/SISVE.git


Ingresar al proyecto:

cd SISVE

Abrir el proyecto desde Android Studio y esperar a que Gradle sincronice las dependencias.

Luego seleccionar un dispositivo físico o emulador y ejecutar la aplicación.

Para correr el servidor mock de login y fotos (Node.js 22+): `cd mock-server && npm ci && npm start`; API base en `http://127.0.0.1:8585/api/v1/`. Usuarios de demo en `mock-server/demo-users.js` (por ejemplo, `AMB-001` / `123456`). Las fotos se guardan en `mock-server/uploads/` (ignorada por Git).

Para generar solicitudes de emergencia:
Ejemplo:
`curl -X POST http://127.0.0.1:8585/internal/v1/ambulances/AMB-001/service-requests`

## Licencia
Este proyecto se distribuye bajo la licencia MIT.

Ver el archivo LICENSE para más información.