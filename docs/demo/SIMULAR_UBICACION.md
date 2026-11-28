# Simular la ubicación en el emulador (demo)

## Key del mapa (CARTO)
El estilo limpio del mapa necesita una key de CARTO. **No se commitea**: cada integrante la agrega en su `local.properties` (raíz del proyecto, ignorado por git):
```
CARTO_API_KEY=la_key_del_grupo
```
Sin key la app igual funciona, pero usa el estilo estándar de OpenStreetMap (con íconos de comercios). Después de agregarla hay que volver a compilar.

La app usa `LocationManager` con el proveedor GPS, así que funciona con cualquier imagen del emulador.

## Ubicación fija
1. Con el emulador abierto, clic en `⋯` (Extended controls) → **Location**.
2. Buscá un lugar en el mapa o escribí latitud/longitud y presioná **Set location**.

## Ruta en movimiento (recomendado para la demo)
1. Extended controls → Location → pestaña **Routes** (o **GPX/KML data** → **Load GPX/KML**).
2. Cargá `docs/demo/ruta-demo.gpx`: recorrido por calles de CABA (~5,7 km, unos 9 min a 1x) desde Plaza Italia hasta Av. Corrientes ~1234, con varias vueltas (Santa Fe, Azcuénaga, Viamonte, Paraguay, Riobamba, Uruguay).
3. Elegí la velocidad y presioná **Play route**. Se puede activar *Repeat playback*.

## Secuencia de la demo
1. Iniciá sesión y presioná **Entrar en Servicio**: aceptá los permisos de ubicación y notificaciones.
2. Aparece la notificación persistente "SISVE activo" con el botón **Salir de servicio**.
3. Reproducí la ruta GPX: la ubicación se envía cada N segundos (configurable en Configuración).
4. Generá un llamado con el POST documentado en [`mock-server/README.md`](../../mock-server/README.md) y aceptalo: el mapa muestra la ambulancia, el destino, la línea y la distancia.

## Cámaras del emulador (foto de acceso y escaneo de QR)

El emulador tiene dos cámaras virtuales independientes. Con **una sola webcam física** no se pueden alimentar las dos a la vez: si se mapean ambas a `webcam0`, Android reporta `Number of camera devices: 1` y la app deja de encontrar la frontal.

Configuración recomendada en `~/.android/avd/<AVD>.avd/config.ini`:

```
hw.camera.front=webcam0
hw.camera.back=virtualscene
```

Y al levantar el emulador, se carga un QR como póster en la pared de la escena 3D:

```sh
emulator -avd <AVD> -camera-front webcam0   -virtualscene-poster wall=docs/demo/qr/amb-001-movil-01.png
```

Con eso:

| Pantalla | Cámara que usa | Qué se ve |
|---|---|---|
| Foto de inicio de sesión | Frontal | La webcam real de la PC |
| Escanear QR de la ambulancia | Trasera | La escena 3D con el QR en la pared, escaneable |

Lo que **no** funciona, y está medido:

- `front=webcam0` + `back=webcam0` → una sola cámara, `Facing: Back`. El escaneo anda, la foto de acceso falla.
- `front=webcam0` + `back=none` → una sola cámara, `Facing: Front`. La foto anda, el escáner queda en negro: `play-services-code-scanner` pide la trasera y no expone una opción para cambiarla.

## QR de las ambulancias

En [`qr/`](qr/) hay QR ya generados con el payload que espera `AmbulanceQrPayload`:

| Archivo | Unidad | Patente | Intervalo GPS |
|---|---|---|---|
| `amb-001-movil-01.png` | AMB-001 | AB 123 CD | 10 s |
| `amb-002-movil-02.png` | AMB-002 | AC 456 EF | 10 s |
| `amb-005-movil-05.png` | AMB-005 | AE 845 ZX | 5 s |

El contenido es un JSON plano; cualquier otro QR da "Código QR inválido o datos incompletos":

```json
{"ambulanceId":"AMB-001","licensePlate":"AB 123 CD","serverUrl":"http://10.0.2.2:8585/api/v1/","gpsIntervalSeconds":10}
```

`serverUrl` debe ser `10.0.2.2` (el host visto desde el emulador), nunca `127.0.0.1`, que apunta al propio emulador.

## Notas
- El recorrido por calles lo calcula OSRM (servidor público de demostración) y los tiles los sirve CARTO; si no hay internet, el mapa muestra una línea recta punteada.
- El mapa (tiles) y la geocodificación de la dirección necesitan internet en el emulador.
- La geocodificación necesita Google Play Services en la imagen del emulador; si falla, el mapa avisa y muestra solo la posición actual.
- Para ver el GPS desactivado: Quick settings del emulador → apagar *Location*.
