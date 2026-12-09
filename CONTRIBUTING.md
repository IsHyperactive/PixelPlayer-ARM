# Contribuir a PixelPlayer

Este proyecto se enfoca exclusivamente en **Windows ARM64 nativo**. Las contribuciones deben preservar ese objetivo y no introducir dependencias nativas x64 ni rutas de distribución para otros sistemas.

## Requisitos

- Windows ARM64.
- JDK 21 ARM64.
- Git.
- 7-Zip para preparar `libmpv`.
- Conexión a Internet para descargar dependencias.

La compilación debe ejecutarse en un entorno ARM64 real. Una compilación x64 mediante emulación no cuenta como validación final.

## Preparar el entorno

```powershell
git clone https://github.com/IsHyperactive/PixelPlayer-ARM.git
cd PixelPlayer-ARM
.\\gradlew.bat run
```

## Verificación antes de enviar cambios

```powershell
.\\gradlew.bat test
.\\gradlew.bat check
.\\gradlew.bat packageExe createDistributable
```

Comprueba que el runner y Java sean ARM64, que `libmpv-2.dll`, las DLL y el runtime incluidos sean ARM64, y que el instalador resultante sea ARM64. No elimines ni degrades funciones existentes.

## Commits

Utilizamos [Conventional Commits](https://www.conventionalcommits.org/): `feat`, `fix`, `perf`, `refactor`, `build`, `ci`, `docs` y `chore`.

## Pull requests

1. Crea una rama basada en `main`.
2. Describe el problema y el cambio.
3. Ejecuta las pruebas y la compilación ARM64.
4. Adjunta capturas si modificas la interfaz.
5. Abre el pull request contra `main`.

Los informes de errores deben incluir versión de Windows, modelo del dispositivo, versión de PixelPlayer, pasos para reproducir y registros relevantes.
