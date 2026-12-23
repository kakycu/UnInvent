# UnInvent

¿Tienes un negocio y quieres saber con certeza cuánto estás ganando realmente?

UnInvent es una aplicación ligera, veloz y totalmente offline que transforma tu teléfono en el centro de mando de tu negocio: productos, existencias, ventas diarias, ganancias y recuperación de la inversión, todo concentrado en una sola pantalla.

Desarrollada por **Kaky-Franklyn Ramos Lamadrid**. Copyright © 2026 UnicornioSoftware. Todos los derechos reservados.

## Lo que puedes hacer

- Administrar productos y categorías con costo, precio, existencias y nivel mínimo.
- Registrar ventas de varios artículos en una sola operación mediante un carrito editable, con descuento en dinero, impuesto en porcentaje, propina y redondeo opcional al entero.
- Consultar tus ventas por día en un calendario y revisar el resumen de cada fecha.
- Ver tus cifras con claridad: ganancia real, ingresos del día, ventas del mes e inversión recuperada.
- Recibir avisos cuando las existencias estén bajas para no quedarte sin mercancía.
- Exportar e importar tus datos en CSV para respaldarlos o transferirlos entre dispositivos (botones lado a lado en Ajustes). La exportación usa el selector de archivos de Android, conserva la hora de las ventas e incluye el código de barras de los productos; se puede compartir el archivo al terminar.
- Personalizar la aplicación: nombre del negocio, moneda, nivel mínimo de existencias y un tema oscuro cómodo para usar de noche.
- Compartir tus datos por WhatsApp: enlace directo a la conversación con un mensaje personalizable que incluye nombre del negocio, dirección, teléfono, correo y número de WhatsApp, con botones para copiar el mensaje o enviarlo.
- Generar el recibo de venta en PDF con diseño de ticket térmico: datos de contacto del negocio (dirección, teléfono, correo y WhatsApp), desglose de compra con Cant, Producto, P. Unit y Total, subtotal y ajustes del cobro, código de barras real del folio y QR de WhatsApp.
- Reimprimir cualquier venta desde el historial y compartir el recibo en PDF directo por WhatsApp o correo, sin pasar por el selector de carpetas.
- Elegir el formato del recibo PDF: un recibo por página, copia cliente + copia negocio (dos por página) o dos recibos iguales por página.

## Pensada para el día a día

- Funciona sin conexión a internet, ideal para negocios con conectividad limitada.
- Sin anuncios ni rastreadores.
- Muy ligera: el APK release ocupa aproximadamente 3.5 MB.
- Interfaz en español, clara y con tema oscuro.
- Tus datos se guardan únicamente en tu teléfono; tú decides cuándo exportarlos.
- Botones, pestañas, filtros y ventanas modales con iconos de Font Awesome.

## Novedades de la versión 1.0.6

- Ventas: el selector de día o mes ahora usa dos botones de opción («Día» y «Mes») con marca de verificación en el modo activo.
- Inventario: el botón «Filtros» y los botones de anular usan iconos de Font Awesome acordes con su acción.
- Inicio: cambiar entre «Última Semana» y «Mes» en el gráfico conserva la posición de desplazamiento.
- Ajustes: se eliminó el botón «Cerrar aplicación» de la tarjeta «Acerca de».
- Modal «Descarga completa» rediseñado en una sola columna, con textos sin solapes y el detalle de la nueva versión y compilación que se va a instalar.
- Modal «Acerca de»: usa el icono oficial de la aplicación en la cabecera y destaca la tarjeta del autor con un brillo animado y una flecha «>» más visible.
- Botones de actualización con iconos del mismo tamaño y formato.
- Modal de cierre con 3 botones («Sesión», «Cerrar APP», «Cancelar») y texto explicativo con el nombre del usuario en negrita.
- Creación de datos de ejemplo borra todos los datos actuales y los reemplaza; aviso de que no incluyen imágenes.
- Pantalla de iniciar sesión: nuevo botón «<-- Regresar al Inicio» debajo del pie de página.
- Tab Inicio: dropdown con chevron animado para elegir período (Última Semana, Mes, Año) con vista de ventas por año.
- Tab Ajustes: reporte de ventas ahora permite elegir período (Día, Mes, Año) con dropdown animado y muestra totales + gráfico.
- Se agregó el método saleMonths() en Db para obtener los meses con ventas.

