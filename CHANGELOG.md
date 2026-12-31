# Control de cambios de UnInvent®

## Próxima compilación

- Herramientas: «Generar Códigos de Barra Imprimibles» ahora abre un submenú con «Imprimir Existentes» (abre la impresión de etiquetas de códigos de barras ya guardados) y «Generar Nuevos» (abre el Generador de Código de Barras nativo, sin WebView): campos Nombre y Precio, vista previa del código CODE128, botones Limpiar, Generar y PNG, validaciones con el modal de error «Datos Incompletos» («Nombre inválido», «Precio inválido»), precio con formato cubano (coma como separador decimal y espacio para los centavos) y descarga del PNG en Descargas como `barcode_<código>.png`. El código de barras se calcula con el mismo algoritmo de la versión web.
- Respaldos: al restaurar el respaldo de un solo negocio, los datos se restauran siempre en el negocio al que pertenece el archivo (se crea si no existe), no en el negocio activo. Así, restaurar el respaldo de un negocio ya no borra ni modifica los demás negocios. Si el negocio activo es otro, se muestra un aviso con el nombre del negocio del respaldo y el del activo. Los respaldos generales se rechazan en «Restaurar» y los de un solo negocio se rechazan en «Restaurar todo», con un mensaje que indica qué botón usar. En un equipo nuevo, restaurar un respaldo recrea el negocio, sus productos, ventas, imágenes, ajustes y usuarios.
- Respaldos: los archivos guardados en gzip usan la extensión `.json.gz` en el nombre sugerido, aunque no estén cifrados; los archivos sin comprimir usan `.json`.
- Actualizaciones: la comprobación de actualizaciones ya no puede cerrar la app con un error si la pantalla que la inició se cerró antes de recibir la respuesta.
- Restaurar respaldo: antes de reemplazar datos, la app lee el archivo e identifica a qué negocio pertenece. Si el respaldo es de otro negocio, muestra un aviso con el nombre del negocio del respaldo y el del negocio activo, y solo restaura si el usuario confirma «Restaurar de todos modos». Si el archivo es un respaldo general, indica que debe restaurarse con «Restaurar todo».
- Datos de Configuración: nueva sección «Respaldo general (todos los negocios)» con «Respaldar todo» y «Restaurar todo». Respaldar todo guarda en un solo archivo los datos, imágenes y ajustes de todos los negocios (activos y archivados), con las mismas opciones de compresión gzip y cifrado AES-256 que el respaldo por negocio. Restaurar todo recrea o actualiza cada negocio del archivo, restaura sus datos, imágenes y ajustes, y pide confirmación antes de reemplazar.
- Ajustes: debajo de «Configura tu negocio y tus datos» se muestra «Negocio: » seguido del nombre del negocio activo en negritas.
- Varios negocios: el respaldo por negocio usa los mismos modales y opciones que Datos de Configuración (modal de respaldo, compresión gzip, cifrado AES-256 con contraseña y modal de contraseña). Al restaurar también se sincroniza el tipo de negocio del registro.
- Varios negocios: en Ajustes > Negocio se elige el tipo de negocio (tienda, panadería, cafetería, minimarket, ropa, salud/farmacia, restaurante, belleza, ferretería, electrónica, servicios u otros) y el selector de negocios muestra el icono correspondiente a cada tipo.
- Varios negocios: para crear un negocio nuevo se pide la contraseña (PIN de 6 dígitos) de un usuario administrador antes de continuar.
- Varios negocios: la app admite crear, cambiar, renombrar, archivar, desarchivar y respaldar múltiples negocios con datos totalmente separados (productos, inventario, ventas, caja, deudas, clientes, usuarios, ajustes e imágenes). El negocio activo se elige desde el título del header o desde el chip de la pantalla de inicio de sesión; en Ajustes > Varios negocios se gestionan todos los negocios y cada cambio de negocio cierra la sesión para entrar con un usuario de ese negocio. El negocio principal conserva la base `uniinvent.db`, las preferencias `config` y la carpeta `product_images` existentes; los negocios nuevos usan `uniinvent_<id>.db`, `config_<id>` y `product_images_<id>`, con el registro en SharedPreferences `business_registry`. Los respaldos incluyen el nombre del negocio en el archivo (`uninvent_respaldo_<negocio>_<fecha>`) y se pueden exportar por negocio desde la tarjeta de gestión.

