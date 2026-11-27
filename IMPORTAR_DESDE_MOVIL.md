# Subir GasoilRadar a GitHub sin instalar nada

## Si el repositorio está vacío

En GitHub, abre `https://github.com/ptornef-lab/GasoilRadar` y pulsa **creating a new file**. Llámalo `README.md`, escribe `# GasoilRadar` y pulsa **Commit changes**. Esto crea la rama `main` para poder iniciar Codespaces.

## Desde el navegador del móvil

1. Descarga el archivo `GasoilRadar-Android-source.zip` proporcionado en ChatGPT.
2. En la web del repositorio, pulsa **Code** > **Codespaces** > **Create codespace on main**. Si la interfaz se ve pequeña en Android, activa «Sitio para ordenador» en el navegador.
3. En el explorador de archivos de Codespaces (columna izquierda), sube el ZIP a la raíz del proyecto (menú contextual **Upload** o arrástralo desde el explorador de archivos).
4. Abre **Terminal** > **New Terminal** y ejecuta:

```bash
unzip -o GasoilRadar-Android-source.zip
rm GasoilRadar-Android-source.zip
git add .
git commit -m "Añadir GasoilRadar Android y compilación APK"
git push
```

5. Abre **Actions** en tu repositorio. Selecciona **Compilar APK Android**, espera a que se complete la ejecución y descarga **GasoilRadar-APK** desde **Artifacts**.
6. Extrae el ZIP descargado de GitHub Actions e instala `app-debug.apk` en tu móvil.

**Nota:** La primera compilación aún no se ha verificado. Si falla, revisa el registro de **Actions** para corregir el error antes de intentar instalar la aplicación.
