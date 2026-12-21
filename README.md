# UnInvent

¿Tienes un negocio y quieres saber con certeza cuánto estás ganando realmente?

UnInvent es una aplicación ligera, veloz y totalmente offline que transforma tu teléfono en el centro de mando de tu negocio: productos, existencias, ventas diarias, ganancias y recuperación de la inversión, todo concentrado en una sola pantalla.

Desarrollada por **Kaky-Franklyn Ramos Lamadrid**. Copyright © 2026 UnicornioSoftware. Todos los derechos reservados.

## Lo que puedes hacer

- Administrar productos y categorías con costo, precio, existencias y nivel mínimo.
- Registrar ventas de varios artículos en una sola operación mediante un carrito editable.
- Consultar tus ventas por día en un calendario y revisar el resumen de cada fecha.
- Ver tus cifras con claridad: ganancia real, ingresos del día, ventas del mes e inversión recuperada.
- Recibir avisos cuando las existencias estén bajas para no quedarte sin mercancía.
- Exportar e importar tus datos en CSV para respaldarlos o transferirlos entre dispositivos (botones lado a lado en Ajustes). La exportación usa el selector de archivos de Android y las ventas conservan su hora. Se puede compartir el archivo al terminar.
- Personalizar la aplicación: nombre del negocio, moneda, nivel mínimo de existencias y un tema oscuro cómodo para usar de noche.
- Compartir tus datos por WhatsApp: enlace directo a la conversación con un mensaje personalizable que incluye nombre del negocio, dirección, teléfono, correo y número de WhatsApp, con botones para copiar el mensaje o enviarlo.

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
- Avisos (toasts) propios con barra de título por tipo (Notificación, Información, Éxito, Advertencia, Error), botón de cerrar y barra de progreso de 8 segundos, al estilo de ventana de escritorio.
- Filtros con color: Pendientes azul, Vencidas rojo y Todas verde en Deudas; Todos azul y Stock bajo rojo en Inventario; Efectivo verde y Fiado ámbar en Ventas.
- En Ajustes: datos del negocio ampliados (dirección, teléfono, correo y WhatsApp) y sección WhatsApp con mensaje personalizable y botones «Copiar mensaje» y «Enviar a WhatsApp».
- Importar CSV y Exportar CSV aparecen uno al lado del otro en Ajustes.
- Botón «Crear Datos de Ejemplo» en Ajustes, encima de «Borrar todos los datos»: agrega 150 productos, 30 categorías, 30 clientes, 250 ventas con horas distintas y 75 deudas de todos los tipos.
- Botón «Cerrar aplicación» en Ajustes, con confirmación antes de cerrar UnInvent.
- Todas las fechas muestran el año, por ejemplo «Sábado 19 de diciembre de 2026» o «19 dic. 2026».
- Datos de ejemplo y esquema de base de datos incluidos en el repositorio (`datos_ejemplo.csv`, `univent_demo.db` y `estructura_bd.txt`).

## Ideal para tiendas, bodegas, cafeterías, emprendedores y cualquier negocio que quiera dejar de adivinar y empezar a tomar el control.

## Detalles técnicos

- Paquete: `com.unicorniosoftware.uniinvent`
- Versión: 1.0.4 (versionCode 104)
- Android mínimo: 5.0 (API 21)
- Java, sin dependencias externas de terceros (solo Android SDK)
- Base de datos SQLite local: `uniinvent.db` (esquema versión 5)
  - Tablas: `products`, `categories`, `sales`, `customers`, `debts`, `debt_payments`
  - Índices: `idx_sales_date`, `idx_debts_customer`, `idx_payments_debt`
  - `products` incluye `barcode` (código de barras en texto, conserva ceros a la izquierda) y `expiry_date` (vencimiento opcional).
  - Fechas guardadas como texto legible: `date` y `due_date` en `YYYY-MM-DD`; `created_at` en `YYYY-MM-DD HH:MM:SS`. Las versiones anteriores migran sus marcas numéricas al abrir la app.
- 5 pestañas: Inicio, Inventario, Ventas, Deudas y Ajustes.
- Datos y ajustes solo en el dispositivo. La app no pide permiso de Internet.

## Estructura del proyecto

- `app/src/main/java/com/unicorniosoftware/uniinvent/`
  - `MainActivity`: pestañas y navegación.
  - `DashboardScreen`, `InventoryScreen`, `SalesScreen`, `DebtsScreen`, `SettingsScreen`: pantallas.
  - `Db`: base SQLite y lógica de negocio.
  - `Csv`, `CsvImport`: exportar e importar CSV.
  - `Ui`, `Modal`, `AppToast`, `License`: interfaz, iconos, ventanas modales, avisos y acuerdo de licencia.
- `app/src/main/assets/fonts/fa-solid-900.ttf`: fuente Font Awesome Free (licencia en `FontAwesome-LICENSE.txt`).
- `app/src/main/res/`: iconos, tema y colores.
- `.github/workflows/android-build.yml`: compilación automática del APK en GitHub Actions.
- `estructura_bd.txt`: estructura de la base de datos SQLite (tablas, columnas, índices y DDL).
- `datos_ejemplo.csv`: datos de ejemplo compatibles con Ajustes > Importar CSV (150 productos de impresión, ropa, calzado y aseo; 30 categorías; 30 clientes; 250 ventas con horas distintas y 75 deudas de todos los tipos). También se incluye en los assets de la app para el botón «Crear Datos de Ejemplo».
- `univent_demo.db`: base SQLite de demostración con esos mismos datos.

## Control de versiones y compilación automática

Cada `git push` a `main` ejecuta el workflow **Android Build (UnInvent)** en GitHub Actions:

1. Prepara JDK 17 y Android SDK (plataforma 36 y build-tools 36).
2. Compila el APK release con la clave de producción incluida en el repositorio privado.
3. Sube el APK como artefacto del workflow.
4. Publica una **prerelease** en GitHub con el tag `build-<número de ejecución>`.

También se ejecuta en cada Pull Request (solo compila y sube el artefacto) y se puede lanzar a mano con **Run workflow**.
Para una versión estable, crea y sube un tag `vX.Y.Z` (por ejemplo `v1.0.3`): el workflow publica una release con el APK adjunto.

El APK local se genera con `./gradlew assembleRelease`; el de GitHub queda en la ejecución del workflow y en las Releases.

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
privado para no perderla. Úsala siempre para publicar actualizaciones de UnInvent.

- Archivo: `app/release.keystore`
- Alias: `uniinvent`
- Contraseña del almacén y de la clave: `UnicornioSoftware-2026`
- Titular: `CN=UnicornioSoftware, OU=UnInvent, O=UnicornioSoftware, C=CU`
- SHA-256: `58:AD:79:28:C3:15:F8:6A:52:41:74:C9:06:7F:F9:11:BB:8D:9A:3F:C1:6B:26:AE:86:D2:F7:8A:4D:FE:AB:EF`

No cambies esta clave ni la compartas: las actualizaciones deben firmarse con la misma.
El repositorio debe seguir siendo privado.

## Créditos

- Iconos: [Font Awesome Free](https://fontawesome.com) 6.x, licencia SIL OFL 1.1 / CC BY 4.0 (ver `app/src/main/assets/fonts/FontAwesome-LICENSE.txt`).
