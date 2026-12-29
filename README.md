# UnInvent

¿Tienes un negocio y quieres saber con certeza cuánto estás ganando realmente?

UnInvent es una aplicación ligera, veloz y totalmente offline que transforma tu teléfono en el centro de mando de tu negocio: productos, existencias, ventas diarias, ganancias y recuperación de la inversión, todo concentrado en una sola pantalla.

Desarrollada por **Kaky-Franklyn Ramos Lamadrid**. Copyright © 2026 UnicornioSoftware. Todos los derechos reservados.

## Lo que puedes hacer

- Administrar productos y categorías con costo, precio, existencias y nivel mínimo.
- Registrar ventas de varios artículos en una sola operación mediante un carrito editable, con descuento en dinero, impuesto en porcentaje, propina y redondeo opcional al entero. Cada venta guarda el nombre del usuario que la realizó y lo muestra en el detalle y en todos los comprobantes. En «Nueva venta», los productos con stock en cero muestran su importe y el botón «+» en rojo y deshabilitados para evitar agregarlos.
- Consultar tus ventas por día, mes o año, buscar una fecha específica y revisar el resumen de cada período; el historial muestra la cantidad de ventas del día, mes o año seleccionado.
- Ver tus cifras con claridad: ganancia real, ingresos del día, ventas del mes e inversión recuperada.
- Gestionar usuarios con nombre y apellidos, roles, permisos y confirmación cuando un administrador cambia a un rol sin privilegios de administración.
- Recibir avisos cuando las existencias estén bajas para no quedarte sin mercancía.
- Exportar e importar tus datos en CSV para respaldarlos o transferirlos entre dispositivos (botones lado a lado en Ajustes). La exportación usa el selector de archivos de Android, conserva la hora de las ventas, incluye el usuario que realizó cada venta, la forma de pago, la referencia de pago y el código de barras de los productos; se puede compartir el archivo al terminar. Los CSV y respaldos antiguos sin usuario, forma de pago o referencia se siguen importando sin problema.
- Respaldar y restaurar todos tus datos (productos, ventas, clientes, deudas, imágenes y ajustes) desde Ajustes. El modal «Respaldar datos» permite elegir con una casilla si el respaldo se guarda comprimido en gzip (`.json.gz`) o como JSON sin comprimir (`.json`); la restauración reconoce ambos formatos.
- Usar el menú «Herramientas» del header (botón con el símbolo de caja de herramientas, antes de «Caja») para abrir el «Listado de Precios», «Generar Códigos de Barra Imprimibles» o el «Contador de Dinero», una pantalla nativa con denominaciones de pesos cubanos (incluida la de 3 CUP), divisas con su valor del día editable por el administrador, totales siempre visibles, botones flotantes (inicio, salir y final) y la misma cabecera y footer de opciones fijas del resto de la app. El listado de precios muestra y exporta (pantalla, PDF/impresión, Excel y WhatsApp) la columna «Existencia» justo después del código de barras; en pantalla, PDF/impresión y Excel la existencia aparece en rojo si el producto está agotado y en verde si está en el mínimo. El PDF/impresión usa hojas carta con encabezado repetido por página (fecha y hora am/pm, usuario que exportó y su rol), incluye en el pie «Página x de xx» y todos los formatos totalizan al final las columnas Existencia y Precio.
- Personalizar la aplicación: nombre del negocio, moneda, nivel mínimo de existencias, tasas de cambio del dólar (USD) y del euro (EUR) en pesos cubanos (CUP) desde Ajustes → Divisas, y un tema claro u oscuro cómodo para usar de día o de noche.
- Compartir tus datos por WhatsApp: enlace directo a la conversación con un mensaje personalizable que incluye nombre del negocio, dirección, teléfono, correo y número de WhatsApp, con botones para copiar el mensaje o enviarlo.
- Generar el recibo de venta en PDF con diseño de ticket térmico: datos de contacto del negocio (dirección, teléfono, correo y WhatsApp), desglose de compra con Cant, Producto, P. Unit y Total, subtotal y ajustes del cobro, código de barras real del folio y QR de WhatsApp.
- Reimprimir cualquier venta desde el historial y compartir el recibo en PDF directo por WhatsApp o correo, sin pasar por el selector de carpetas. El botón «Mostrar comprobante» abre una vista previa nativa con todas las copias del recibo, sin cerrar la aplicación.
- Cuadrar la caja con tranquilidad: el efectivo esperado en Caja solo incluye ventas y gastos en efectivo real; las transferencias (Transfermóvil, EnZona y Pago en Línea), cheques y fiado se muestran aparte para el cuadre informativo y nunca se suman al efectivo. Si la caja está cerrada, el Contador de Dinero muestra todos sus datos en 0. Los gastos del día se pueden editar o eliminar desde Caja > Gastos mientras la caja siga abierta y el día no esté cerrado; los cambios actualizan automáticamente el efectivo esperado y los reportes.
- Cobrar una venta con «Pago en Línea» como forma de pago propia, separada de EnZona, y guardar una «Referencia de Pago» opcional (máximo 120 caracteres) en los pagos que no son en efectivo; la referencia se muestra en el detalle de la venta y en todos los comprobantes. El modal «Cobrar venta» destaca el Cambio en una tarjeta centrada.
- Elegir el formato del recibo PDF: un recibo por página, copia cliente + copia negocio (dos por página) o dos recibos iguales por página.