## Novedades de la versión 1.0.4

- El modal «¡Todo actualizado!» muestra la versión instalada también en «Versión en repositorio», sin valores fijos.
- Botón «Hoy» en el calendario de ventas y en todos los selectores de fecha.
- El modal de crear/editar producto se puede desplazar y se ajusta al espacio visible cuando aparece el teclado en Android.
- Iconos acordes a cada acción en toda la interfaz: se reemplazaron los «>» genéricos por iconos de editar, correo, calendario y otros según el botón o la opción.
- La exportación e importación CSV incluye la columna «Código de barras» de los productos y conserva los ceros a la izquierda. La sección de ventas usa la cabecera correcta `Fecha,Producto,Cantidad,PrecioUnitario,CostoUnitario,Total,Ganancia,Hora`.
- Datos de ejemplo actualizados: 150 productos con códigos de barras únicos, `univent_demo.db` con esquema versión 7 (incluye `barcode` y `expiry_date` en `products`, y los ajustes de venta en `sales`) y `estructura_bd.txt` al día.
- Recibo de venta en PDF rediseñado como ticket térmico: incluye dirección, teléfono, correo y WhatsApp del negocio, desglose con Cant, Producto, P. Unit y Total, subtotal y ajustes del cobro, código de barras Code 128 del folio y QR de WhatsApp. En ventas fiadas muestra cliente, estado, saldo pendiente y vencimiento.
- En el cobro de ventas se pueden aplicar descuento, impuesto (%), propina y redondeo al entero; el total a cobrar, el cambio, la deuda fiada y la ganancia se actualizan en vivo y se guardan con la venta. El recibo y el detalle del historial muestran el desglose.
- Botón «Reimprimir» en cada venta del historial, además de «Reimprimir / guardar PDF» y envío directo por WhatsApp o correo desde el detalle de la venta.
- Selector de formato del recibo PDF: un recibo por página, copia cliente + copia negocio (dos por página) o dos recibos iguales por página.
- Las bases de datos existentes se migran automáticamente al esquema versión 7 al abrir la app, conservando todas las ventas anteriores.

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
- Versión: 1.0.6 (versionCode 106)
- Android mínimo: 5.0 (API 21)
- Java; usa AndroidX Core 1.13.1 y ZXing Android Embedded 4.3.0 (escáner de códigos de barras) mediante Gradle.
- Base de datos SQLite local: `uniinvent.db` (esquema versión 8)
  - Tablas: `products`, `categories`, `sales`, `customers`, `debts`, `debt_payments`
  - Índices: `idx_sales_date`, `idx_debts_customer`, `idx_payments_debt`
  - `products` incluye `barcode` (código de barras en texto, conserva ceros a la izquierda) y `expiry_date` (vencimiento opcional). `image_path` guarda la ruta relativa de la foto del producto en `files/product_images/`.
  - `sales` incluye `discount`, `tax_rate`, `tax`, `tip` y `rounding` para conservar el desglose de cada venta; las ventas anteriores quedan con esos valores en 0.
  - Fechas guardadas como texto legible: `date` y `due_date` en `YYYY-MM-DD`; `created_at` en `YYYY-MM-DD HH:MM:SS`. Las versiones anteriores migran sus marcas numéricas al abrir la app.
- 5 pestañas: Inicio, Inventario, Ventas, Deudas y Ajustes.
- Para compartir recibos PDF por WhatsApp o correo se usa un `FileProvider` de AndroidX Core (`app/src/main/res/xml/file_paths.xml`, autoridad `${applicationId}.fileprovider`); los PDF se generan en la caché privada de la app (`cache/receipts/`).
- Datos y ajustes solo en el dispositivo. La app usa Internet únicamente para comprobar y descargar actualizaciones; la operación diaria funciona sin conexión.

