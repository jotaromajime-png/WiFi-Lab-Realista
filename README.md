# WiFi Lab Realista Android

Laboratorio educativo para Android (minSdk 23, compileSdk 35, Kotlin/JDK 17).

## Datos medidos y simulaciones: separación obligatoria

- **Escáner Wi-Fi real:** consulta `WifiManager.scanResults` en el dispositivo. Muestra SSID entregado por Android, BSSID cuando esté disponible, RSSI, frecuencia, canal, capacidades y antigüedad de la lectura.
- **Restricciones Android:** requiere permisos de ubicación y dispositivos cercanos según la versión del sistema, Wi-Fi encendido y, en determinadas versiones, servicios de ubicación activos. Android limita la frecuencia de escaneo y puede devolver resultados almacenados en caché.
- **Simulaciones:** los escenarios de diccionario/fuerza bruta, postura defensiva y eventos de laboratorio usan modelos locales sintéticos. No representan ataques ni eventos que hayan ocurrido en el aire.
- **Sin inyección ni interferencia:** no transmite beacons de spam, no desautentica clientes, no genera floods por radio, no captura handshakes y no intenta acceder a redes ajenas.
- **SSID ocultos:** el sistema solo muestra lo que Android reporta. Un SSID no anunciado no se puede recuperar de forma fiable con la API pública de escaneo.
- **Tráfico/paquetes:** la versión actual no captura paquetes ni inspecciona el tráfico de otras aplicaciones. No se debe etiquetar una simulación como captura real.

## Privacidad

El escaneo se realiza localmente en el teléfono. La aplicación no envía datos a servidores y no solicita permiso INTERNET. Las contraseñas introducidas en el auditor se analizan localmente y no se registran.

## Compilar APK

La acción de GitHub **Build Android APK** compila con JDK 17 y Gradle 8.9. Ejecutar desde Actions y descargar el artefacto `WiFi-Lab-Realista-debug`.

Compilación local: instalar JDK 17 y Gradle 8.9+, luego ejecutar `gradle assembleDebug`.

## Resultados

Cada lectura Wi-Fi procede del dispositivo y lleva antigüedad por punto de acceso. Si Android limita el escaneo, la aplicación lo informa en lugar de inventar redes.