- Reportes: «Listado de precios» incluye la columna «Existencia» justo después del código de barras en la lista en pantalla, la impresión/PDF, Excel y el texto compartido por WhatsApp. En pantalla, PDF/impresión y Excel, la existencia se muestra en rojo cuando el producto está agotado (0) y en verde cuando está en su nivel mínimo. El reporte en PDF/impresión se pagina en hojas carta con el encabezado repetido en cada página (fecha y hora en formato de 12 horas am/pm, nombre del usuario que exportó y su rol), numera las páginas en el pie («Página x de xx») y todos los formatos muestran al final la suma total de las columnas Existencia y Precio.
- Caja: el modal nativo «Cerrar caja» usa el diseño oscuro de referencia (cabecera con icono y cierre, resumen de efectivo, diferencia destacada, advertencia y acciones Cancelar/Confirmar), sin WebView.
- Caja: los gastos del día se pueden editar (concepto y monto) o eliminar desde Caja > Gastos mientras la caja siga abierta y no exista un cierre contable diario cerrado; al editar o eliminar se recalcula automáticamente el efectivo esperado y los reportes. Una vez cerrada la caja o cerrado el día, los gastos quedan bloqueados para edición y eliminación.
- Ventas: «Pago en Línea» es una forma de pago propia y separada de EnZona; el arqueo de caja la confirma y la muestra en su propia fila sin sumarla al efectivo.
- Ventas: la «Referencia de Pago» (opcional, hasta 120 caracteres) se habilita para pagos que no son en efectivo, se limpia al elegir efectivo y se guarda en la venta (`sales.payment_reference`); aparece en el detalle, la vista previa nativa, el recibo térmico y los comprobantes de texto.
- Ventas: el Cambio del modal «Cobrar venta» se muestra en una tarjeta centrada y destacada, en verde cuando el pago cubre el total, en rojo cuando falta y en color neutro cuando está exacto.
- Ventas: en «Nueva venta», cuando un producto tiene stock en cero su importe y el botón «+» para agregarlo se muestran en rojo y deshabilitados; el producto no se puede agregar desde la cuadrícula, el escáner ni el inventario.
- Contador de Dinero: si la caja está cerrada, todos los datos del contador (conteos de denominaciones y divisas, totales y datos del arqueo) se muestran en 0 y no se reutiliza la sesión cerrada de hoy.
- Exportación e importación CSV: la sección de ventas agrega «Forma de Pago» y «Referencia de Pago» antes de «Hora»; los CSV antiguos sin estas columnas se siguen importando sin problema.
- Datos de ejemplo actualizados al esquema versión 12: `univent_demo.db` incluye las tablas de caja, `payment_reference` en `sales` y `is_fund` en `cash_moves`; `datos_ejemplo.csv` incluye formas de pago variadas y referencias en las ventas no efectivo; `estructura_bd.txt` documenta el esquema completo y las migraciones 11 y 12.
- Caja: el efectivo esperado solo suma ventas y gastos en efectivo real; transferencias (Transfermóvil/EnZona/Pago en Línea), cheques y fiado se muestran aparte como información de cuadre y no inflan el efectivo en caja. Las formas de pago se normalizan al guardar y al consultar (incluye variantes con o sin tilde) para que el arqueo y el cierre cuadren con lo que realmente hay en caja.
- Ventas: «Mostrar comprobante» usa una vista previa nativa con scroll (sin WebView), muestra todas las copias según el formato del recibo y ya no cierra la aplicación en equipos antiguos.
- Modal de primer inicio: diálogo nativo con diseño «Touch Moderno» que aparece tras crear el primer administrador; permite crear datos de ejemplo o empezar vacío, con progreso real por pasos.
- Caja: indicador de estado en el header y en Ventas; resumen al cerrar; gastos bloqueados sin caja abierta; cierre programado por hora; posibilidad de reabrir la caja cerrada del día para vender.
- Ventas: botón «+ Nueva venta» en el encabezado; modal de caja cerrada con estilo «Touch Moderno» y backdrop semitransparente; filtros por vendedor y forma de pago; total «Recuperado» calculado desde los grupos filtrados.
- Reportes: botón de reapertura con icono; PDFs exportados con icono de la app, header, footer y número de página. Las tarjetas quedan colapsadas solo la primera vez que se abre Reportes; después se recuerda el estado de cada una.
- Footer: se eliminó la pestaña «Caja» (ya está en el header).
- Respaldos JSON: incluyen todas las tablas (cierres de caja, gastos, movimientos y cierres contables).
- Respaldo de datos: el modal «Respaldar datos» incluye la casilla seleccionable «Respaldo comprimido» (activada por defecto) para elegir entre guardar el respaldo en gzip (`.json.gz`) o como JSON sin comprimir (`.json`); la restauración reconoce ambos formatos y la preferencia se recuerda.
- Herramientas: el card «Herramientas» se movió de Ajustes al header, como botón de icono con el símbolo de caja de herramientas ubicado antes de «Caja». Al pulsarlo se abre un modal nativo (sin WebView) con «Listado de Precios», «Generar Códigos de Barra Imprimibles» y «Contador de Dinero», con animaciones de pulsación y adaptación a los temas claro y oscuro.
- Contador de Dinero: réplica nativa del contador de la app de referencia, integrada como una pantalla más dentro de la app (se mantienen fijos el header y el footer de opciones), con denominaciones de pesos cubanos (incluida la de 3 CUP y denominaciones personalizadas), divisas con su valor del día editable solo por el administrador, botón para eliminar divisas personalizadas, totales fijos (Total CUP, Total divisas y TOTAL GENERAL), botón «Limpiar conteo» y botones flotantes para ir al inicio, salir del contador y bajar al final. Los usuarios no administradores no pueden cambiar los valores de las divisas. Los botones del contador son azules en el tema claro y verdes en el tema oscuro, y cada tipo de divisa usa un color propio adaptado a cada tema. Las tasas y divisas personalizadas se incluyen en los respaldos JSON y se restauran con ellos; los precios del dólar (USD) y del euro (EUR) en CUP se configuran en Ajustes → Divisas y se usan al cobrar en divisa. Al generar Datos de ejemplo se restablece la configuración del contador a sus valores por defecto.