## Pensada para el día a día

- Funciona sin conexión a internet, ideal para negocios con conectividad limitada.
- Sin anuncios ni rastreadores.
- Muy ligera: el APK release ocupa aproximadamente 3.5 MB.
- Interfaz en español, clara, con tema oscuro y tema claro.
- Header fijo en todas las pantallas con el negocio y la versión, la fecha, accesos rápidos a tema, Ajustes y Acerca de, y el usuario con su rol.
- Tus datos se guardan únicamente en tu teléfono; tú decides cuándo exportarlos.
- Botones, pestañas, filtros y ventanas modales con iconos de Font Awesome.

## Novedades de la versión 1.0.6

- Ventas: «Pago en Línea» es una forma de pago propia y separada de EnZona; el arqueo de caja la confirma y la muestra en su propia fila sin sumarla al efectivo.
- Ventas: la «Referencia de Pago» (opcional, hasta 120 caracteres) se habilita para pagos que no son en efectivo, se limpia al elegir efectivo y se guarda en la venta; aparece en el detalle, la vista previa nativa, el recibo térmico y los comprobantes de texto.
- Ventas: el Cambio del modal «Cobrar venta» se muestra en una tarjeta centrada y destacada, en verde cuando el pago cubre el total, en rojo cuando falta y en color neutro cuando está exacto.
- Ventas: en «Nueva venta», cuando un producto tiene stock en cero su importe y el botón «+» para agregarlo se muestran en rojo y deshabilitados; el producto no se puede agregar desde la cuadrícula, el escáner ni el inventario.
- Contador de Dinero: si la caja está cerrada, todos los datos del contador (conteos de denominaciones y divisas, totales y datos del arqueo) se muestran en 0 y no se reutiliza la sesión cerrada de hoy.
- Exportación e importación CSV: la sección de ventas agrega «Forma de Pago» y «Referencia de Pago» antes de «Hora»; los CSV antiguos siguen siendo compatibles.
- Datos de ejemplo actualizados al esquema versión 12: `univent_demo.db` incluye las tablas de caja, `payment_reference` en `sales` y `is_fund` en `cash_moves`; `datos_ejemplo.csv` incluye formas de pago variadas y referencias en las ventas no efectivo; `estructura_bd.txt` documenta el esquema completo y las migraciones 11 y 12.
- Respaldo de datos: el modal «Respaldar datos» incluye la casilla seleccionable «Respaldo comprimido» (activada por defecto) para guardar el respaldo en gzip (`.json.gz`) o como JSON sin comprimir (`.json`); la restauración acepta ambos formatos.
- Inventario: el modal de acciones del producto (Editar producto, Agregar stock, Vender, Compartir por WhatsApp, Ver imagen del producto y Eliminar) usa el nuevo diseño compacto nativo con iconos, animaciones de pulsación y adaptación a los temas claro y oscuro.
- PIN de usuarios: siempre 6 dígitos en la creación, edición e inicio de sesión; el teclado PIN es más compacto y muestra 6 puntos.
- Botones con icono acorde a su acción en todo el proyecto; el modal de cierre pregunta «¿Terminar Aplicación?».
- Ventas: cada venta registra el nombre del usuario que la realizó. El modal «Detalle de la venta» muestra «Venta Realizada Por: [Nombre]» en el pie, a la izquierda de «Cerrar», con el nombre en negritas, y todos los comprobantes imprimibles, PDF, WhatsApp, correo y texto lo muestran debajo del total (en negritas en los comprobantes impresos y PDF). Las ventas antiguas sin usuario se muestran como «No registrado».
- Ventas: el historial muestra la cantidad de ventas del período junto a la fecha: «(N Ventas en el día)», «(N Ventas en el mes)» o «(N Ventas en el año)» según el botón seleccionado.
- Ventas: la tarjeta de cada venta muestra la forma de pago real (Efectivo, Transferencia, Cheque, Pago en Línea o Fiado) con su color, el detalle y los comprobantes (imprimibles, PDF, WhatsApp, correo y texto) usan el nombre visible de la forma de pago.
- Ventas: la fila «Recibo: ...» del detalle muestra un chevron para indicar que abre el modal «Formato del recibo».
- Ventanas modales de selección: las opciones muestran animación de color al tocar y un resaltado al seleccionarlas.
- Inventario: el chip «Todos» muestra la cantidad de productos entre paréntesis («Todos (N)»), igual que «Stock bajo (N)» y «Stock en cero (N)».
- Datos de ejemplo actualizados con el usuario que realizó cada venta, la forma de pago y la referencia en `datos_ejemplo.csv` y `univent_demo.db` (esquema versión 12); la exportación e importación CSV y los respaldos JSON conservan estos campos y son compatibles con archivos antiguos.
- Ventas: el selector de período usa tres botones de opción («Hoy», «Mes» y «Año») con marca de verificación en el modo activo.
- Inventario: el botón «Filtros» y los botones de anular usan iconos de Font Awesome acordes con su acción.
- Inicio: cambiar entre «Última Semana» y «Mes» en el gráfico conserva la posición de desplazamiento.
- Ajustes: se eliminó el botón «Cerrar aplicación» de la tarjeta «Acerca de».
- Modal «Descarga completa» rediseñado en una sola columna, con textos sin solapes y el detalle de la nueva versión y compilación que se va a instalar.
- Modal «Acerca de»: usa el icono oficial de la aplicación en la cabecera y destaca la tarjeta del autor con un brillo animado y una flecha «>» más visible.
- Botones de actualización con iconos del mismo tamaño y formato.
- Modal de cierre con 3 botones («Sesión», «Cerrar APP», «Cancelar») y texto explicativo con el nombre del usuario en negrita.
- Creación de datos de ejemplo borra todos los datos actuales y los reemplaza; incluye 150 productos con imágenes, 30 categorías, 30 clientes, 1200 ventas de enero a diciembre de 2026 y 75 deudas de todos los tipos.
- Pantalla de iniciar sesión: botón «Regresar al Inicio» debajo del pie de página, con icono de retroceso y color verde.
- Tab Inicio: dropdown con chevron animado para elegir período (Última Semana, Mes, Año) con vista de ventas por año.
- Tab Inicio y Ventas: reporte de ventas con alcance visible («Reporte de Ventas del Día», «Reportes de Ventas del Mes» y «Reportes de Ventas del año») y selector de fecha específica.
- Tab Ventas: filtro de Año junto a Hoy y Mes para ver todas las ventas del año en el calendario, el resumen y el historial.
- Tab Ajustes: un solo modal «Reporte de ventas» que se actualiza al cambiar entre Día, Mes y Año, con el chevron separado de los textos y un segundo dropdown para buscar una fecha específica.
- Tab Usuarios: campo «Nombre y Apellidos» con formato título automático; confirmación antes de guardar cuando un administrador pasa a un rol no administrador por el riesgo de quedar sin administrador.
- Tab Usuarios: botón con icono de llave al lado de editar para abrir un modal "Permisos" por usuario; al guardar se actualizan los permisos y el footer bar si es el usuario en sesión.
- Botón «Regresar al Inicio» en la pantalla de inicio de sesión con icono de retroceso y color verde que vuelve a la pantalla de bienvenida.
- Pantallas de inicio de sesión y selección de usuarios: botones rápidos para ir al principio y al final, scroll interno corregido y sin cambio de color al tocar una tarjeta de usuario.
- Modal de cierre con icono de Font Awesome restaurado en «Cerrar sesión»/«Sesión».
- Tema claro: textos legibles sobre fondos oscuros o coloreados, gráficos con ejes y valores visibles, y fondos de pantalla y botones flotantes actualizados al cambiar de tema.
- Header fijo en todas las pantallas con negocio y versión, fecha en español, botones de tema, Ajustes y Acerca de, franja de usuario con rol, botón de cierre a la derecha y línea dorada inferior.
- Header y tema claro renovados: el header y todos sus componentes cambian de color con el tema; el logotipo usa `LogoTemaLight.png` en tema claro y `LogoTemaDark.png` en tema oscuro; el fondo claro es azul grisáceo y el card de usuario tiene un color claro propio.
- Modal «Cerrar Sesión / Aplicación» estilo Windows 11 Fluent, con tema claro/oscuro y animaciones en los botones; se abre desde el botón de cierre del header y desde «Cerrar» del pie.
- Cambio de tema en el sitio: conserva el desplazamiento de la pantalla y no vuelve a comprobar actualizaciones.
- Modal «Cobrar venta»: las opciones y botones se pueden alcanzar y usar con el teclado en pantalla visible.
- Texto de marca actualizado a «Sistema de Inventarios, Ventas y Control de Deudas en la palma de tu mano».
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
- Filtros con color: Pendientes azul, Vencidas rojo y Todas verde en Deudas; Todos azul y Stock bajo rojo en Inventario; Efectivo verde, Fiado ámbar y las demás formas de pago (Transferencia, Cheque y Pago en Línea) con el color de acento en Ventas.
- En Ajustes: datos del negocio ampliados (dirección, teléfono, correo y WhatsApp) y sección WhatsApp con mensaje personalizable y botones «Copiar mensaje» y «Enviar a WhatsApp».
- Importar CSV y Exportar CSV aparecen uno al lado del otro en Ajustes.
- Botón «Crear Datos de Ejemplo» en Ajustes, encima de «Borrar todos los datos»: agrega 150 productos con imágenes, 30 categorías, 30 clientes, 1200 ventas distribuidas de enero a diciembre de 2026 y 75 deudas de todos los tipos.
- Botón «Cerrar aplicación» en Ajustes, con confirmación antes de cerrar UnInvent.
- Todas las fechas muestran el año, por ejemplo «Sábado 19 de diciembre de 2026» o «19 dic. 2026».
- Datos de ejemplo y esquema de base de datos incluidos en el repositorio (`datos_ejemplo.csv`, `univent_demo.db` y `estructura_bd.txt`).

