# GasoilRadar – Android (v0.1)

App nativa Android para comparar **presupuestos de gasóleo C** por código postal en España. Sin registro, sin anuncios y sin servidor.

## Funciones reales de esta versión

- Código postal editable (cualquier código postal de España).
- Cantidad de litros editable.
- Directorio de enlaces de consulta a distribuidores: Repsol, AVIA, Clickgasoil, Codisoil, Premira y Petrolis.
- Apertura del sitio de cada distribuidor para consultar cobertura y precio final.
- Registro local del presupuesto recibido (importe total, cantidad, CP, fecha y si incluye IVA/transporte).
- Comparación por coste total y €/litro de los presupuestos guardados que son comparables.
- Histórico conservado en el dispositivo usando SharedPreferences.

**IMPORTANTE:** esta versión **NO obtiene precios automáticamente**, **NO verifica la cobertura de las empresas**, **NO compara ofertas en tiempo real** y **NO envía alertas**. El directorio no implica que todas las empresas repartan en cada CP. Se muestran exclusivamente presupuestos introducidos por la persona usuaria, identificados como tales. No es una aplicación para completar compras.

## Compilar un APK sin instalar Android Studio

El archivo `.github/workflows/android.yml` construye un APK de prueba en **GitHub Actions** con Java 17, Android SDK 35, Gradle 8.9 y Android Gradle Plugin 8.7.3.

1. Sube el contenido de esta carpeta a la raíz del repositorio GitHub (no el ZIP cerrado).
2. En la pestaña **Actions** busca **Compilar APK Android**. Si GitHub lo requiere, habilita Actions y pulsa **Run workflow**.
3. Abre una ejecución correcta y descarga el artefacto **GasoilRadar-APK**.
4. Descomprime el artefacto y abre `app-debug.apk` en Android. Android puede pedir permiso para instalar apps desde esa fuente.

No se debe publicar este APK de desarrollo en Google Play. Para distribución pública necesitará una firma de lanzamiento, pruebas, política de privacidad y verificación del suministro de datos.

## Fuentes de los enlaces (consultar cobertura)

- https://pidetugasoleo.repsol.es/
- https://compragasoleo.aviaenergias.es/
- https://www.clickgasoil.com/
- https://gasoleodecalefaccion.es/
- https://premira.es/gasoil_particulares
- https://www.petrolis.es/

La cobertura territorial, los precios y las condiciones de entrega deben verificarse directamente con el distribuidor.

## Futuro

Conectar APIs autorizadas de distribuidores, normalizar precio con IVA/transporte, registrar vigencia del presupuesto y añadir alertas reales. No se debe mostrar un precio simulado como precio de venta.