- Footer: nuevas pestañas «Caja» (al lado de Inicio) y «Reportes», con iconos; las pestañas se ajustan para caber en el ancho disponible.
- Caja: pantalla «Caja y contabilidad» con sub-pestañas Caja y Gastos. Permite abrir la caja con fondo inicial, ver la hora de apertura, quién la abrió y el fondo; muestra ventas en efectivo del turno, entradas y salidas de efectivo, gastos del turno y efectivo esperado. Incluye «Arqueo y cierre» con efectivo contado y diferencia, reporte de caja, historial de los últimos cierres y gastos del día con su total. Sin caja abierta del día no se pueden registrar ventas; al cerrar la caja tampoco, hasta abrirla de nuevo. Las ventas guardan su sesión de caja (`sales.cash_session_id`).
- Reportes: pestaña nueva con «Reporte del día» (fecha, ventas, número de ventas, costo vendido, ganancia bruta, gastos, ganancia neta, efectivo, transferencias y productos vendidos), «Informe semanal» (navegación por semana, lo más vendido, ventas por día y por horario, sugerencias y envío por texto), «Informe diario» (resumen, envío en PDF, Excel/CSV y texto), «Cierres contables» (diario, semanal, mensual, trimestral, anual o personalizado; vista previa con comparación, serie por subperíodo y alertas; cierre con totales congelados, historial, exportación PDF/Excel y reapertura con motivo) y «Listado de precios» imprimible.
- Base de datos: esquema versión 12 con las tablas `cash_sessions`, `cash_expenses`, `cash_moves` y `report_closures`, la columna `sales.cash_session_id`, `sales.payment_reference` y `cash_moves.is_fund`. Los respaldos JSON incluyen y restauran todas las tablas y columnas nuevas, y las migraciones 11 y 12 actualizan las bases existentes conservando sus datos.
- Restaurar datos: el modal sigue el diseño «Touch Moderno» con la etiqueta «Copia de seguridad seleccionada», el aviso ámbar «Esta acción reemplazará los datos actuales. Asegúrate de tener un respaldo reciente.», la tarjeta con el nombre del archivo elegido, el botón «Restaurar datos» y, al terminar, «Datos restaurados» con el banner «Restauración terminada correctamente».
- Footer: se eliminó la pestaña «Ajustes» porque ya existe el icono de ajustes en el header; las demás pestañas se reparten el ancho disponible.
- Ajustes: guardar los ajustes, cambiar el tema, gestionar categorías, crear datos de ejemplo o usar el respaldo ya no devuelve la pantalla al inicio; se conserva la posición de desplazamiento.
- Respaldo y restauración de datos: nuevo modal con el diseño de tarjeta de progreso (cabecera compacta, tarjeta de estado, barra degradada rojo-ámbar-verde con brillo animado, banner de éxito y botón principal). La barra muestra el progreso real de la exportación y de la importación (filas, imágenes y ajustes procesados), con estados de listo, en proceso, completado y error.
- Paginación: Inventario y la cuadrícula de productos de «Nueva venta» muestran 20 productos por página; el historial de ventas, las deudas pendientes y las deudas pagadas muestran 10 por página, con barra de páginas reutilizable.
- Feedback táctil (ripple) adaptado al tema: en tema claro se ve oscuro y en tema oscuro se ve claro; los botones de los modales «Todo Actualizado», «Descarga completa», «Acerca de» y «Contactar al autor» ahora muestran efecto al tocar.
- Ventas: cada venta registra el usuario que la realizó (columna `user_name` en `sales`, esquema versión 9). El modal «Detalle de la venta» muestra «Venta Realizada Por: [Nombre]» en el pie, a la izquierda de «Cerrar», con el nombre en negritas; los comprobantes imprimibles, PDF, WhatsApp, correo y texto lo muestran debajo del total (con el nombre en negritas en los comprobantes impresos y PDF). Las ventas antiguas sin usuario se muestran como «No registrado».
- Ventas: cantidad de ventas del período junto a la fecha del historial: «(N Ventas en el día)», «(N Ventas en el mes)» o «(N Ventas en el año)» según el botón seleccionado. El botón «Día» del selector de período ahora se muestra como «Hoy».
- Ventas: la tarjeta del historial muestra la forma de pago real (Efectivo, Transferencia, Cheque, Pago en Línea o Fiado) con su color; el detalle y los comprobantes imprimibles, PDF, WhatsApp, correo y texto muestran el nombre visible de la forma de pago.
- Ventas: la fila «Recibo: ...» del detalle muestra un chevron para indicar que abre el modal «Formato del recibo».
- Ventanas modales de selección: las opciones muestran animación de color al tocar y un resaltado al seleccionarlas.
- Inventario: chip «Todos (N)» con la cantidad total de productos, igual que «Stock bajo (N)» y «Stock en cero (N)».
- Exportación e importación CSV: la sección de ventas incluye la columna Usuario antes de Hora; los CSV antiguos sin usuario se siguen importando. Los respaldos JSON incluyen y restauran el nuevo campo.
- Datos de ejemplo: `datos_ejemplo.csv` y `univent_demo.db` incluyen el usuario vendedor en las 1200 ventas; `estructura_bd.txt` actualizado al esquema versión 9.
- Inventario: el modal de acciones del producto (Editar producto, Agregar stock, Vender, Compartir por WhatsApp, Ver imagen del producto y Eliminar) usa el diseño compacto nativo con iconos, animaciones de pulsación y adaptación a los temas claro y oscuro.
- Ajustes: «Crear Datos de Ejemplo» ahora crea 1200 ventas distribuidas de enero a diciembre de 2026, mantiene 150 productos, 30 categorías, 30 clientes y 75 deudas de todos los tipos, e incluye 150 imágenes reales y actuales de los productos (integradas en la app, sin necesitar internet) que se asignan automáticamente al inventario.
- Permisos por usuario: botón con icono de llave al lado de editar usuario abre un modal "Permisos" para seleccionar permisos individuales; al guardar se actualizan en la base de datos y, si es el usuario en sesión, el footer bar (pestañas).
- Eliminada la sección de permisos del modal de editar usuario para evitar duplicidad; los permisos se gestionan desde el nuevo botón.