## Estructura del proyecto

- `app/src/main/java/com/unicorniosoftware/uniinvent/`
  - `MainActivity`: pestañas, navegación, escaneo de códigos de barras y modo del teclado.
  - `DashboardScreen`, `InventoryScreen`, `SalesScreen`, `DebtsScreen`, `SettingsScreen`: pantallas.
  - `Db`: base SQLite y lógica de negocio.
  - `Csv`, `CsvImport`: exportar e importar CSV (incluye productos con código de barras y ventas con hora).
  - `Ui`, `Modal`, `AppToast`, `License`: interfaz, iconos, ventanas modales, avisos y acuerdo de licencia.
  - `AppUpdater`: comprobación de actualizaciones y descarga del APK.
  - `AboutDialog`, `ContactDialog`: información de la app y datos de contacto.
  - `SplashActivity`: pantalla de inicio.
- `app/src/main/assets/fonts/fa-solid-900.ttf`: fuente Font Awesome Free (licencia en `FontAwesome-LICENSE.txt`).
- `app/src/main/res/`: iconos, tema, colores y rutas del `FileProvider` para compartir recibos PDF.
- `.github/workflows/android-build.yml`: compilación automática del APK en GitHub Actions.
- `estructura_bd.txt`: estructura de la base de datos SQLite (tablas, columnas, índices y DDL, esquema versión 8).
- `datos_ejemplo.csv`: datos de ejemplo compatibles con Ajustes > Importar CSV y con la exportación CSV (150 productos de impresión, ropa, calzado y aseo con código de barras; 30 categorías; 30 clientes; 250 ventas con horas distintas y 75 deudas de todos los tipos). También se incluye en los assets de la app para el botón «Crear Datos de Ejemplo».
- `univent_demo.db`: base SQLite de demostración con esos mismos datos y el esquema actual (versión 7, con `barcode` y `expiry_date` en `products` y los ajustes de venta en `sales`).

## Control de versiones y compilación automática

Cada `git push` a `main` ejecuta el workflow **Android Build (UnInvent)** en GitHub Actions:

1. Prepara JDK 17 y Android SDK (plataforma 36 y build-tools 36).
2. Compila el APK release con la clave de producción.
3. Sube el APK como artefacto del workflow.
4. Agrega la sección `build-<número de ejecución>` en la rama `changelog`.
5. Publica la release **UnInvent vX.Y.Z (build N)** en GitHub con el tag `build-<número de ejecución>` y el APK adjunto.

También se ejecuta en cada Pull Request (solo compila y sube el artefacto) y se puede lanzar a mano con **Run workflow**.
Para una versión estable con tag propio, sube un tag `vX.Y.Z` (por ejemplo `v1.0.6`): el workflow publica una release con ese tag y el APK adjunto.

El APK local se genera con `./gradlew assembleDebug` o `./gradlew assembleRelease`; el de GitHub queda en la ejecución del workflow y en las Releases.

## Compilar

Requisitos: JDK 17 o superior y Android SDK (plataforma 36, build-tools 36).

```bash
export JAVA_HOME="C:/Program Files/Eclipse Adoptium/jdk-21.0.12.101-hotspot"
export ANDROID_HOME="C:/Users/kakyc/AppData/Local/Android/Sdk"

# APK debug (pruebas)
./gradlew assembleDebug

# APK release (distribución); -PbuildNumber es opcional y equivale a APP_BUILD
./gradlew assembleRelease -PbuildNumber=60
```

- Debug: `app/build/outputs/apk/debug/UnInvent-1.0.6.apk` (firmado con `debug.keystore`).
- Release: `app/build/outputs/apk/release/UnInvent-1.0.6.apk` (firmado con `release.keystore`).

Si las dependencias ya están en la caché de Gradle, agrega `--offline` para compilar sin conexión. Debug y release usan firmas distintas: para cambiar de una a otra en el mismo teléfono hay que desinstalar primero.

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
