<p align="center">
  <img src="src/main/resources/icons/icon.png" alt="PixelPlayer Desktop icon" height="144"/>
</p>

<h1 align="center">PixelPlayer Desktop</h1>

<p align="center">
  Reproductor de música de escritorio con biblioteca local, reproducción de alta fidelidad, letras sincronizadas e integración con servidores musicales.
</p>

<p align="center">
  <a href="https://github.com/IsHyperactive/PixelPlayer-ARM/releases">
    <img src="https://img.shields.io/github/v/release/IsHyperactive/PixelPlayer-ARM?include_prereleases&logo=github&style=for-the-badge&label=Releases" alt="GitHub releases"/>
  </a>
  <a href="https://github.com/IsHyperactive/PixelPlayer-ARM/actions">
    <img src="https://img.shields.io/github/actions/workflow/status/IsHyperactive/PixelPlayer-ARM/ci.yml?branch=main&style=for-the-badge&logo=githubactions&label=CI" alt="CI status"/>
  </a>
  <img src="https://img.shields.io/badge/Windows-ARM64%20%7C%20x64-blue?style=for-the-badge&logo=windows" alt="Windows ARM64 and x64"/>
  <img src="https://img.shields.io/badge/Linux-x64-orange?style=for-the-badge&logo=linux" alt="Linux x64"/>
  <img src="https://img.shields.io/badge/macOS-12%2B-black?style=for-the-badge&logo=apple" alt="macOS 12 and later"/>
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge" alt="GPL-3.0 license"/>
</p>

PixelPlayer Desktop es la adaptación de escritorio del reproductor PixelPlayer. Este repositorio mantiene la aplicación de escritorio basada en Kotlin y Compose Multiplatform. El trabajo de compatibilidad prioriza Windows ARM64 nativo, sin depender de emulación x64 para la aplicación ni para sus bibliotecas nativas.

> **Estado del proyecto:** desarrollo activo. La compilación y las pruebas automatizadas no sustituyen las pruebas de funcionamiento en cada modelo físico de equipo.

## Contenido