- PIN de usuarios: siempre 6 dígitos. El registro, la edición y el inicio de sesión exigen 6 dígitos; el teclado prueba solo al completar los 6.
- Login: teclado PIN más compacto (botones de 48 dp, dígitos de 20 sp) y 6 puntos indicadores.
- Botones con icono acorde a su acción en todo el proyecto (Entendido, Estado, huella, cambiar usuario, formas de pago, cerrar, actualizador).
- Modal «Cerrar Sesión / Aplicación»: la pregunta ahora dice «¿Terminar Aplicación?» (se quitó «Completamente»).
- Texto de marca actualizado a «Sistema de Inventarios, Ventas y Control de Deudas en la palma de tu mano».
- Ventas: filtro de Año, búsqueda por fecha específica y alcance visible bajo «Reporte de ventas» (Día, Mes, Año).
- Inicio: búsqueda por fecha específica y alcance visible en el reporte de ventas.
- Ajustes: modal único «Reporte de ventas» que se automodifica al elegir Día, Mes o Año; chevron separado de los textos y dropdown adicional para buscar una fecha específica.
- Usuarios: campo «Nombre y Apellidos» con formato título automático; confirmación al cambiar un administrador a un rol no administrador.
- Login: botón «Regresar al Inicio» con icono de retroceso y color verde que vuelve a la pantalla de bienvenida.
- Login y selección de usuarios: acciones rápidas para ir al principio y al final; scroll de usuarios corregido y sin cambio de color por toque.
- Modal de cierre: icono de Font Awesome restaurado en el botón «Cerrar sesión»/«Sesión».
- Tema claro: contraste corregido en textos sobre fondos coloreados y gráficos con ejes y valores visibles.
- Header fijo en todas las pantallas: negocio y versión, fecha en español, botones de tema, Ajustes y Acerca de, franja con usuario y rol, botón de cierre a la derecha y línea dorada inferior.
- Header temático: todas sus piezas cambian de color con el tema aplicado; el logotipo usa `LogoTemaLight.png` en tema claro y `LogoTemaDark.png` en tema oscuro.
- Tema claro renovado: fondo azul grisáceo, header azul claro, card de usuario claro con contraste propio e iconos oscuros en las barras del sistema.
- Modal «Cerrar Sesión / Aplicación» estilo Windows 11 Fluent: adaptado a tema claro y oscuro, con animaciones en sus botones; se abre desde el botón de cierre del header y desde «Cerrar» en el pie.
- Cambio de tema sin reiniciar la pantalla: conserva la posición de desplazamiento, no repite la comprobación de actualizaciones y actualiza fondos, tarjetas y botones flotantes en el sitio.
- Compilación: GitHub Actions y la compilación local generan APK debug y release; ambos se adjuntan en las releases de GitHub.
- Inicio: tarjeta de ventas de hoy y tarjetas del resumen general con colores propios por tema; barras del gráfico en verde Bootstrap para oscuro y azul para claro.
- Deudas: tarjeta «TOTAL POR COBRAR» con colores adaptados al tema claro/oscuro; tarjeta de deuda asociada en el detalle de venta también adaptada.
- Inventario: nuevo filtro «Stock en cero» en naranja oscuro junto a «Stock bajo», con botón en filtros y contador de productos en cero.
- Botones, pestañas, chips e interruptores marcados: verde Bootstrap en tema oscuro y azul en tema claro.
- Ajustes: nuevo botón «Crear acceso directo en Inicio» debajo de «Control de cambios» para solicitar al lanzador un icono de la app en la pantalla de inicio.
- Modal «¿Necesitas ayuda?»: botón «Cerrar» a todo lo ancho y scroll ajustado para que el texto y el pie siempre se vean completos.
- Versión renumerada a 1.0.5 Build 5; los builds siguientes se incrementan automáticamente (6, 7, 8...) usando el último tag `build-N`.
- Actualizador: descarga el APK correspondiente al tipo instalado (debug o release) y los assets de GitHub llevan nombres distintos para no sobrescribirse.
- Modal «¿Necesitas ayuda?»: enlace clicable «Sitio web» con https://www.unicorniosoftware.gt.tc/ después de Autor y Compañía.
- Modal «Cobrar venta»: opciones y botones alcanzables con el teclado visible.
- Ajustes: la tarjeta «Actualizaciones» muestra la versión y la compilación instaladas, igual que el modal al buscar una actualización.
- Compilación: sin valores fijos de versión o build en Java; el número se deriva de `-PbuildNumber`, del entorno del CI o del mayor tag `build-N` publicado en GitHub (coordinado con las releases), con los tags locales y el historial git como respaldo; aparece junto a la versión y en el nombre del APK.

