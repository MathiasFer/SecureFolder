# SecureFolder 🔐

SecureFolder es una aplicación de Android diseñada para proteger el acceso a otras aplicaciones mediante autenticación biométrica avanzada. Permite al usuario seleccionar qué aplicaciones desea "asegurar" y requiere una validación de identidad (huella, rostro o PIN/Patrón) cada vez que se intenta acceder al contenido.

## ✨ Características

- **Protección Biométrica:** Implementación de `androidx.biometric` compatible con `BIOMETRIC_STRONG`, `BIOMETRIC_WEAK` y `DEVICE_CREDENTIAL`.
- **Gestión de Sesión:** Bloqueo automático cuando la app pasa a segundo plano para garantizar la privacidad.
- **Selector de Apps:** Interfaz intuitiva para elegir qué aplicaciones instaladas en el dispositivo deben ser protegidas.
- **Tutorial Animado:** Integración de GIFs con `android-gif-drawable` para guiar al usuario en caso de fallos de autenticación.
- **Arquitectura Moderna:** Uso de Gradle Version Catalogs (`libs.versions.toml`) para una gestión de dependencias limpia.

## 🛠️ Requisitos de Desarrollo (Stack Tecnológico)

A diferencia de Python con su `requirements.txt`, este proyecto gestiona sus dependencias en `gradle/libs.versions.toml`.

| Dependencia | Propósito |
| :--- | :--- |
| **AndroidX Biometric** | Gestión de seguridad y sensores biométricos. |
| **Android Gif Drawable** | Visualización de tutoriales animados. |
| **Material Components** | Interfaz de usuario bajo estándares Material 3. |
| **PrefsHelper / AppUtils** | Utilidades para persistencia y escaneo de paquetes. |

### Requisitos de entorno:
- **Android Studio** Ladybug o superior.
- **JDK 17** o superior.
- **Gradle 9.1** (Configurado vía Gradle Wrapper).
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 35 (Android 15)

## 🚀 Instalación y Uso

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/TU_USUARIO/SecureFolder.git
   ```
2. **Abrir en Android Studio:**
   Selecciona la carpeta raíz y espera a que Gradle sincronice las dependencias.
3. **Ejecutar:**
   Conecta un dispositivo físico (recomendado para probar biometría) y presiona `Run`.

## 📸 Demo Visual
La app incluye un `GifImageView` que se activa si la autenticación es cancelada, permitiendo al usuario reintentar el acceso de forma amigable.

---
Desarrollado con ❤️ para Android.