## Ideal para tiendas, bodegas, cafeterías, emprendedores y cualquier negocio que quiera dejar de adivinar y empezar a tomar el control.

## Detalles técnicos

- Paquete: `com.unicorniosoftware.uniinvent`
- Versión: 1.0.6 (versionCode 106)
- Android mínimo: 5.0 (API 21)
- Java; usa AndroidX Core 1.13.1 y ZXing Android Embedded 4.3.0 (escáner de códigos de barras) mediante Gradle.
- Base de datos SQLite local: `uniinvent.db` (esquema versión 12)
  - Tablas: `products`, `categories`, `sales`, `customers`, `debts`, `debt_payments`, `cash_sessions`, `cash_expenses`, `cash_moves`, `report_closures`, `user_types`, `users_uninvent`
  - Índices: `idx_sales_date`, `idx_debts_customer`, `idx_payments_debt`, `idx_cash_sessions_date`, `idx_cash_expenses_date`, `idx_cash_moves_session`, `idx_report_closures_fecha`, `idx_sales_cash_session`
  - `products` incluye `barcode` (código de barras en texto, conserva ceros a la izquierda) y `expiry_date` (vencimiento opcional). `image_path` guarda la ruta relativa de la foto del producto en `files/product_images/`.
  - `users_uninvent` guarda el PIN de 6 dígitos cifrado (PBKDF2 con sal aleatoria); la longitud se valida en la app, por eso el esquema no cambia.
  - `sales` incluye `payment` (claves `efectivo`, `transfermovil`, `enzona`, `pago en linea`, `cheque` o `fiado`), `payment_reference` (referencia opcional de hasta 120 caracteres para pagos no efectivo), `discount`, `tax_rate`, `tax`, `tip`, `rounding`, `user_name` y `cash_session_id`.
  - `cash_moves` incluye `is_fund` para marcar los movimientos de fondo; `cash_sessions`, `cash_expenses`, `cash_moves` y `report_closures` guardan la operación de caja y los cierres contables.
  - Fechas guardadas como texto legible: `date` y `due_date` en `YYYY-MM-DD`; `created_at` en `YYYY-MM-DD HH:MM:SS`. Las versiones anteriores migran sus marcas numéricas al abrir la app.