## build-185 (v1.0.6)

- Tab Inicio: dropdown con chevron animado para elegir período (Última Semana, Mes, Año) con vista de ventas por año.
- Tab Ajustes: Reporte de ventas ahora permite elegir período (Día, Mes, Año) con dropdown animado y muestra totales + gráfico.

## build-184 (v1.0.6)

- Agregado método saleMonths() en Db.

## build-183 (v1.0.6)

- Botón "Sesión" (antes "Cerrar Sesión") con nombre de usuario en negrita en el modal de cierre.
- Nuevo botón "<-- Regresar al Inicio" en la pantalla de iniciar sesión.

## build-182 (v1.0.6)

- Modal de cierre con 3 botones (Sesión, Cerrar APP, Cancelar) y texto explicativo.
- Creación de datos de ejemplo borra todos los datos actuales y los reemplaza; aviso de que no incluyen imágenes.

## build-3 (v1.0.5)

- Nuevo modal "Todo Actualizado" con diseño de ventana de Windows 11 (hero, comparación de versiones y botón "Comprobar de nuevo").
- En Ajustes, sección Datos: se deshabilita "Exportar CSV" cuando no hay productos en la base de datos.
- Versión actualizada a 1.0.5 (build 3).

Cada compilación de GitHub tiene su sección. La app abre la sección de la versión instalada.
Si la sección de una compilación no existe todavía, el enlace de NOVEDADES abre la página de esa release.
Cada build de GitHub añade su propia sección en este archivo, en la rama changelog. La rama main no cambia.

