# UniInvent

¿Tienes un negocio y quieres saber con certeza cuánto estás ganando realmente?

UniInvent es una aplicación ligera, veloz y totalmente offline que transforma tu teléfono en el centro de mando de tu negocio: productos, existencias, ventas diarias, ganancias y recuperación de la inversión, todo concentrado en una sola pantalla.

Desarrollada por **UnicornioSoftware**. Copyright © 2026 UnicornioSoftware. Todos los derechos reservados.

## Lo que puedes hacer

- Administrar productos y categorías con costo, precio, existencias y nivel mínimo.
- Registrar ventas de varios artículos en una sola operación mediante un carrito editable.
- Consultar tus ventas por día en un calendario y revisar el resumen de cada fecha.
- Ver tus cifras con claridad: ganancia real, ingresos del día, ventas del mes e inversión recuperada.
- Recibir avisos cuando las existencias estén bajas para no quedarte sin mercancía.
- Exportar e importar tus datos en CSV para respaldarlos o transferirlos entre dispositivos.
- Personalizar la aplicación: nombre del negocio, moneda, nivel mínimo de existencias y un tema oscuro cómodo para usar de noche.

## Pensada para el día a día

- Funciona sin conexión a internet, ideal para negocios con conectividad limitada.
- Sin anuncios ni rastreadores.
- Muy ligera: menos de 1 MB.
- Interfaz en español, clara y con tema oscuro.
- Tus datos se guardan únicamente en tu teléfono; tú decides cuándo exportarlos.
- Botones, pestañas, filtros y ventanas modales con iconos de Font Awesome.

## Novedades de la versión 1.0.3

- Ventanas modales con estilo propio de escritorio: barra de título con icono, botón de cerrar, cuerpo desplazable y pie con acciones. No se cierran al tocar fuera; solo con sus botones.
- Todos los botones, pestañas, filtros y opciones llevan su icono de Font Awesome (calendario, tienda, deudas, efectivo, fiado, categorías, stock y más).
- Los importes se muestran siempre con dos decimales.
- Acuerdo de licencia con texto justificado y versión 1.0.3.
- El texto "Falta:" aparece en negritas en el cobro de ventas.
- Nuevo sistema de importación CSV: restaura un respaldo o agrega datos sin duplicar productos.
- Exportación CSV mejorada para compartir y respaldar tu información.
- Hora de las ventas en formato de 12 horas (hh:mm:ss AM/PM).
- Nombre, paquete y firma propios de UnicornioSoftware.

## Ideal para tiendas, bodegas, cafeterías, emprendedores y cualquier negocio que quiera dejar de adivinar y empezar a tomar el control.

## Detalles técnicos

- Paquete: `com.unicorniosoftware.uniinvent`
- Versión: 1.0.3 (versionCode 103)
- Android mínimo: 5.0 (API 21)
- Java, sin dependencias externas de terceros (solo Android SDK)
- Base de datos SQLite local: `uniinvent.db`
  - Tablas: `products`, `categories`, `sales`, `customers`, `debts`, `debt_payments`
  - Índices: `idx_sales_date`, `idx_debts_customer`, `idx_payments_debt`
- 5 pestañas: Inicio, Inventario, Ventas, Deudas y Ajustes.
- Datos y ajustes solo en el dispositivo. La app no pide permiso de Internet.

## Estructura del proyecto

- `app/src/main/java/com/unicorniosoftware/uniinvent/`
  - `MainActivity`: pestañas y navegación.
  - `DashboardScreen`, `InventoryScreen`, `SalesScreen`, `DebtsScreen`, `SettingsScreen`: pantallas.
  - `Db`: base SQLite y lógica de negocio.
  - `Csv`, `CsvImport`: exportar e importar CSV.
  - `Ui`, `Modal`, `License`: interfaz, iconos, ventanas modales y acuerdo de licencia.
- `app/src/main/assets/fonts/fa-solid-900.ttf`: fuente Font Awesome Free (licencia en `FontAwesome-LICENSE.txt`).
- `app/src/main/res/`: iconos, tema y colores.

## Compilar

Requisitos: JDK 17 o superior y Android SDK (plataforma 36, build-tools 36).

```bash
export JAVA_HOME="C:/Program Files/Eclipse Adoptium/jdk-21.0.12.101-hotspot"
export ANDROID_HOME="C:/Users/kakyc/AppData/Local/Android/Sdk"
./gradlew assembleRelease
```

El APK firmado queda en `app/build/outputs/apk/release/app-release.apk`.

`local.properties` no se sube al repositorio. Créalo con la ruta de tu Android SDK:

```properties
sdk.dir=C:/Users/kakyc/AppData/Local/Android/Sdk
```

## Firma de producción

La clave de producción está en `app/release.keystore` y se guarda en este repositorio
privado para no perderla. Úsala siempre para publicar actualizaciones de UniInvent.

- Archivo: `app/release.keystore`
- Alias: `uniinvent`
- Contraseña del almacén y de la clave: `UnicornioSoftware-2026`
- Titular: `CN=UnicornioSoftware, OU=UniInvent, O=UnicornioSoftware, C=CU`
- SHA-256: `58:AD:79:28:C3:15:F8:6A:52:41:74:C9:06:7F:F9:11:BB:8D:9A:3F:C1:6B:26:AE:86:D2:F7:8A:4D:FE:AB:EF`

No cambies esta clave ni la compartas: las actualizaciones deben firmarse con la misma.
El repositorio debe seguir siendo privado.

## Créditos

- Iconos: [Font Awesome Free](https://fontawesome.com) 6.x, licencia SIL OFL 1.1 / CC BY 4.0 (ver `app/src/main/assets/fonts/FontAwesome-LICENSE.txt`).