- 5 pestañas: Inicio, Inventario, Ventas, Deudas y Ajustes.
- Para compartir recibos PDF por WhatsApp o correo se usa un `FileProvider` de AndroidX Core (`app/src/main/res/xml/file_paths.xml`, autoridad `${applicationId}.fileprovider`); los PDF se generan en la caché privada de la app (`cache/receipts/`).
- Datos y ajustes solo en el dispositivo. La app usa Internet únicamente para comprobar y descargar actualizaciones; la operación diaria funciona sin conexión.

## Estructura del proyecto

- `app/src/main/java/com/unicorniosoftware/uniinvent/`
  - `MainActivity`: pestañas, navegación, escaneo de códigos de barras y modo del teclado.
  - `DashboardScreen`, `InventoryScreen`, `SalesScreen`, `DebtsScreen`, `SettingsScreen`: pantallas.
  - `Db`: base SQLite y lógica de negocio.
  - `Csv`, `CsvImport`: exportar e importar CSV (incluye productos con código de barras y ventas con hora, usuario, forma de pago y referencia de pago).
  - `Ui`, `Modal`, `AppToast`, `License`: interfaz, iconos, ventanas modales, avisos y acuerdo de licencia.
  - `AppUpdater`: comprobación de actualizaciones y descarga del APK.
  - `AboutDialog`, `ContactDialog`, `ExitModal`: información de la app, datos de contacto y modal de cierre de sesión/aplicación.
  - `AppHeader`: header fijo temático con negocio, versión, fecha, accesos rápidos, botón de Herramientas y usuario.
  - `ToolsModal`: modal nativo de Herramientas (Listado de Precios, Códigos de Barra Imprimibles y Contador de Dinero).
  - `MoneyCounterScreen`, `MoneyCounterData`: pantalla y datos del Contador de Dinero nativo con denominaciones de CUP (incluida 3 CUP), divisas y tasas del día configurables solo por el administrador, divisas personalizadas eliminables y configuración incluida en respaldos JSON.
  - `SplashActivity`: pantalla de inicio.
