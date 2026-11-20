# WiFi Lab Realista Android 2.0

Laboratorio educativo offline para Moto G15 y Android 6+. La app funciona sin Internet y no solicita permisos de Wi-Fi, ubicación ni red.

## Funciones que sí funcionan
- Escenarios reproducibles con perfiles ficticios WPA2/WPA3.
- Simulación de diccionario y fuerza bruta sobre un **modelo matemático sintético**, no sobre redes ni handshakes reales.
- Estimación de resistencia usando entropía aproximada y velocidad de prueba configurable dentro del escenario.
- Registro cronológico de eventos, intentos simulados y tiempo estimado.
- Blue Team: recomendaciones y controles defensivos con efecto visible en el escenario.
- Auditor local de una contraseña introducida voluntariamente: análisis en el dispositivo, sin transmitirla.

## Límites explícitos
No escanea redes, no captura paquetes, no obtiene handshakes, no intenta conectarse a puntos de acceso y no descubre contraseñas reales. Los resultados del ataque son simulaciones deterministas para aprender y comparar defensas. La app no tiene permiso INTERNET.

## Generar APK
1. Sube el contenido de este proyecto a un repositorio GitHub.
2. Abre **Actions** y ejecuta **Build Android APK** (o haz push a `main`).
3. Descarga el artefacto `WiFi-Lab-Realista-debug`.
4. Instala `app-debug.apk` en Android habilitando instalación desde esa fuente.

También puedes compilar localmente con JDK 17 y Gradle 8.9+ mediante `gradle assembleDebug`.

## Requisitos
Android Studio/Gradle para compilar. El ZIP contiene el código fuente; no contiene un APK precompilado.