## build-58

- El push a la rama changelog reintenta si otro run se adelanta.

## build-57

- La rama changelog se crea en el primer build con la sección de esa compilación.

## build-56

- El build de GitHub añade la sección de su compilación en la rama "changelog" antes de la release.
- El enlace de NOVEDADES abre la sección en esa rama.

## build-55

- El enlace de NOVEDADES usa un respaldo: abre la release si la sección de la compilación no existe.
- La tarjeta "Desarrollada por..." del modal Acerca de se anima e indica que se puede pulsar.
- Nuevo modal nativo "Contactar al autor" con WhatsApp, correo y estilo de ventana de Windows 11.

## build-54

- Nuevo archivo de control de cambios en el repositorio.
- El enlace de NOVEDADES abre este archivo, en la sección de la versión.

## build-53

- El enlace de NOVEDADES abre la página de la versión.

## build-52

- Nombre de la app en el lanzador: "Sistema Control Ventas e Inventarios".

## build-51

- Iconos visibles en los botones ENTRAR y CERRAR del splash.
- Novedades sin marcas de Markdown (sin "What's Changed", "* " ni "@usuario").
- Nuevo botón "Control de cambios" en Ajustes.

## build-50

- Splash: botones con tamaño y posición correctos.
- El brillo del botón Entrar se dibuja dentro del botón.

## build-49

- Novedades: enlace clicable "Ver todos los cambios en GitHub".

## build-48

- Splash: la barra de progreso se oculta al llegar al 100%.
- Botón Entrar con pulso y barrido de luz.
- Estilos nuevos de los botones Entrar y Cerrar.

## build-47

- La compilación del modal Acerca de es el número real del APK instalado.
- Botón "Actualizar".

## build-46

- ESC en la pantalla INICIO pide confirmación para cerrar.
- El botón Cerrar del splash pide confirmación.
- Solo el icono usa la fuente Font Awesome.

## build-45

- Modal Acerca de con estilo de ventana de Windows 11 y tema claro/oscuro.

## build-44

- Botón Cerrar en el splash, junto a Entrar.
- Versión en el título del modal Acerca de.
- Símbolo ® después de UnInvent.