- `app/src/main/assets/fonts/fa-solid-900.ttf`: fuente Font Awesome Free (licencia en `FontAwesome-LICENSE.txt`).
- `app/src/main/res/`: iconos, tema, colores y rutas del `FileProvider` para compartir recibos PDF.
- `.github/workflows/android-build.yml`: compilación automática del APK en GitHub Actions.
- `estructura_bd.txt`: estructura de la base de datos SQLite (tablas, columnas, índices y DDL, esquema versión 12).
- `datos_ejemplo.csv`: datos de ejemplo compatibles con Ajustes > Importar CSV y con la exportación CSV (150 productos de impresión, ropa, calzado y aseo con código de barras; 30 categorías; 30 clientes; 1200 ventas distribuidas de enero a diciembre de 2026 con horas distintas, usuario vendedor, forma de pago y referencia de pago; 75 deudas de todos los tipos). También se incluye en los assets de la app para el botón «Crear Datos de Ejemplo».
- `app/src/main/assets/demo_images/`: 150 imágenes reales y actuales de los productos de ejemplo, descargadas de internet y optimizadas (una por código de barras), con sus orígenes en `credits.txt`; se asignan automáticamente a los productos al crear los datos de ejemplo, sin necesitar conexión.
- `univent_demo.db`: base SQLite de demostración con esos mismos datos y el esquema actual (versión 12, con `barcode`, `expiry_date` e `image_path` en `products`; `payment_reference`, `payment` y `cash_session_id` en `sales`; `is_fund` en `cash_moves`; y las tablas de caja, cierres, usuarios y permisos).

## Control de versiones y compilación automática

Cada `git push` a `main` ejecuta el workflow **Android Build (UnInvent)** en GitHub Actions:

1. Prepara JDK 17 y Android SDK (plataforma 36 y build-tools 36).
2. Compila los APK debug y release (el release con la clave de producción).
3. Sube ambos APK como artefacto del workflow.
4. Agrega la sección `build-<número de ejecución>` en la rama `changelog`.
5. Publica la release **UnInvent vX.Y.Z (build N)** en GitHub con el tag `build-<número de ejecución>` y ambos APK adjuntos.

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

# APK release (distribución); el número de build se calcula solo
./gradlew assembleRelease
```

El número de compilación nunca se escribe a mano: locales y GitHub usan el mismo cálculo. Si el commit actual ya tiene un tag remoto `build-N` (publicado por GitHub y adjunto a su release), los builds locales de ese mismo commit usan `N` y coinciden con GitHub; si el commit aún no tiene tag, usan el mayor tag `build-N` publicado en `origin` + 1 (el número del próximo release). No se admiten saltos manuales: si se pasa `-PbuildNumber` con un valor distinto al calculado, la compilación falla. Si no se pueden consultar los tags remotos, la compilación falla; si el repositorio aún no tiene tags remotos, usa los tags locales y, como último recurso, `appBaseBuild`. Ese valor se muestra junto a la versión en la pantalla de bienvenida, el login, la tarjeta «Actualizaciones» de Ajustes y el modal de búsqueda de actualizaciones, y se añade al nombre del APK.

- Debug: `app/build/outputs/apk/debug/UnInvent-1.0.6-build<compilacion>.apk` (firmado con `debug.keystore`).
- Release: `app/build/outputs/apk/release/UnInvent-1.0.6-build<compilacion>.apk` (firmado con `release.keystore`).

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