- [Características](#características)
- [Compatibilidad y arquitectura](#compatibilidad-y-arquitectura)
- [Capturas de pantalla](#capturas-de-pantalla)
- [Instalación](#instalación)
- [Compilar desde el código fuente](#compilar-desde-el-código-fuente)
- [Atajos de teclado](#atajos-de-teclado)
- [Tecnologías](#tecnologías)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Contribuir](#contribuir)
- [Licencia y créditos](#licencia-y-créditos)

---

## Características

### Música y reproducción
- Motor de audio basado en `libmpv`.
- Reproducción local con cola, aleatorio y repetición.
- Crossfade, ecualizador gráfico de 10 bandas con preajustes y preamplificación.
- Normalización de volumen ReplayGain y temporizador de apagado.
- Compatibilidad de decodificación con FLAC, MP3, WAV, OGG Vorbis, AAC, M4A, Opus y ALAC.

### Biblioteca musical
- Escaneo recursivo de carpetas y varias ubicaciones.
- Exclusión de directorios y caché SQLite.
- Vistas de canciones, álbumes, artistas y explorador de carpetas.
- Listas de reproducción, favoritos y Daily Mix.

### Servidores y servicios
- Integración con servidores compatibles con Subsonic, incluidos Navidrome.
- Integración con bibliotecas musicales de Jellyfin.
- Compatibilidad con scrobbling de ListenBrainz.

### Letras y metadatos
- Letras sincronizadas y no sincronizadas.
- Formatos LRC estándar y extendido, TTML y otros formatos implementados por el reproductor.
- Ajuste de desfase, salto entre líneas y sincronización por palabra o sílaba cuando el archivo lo permite.
- Búsqueda de letras mediante LRCLIB.
- Detección de archivos de letras locales e importación/exportación.
- Edición individual y por lotes de etiquetas y búsqueda de metadatos y portadas.

### Interfaz de escritorio
- Interfaz Compose Multiplatform con Material 3.
- Temas claros y oscuros, colores dinámicos derivados de las portadas y paletas configurables.
- Panel de cola adaptable, mini reproductor y vista de reproducción ampliada.
- Integración con teclas multimedia del sistema y MPRIS en Linux.

---

## Compatibilidad y arquitectura

| Plataforma | Arquitectura | Notas |
| --- | --- | --- |
| Windows 11 | ARM64 nativa | Objetivo prioritario. Se compila en un runner Windows ARM64 y valida la arquitectura de los binarios nativos empaquetados. |
| Windows 10/11 | x64 | Distribución de escritorio x64. |
| Linux | x64 | Paquetes y distribución para Linux x64. |
| macOS 12 o posterior | Intel y Apple Silicon, según el entorno de compilación | La generación del paquete macOS se realiza desde macOS. |

### Windows ARM64

La prioridad de este repositorio es ofrecer una compilación ARM64 real para equipos como Microsoft Surface Pro X con procesadores SQ1/SQ2.

El flujo de compilación ARM64 comprueba, entre otros puntos:

- Que el runner de Windows sea ARM64.
- Que Java 21 se ejecute como ARM64.
- Que la biblioteca nativa `libmpv` sea ARM64.
- Que las bibliotecas y ejecutables PE incluidos en el paquete sean ARM64.

Estas comprobaciones verifican la arquitectura del paquete. La validación final de experiencia, rendimiento, audio, suspensión y comportamiento de periféricos debe realizarse también en hardware físico.

### Requisitos de ejecución

- **Windows:** las distribuciones empaquetan `libmpv`; no debería ser necesario instalarla por separado.
- **Linux:** se requiere la biblioteca de ejecución de mpv. En Debian/Ubuntu puede instalarse con `sudo apt install libmpv2 mpv`; en Fedora, con `sudo dnf install mpv-libs`.
- **macOS:** puede ser necesario instalar mpv mediante Homebrew si la biblioteca no está incluida en el paquete: `brew install mpv`.

---

## Capturas de pantalla

<p align="center">
  <img src="assets/screenshot1.png" alt="PixelPlayer Desktop: pantalla principal" width="100%"/>
  <em>Pantalla principal y navegación de la biblioteca.</em>
</p>

<p align="center">
  <img src="assets/screenshot2.png" alt="PixelPlayer Desktop: reproducción y letras" width="100%"/>
  <em>Reproducción, colores dinámicos y letras sincronizadas.</em>
</p>

<p align="center">
  <img src="assets/screenshot3.png" alt="PixelPlayer Desktop: biblioteca y cola" width="100%"/>
  <em>Biblioteca musical, controles y cola de reproducción.</em>
</p>

---

## Instalación

Los paquetes publicados, cuando haya una versión disponible, se encontrarán en:

**[Descargar desde GitHub Releases](https://github.com/IsHyperactive/PixelPlayer-ARM/releases)**

Los formatos de distribución previstos por los flujos de compilación son:

| Sistema | Paquete |
| --- | --- |
| Windows x64 | Instalador `.exe` y paquete portable |
| Windows ARM64 | Compilación nativa ARM64, instalador y paquete portable |
| Linux x64 | Paquetes `.deb`, `.rpm` y distribución portable |
| macOS | Imagen de disco `.dmg` |

Comprueba la arquitectura de tu equipo antes de descargar. En Windows ARM64, elige expresamente el paquete ARM64 y no el x64.

Los artefactos de GitHub Actions son compilaciones de CI y pueden ser temporales; no equivalen necesariamente a una versión estable publicada.

---

## Compilar desde el código fuente

### Requisitos

- JDK 21.
- Git.
- Conexión a Internet para descargar dependencias de Gradle.
- Dependencias de desarrollo de mpv en Linux.
- Para generar un paquete Windows ARM64 nativo: Windows ARM64, JDK 21 ARM64 y las herramientas requeridas por el proyecto.

### Clonar el repositorio

```bash
git clone https://github.com/IsHyperactive/PixelPlayer-ARM.git
cd PixelPlayer-ARM
```

### Ejecutar en modo desarrollo

Linux y macOS:

```bash
./gradlew run
```

Windows:

```powershell
.\gradlew.bat run
```

### Generar paquetes

La generación de paquetes depende del sistema operativo anfitrión y de las tareas disponibles para esa plataforma.

Linux:

```bash
./gradlew packageDeb packageRpm createDistributable
```

Windows:

```powershell
.\gradlew.bat packageExe createDistributable
```

macOS:

```bash
./gradlew packageDmg
```

Para crear el paquete Windows ARM64, ejecuta la compilación desde un entorno Windows ARM64 con JDK 21 ARM64. El flujo automatizado correspondiente también puede iniciarse desde la pestaña **Actions** de GitHub.

### Pruebas

```bash
./gradlew test
```

Verificación general:

```bash
./gradlew check
```

En Windows, utiliza `gradlew.bat` en lugar de `./gradlew`.

---

## Atajos de teclado

Pulsa `Ctrl + /` o `F1` dentro de la aplicación para consultar la ayuda de atajos. En macOS, `Command` sustituye a `Ctrl` en los atajos correspondientes.

| Acción | Atajo |
| --- | --- |
| Reproducir / Pausar | `Space` |
| Siguiente canción | `Ctrl + →` |
| Canción anterior | `Ctrl + ←` |
| Avanzar 5 segundos | `→` |
| Retroceder 5 segundos | `←` |
| Subir volumen | `Ctrl + ↑` |
| Bajar volumen | `Ctrl + ↓` |
| Silenciar / Activar sonido | `M` |
| Activar / desactivar aleatorio | `Ctrl + S` |
| Cambiar repetición | `Ctrl + R` |
| Marcar como favorito | `L` |
| Buscar en la biblioteca | `Ctrl + K` |
| Mostrar / ocultar cola | `Ctrl + Q` o `Alt + Q` |
| Pantalla completa | `F11` |
| Volver | `Alt + ←` o `Esc` |
| Avanzar en navegación | `Alt + →` |
| Ayuda de atajos | `Ctrl + /` o `F1` |

---

## Tecnologías

| Área | Tecnología |
| --- | --- |
| Lenguaje | Kotlin |
| Entorno de ejecución | JDK 21 |
| Interfaz | Compose Multiplatform Desktop |
| Diseño | Material 3 y MaterialKolor |
| Audio | libmpv mediante JNA |
| Base de datos | SQLite |
| Inyección de dependencias | Koin |
| Etiquetas de audio | Jaudiotagger y Vorbis Java |
| Red | OkHttp y Kotlinx Serialization |
| Concurrencia | Kotlin Coroutines y Flows |
| Navegación y listas | Navigation Event y Reorderable |

---

## Estructura del proyecto

```text
src/main/kotlin/
├── Main.kt
└── com/kayoi/pixelplayerdesktop/
    ├── cli/             # Herramientas de diagnóstico
    ├── data/            # Persistencia, repositorios, escáner y motor de audio
    ├── di/              # Inyección de dependencias
    ├── domain/          # Modelos y contratos de dominio
    ├── platform/        # Integraciones específicas de cada sistema
    ├── presentation/
    │   ├── components/  # Componentes y controles de interfaz
    │   ├── navigation/  # Navegación
    │   ├── screens/     # Pantallas
    │   └── viewmodel/   # Estado y lógica de presentación
    └── ui/theme/        # Temas, colores y tipografía
```

---

## Contribuir

Se agradecen los informes de errores, las propuestas y las contribuciones. Antes de abrir un pull request:

1. Describe claramente el cambio y el problema que resuelve.
2. Comprueba que no se rompa el comportamiento existente.
3. Ejecuta las pruebas y verificaciones disponibles.
4. Para cambios relacionados con ARM64, comprueba que no se introduzcan bibliotecas o ejecutables x64 en el paquete ARM64.

Consulta también [CONTRIBUTING.md](CONTRIBUTING.md).

## Licencia y créditos

PixelPlayer Desktop se distribuye bajo la licencia **GNU General Public License v3.0 o posterior (GPL-3.0-or-later)**. Consulta el archivo [LICENSE](LICENSE).

Este proyecto de escritorio deriva del ecosistema abierto de PixelPlayer. Se conservan los avisos de autoría y las atribuciones correspondientes a sus componentes y contribuyentes originales. Para consultar las licencias de terceros y los créditos, revisa [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) y [PIXELPLAYER_CONTRIBUTORS.txt](src/main/resources/licenses/PIXELPLAYER_CONTRIBUTORS.txt).

<p align="center">
  <strong>PixelPlayer Desktop</strong><br/>
  Reproductor musical de escritorio, con especial atención a Windows ARM64.
</p>
