# LM Assistant — App Android con IA Local

App Android de chat que se conecta a un modelo LLM local corriendo en LM Studio.

## Estructura del proyecto

```
app/
├── build.gradle
├── src/main/
│   ├── AndroidManifest.xml
│   └── java/com/example/lmassistant/
│       ├── data/
│       │   └── LmStudioApi.kt          ← Retrofit + data classes
│       ├── viewmodel/
│       │   └── ChatViewModel.kt        ← Lógica de negocio
│       └── ui/
│           └── ChatScreen.kt           ← Jetpack Compose UI
```

## Requisitos

- Android Studio Hedgehog o superior
- SDK mínimo: 26 (Android 8)
- LM Studio corriendo en tu PC con un modelo cargado

## Configuración

### En LM Studio (PC)
1. Descarga un modelo pequeño (Phi-3 Mini, Gemma 2B, TinyLlama)
2. Ve a "Local Server" → selecciona el modelo → activa CORS
3. Click en "Start Server" → Puerto 1234

### En Android Studio
- Emulador: ya usa `10.0.2.2` (apunta a localhost del PC)
- Dispositivo físico: cambia el host en `LmStudioApi.kt` a la IP local de tu PC (ej. `192.168.1.100`)
