# Control de cambios de UnInvent®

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

## build-113

- Ajustes: modal Borrar Todo rediseñado, cards colapsables, verificación admin en mayúsculas y fixes de datos de ejemplo

## build-112

- Muestra/oculta PIN con icono de ojo, icono de tipo de negocio en el encabezado y etiqueta semanal con dia de la semana

## build-111

- Rediseña modal Buscando Actualizaciones segun HTML y permite acceso a Ajustes para todos los roles

## build-110

- Ajustes: permisos por rol, etiquetas y autoedicion de perfil

## build-109

- Permite a usuarios sin permiso editar su propio perfil desde el icono de usuarios

## build-108

- Corrige import de TypedValue en toggle de PIN

## build-107

- Actualiza UnInvent: respaldo/restauracion, negocios, permisos y UI

## build-106

- fix(backup): asegurar extension final del archivo guardado

## build-105

- fix(password/backup): icono ojito invertido y extension segun cifrado

## build-104

- fix(password): mantener campo en modo contraseña al abrir modal

## build-103

- feat(password): modal nativo de contraseña con toggle de visibilidad correcto

## build-102

- feat(backup): cifrado opcional con contraseña (AES-256 GCM)

## build-101

- feat(header): mover version y build a la linea de la fecha

## build-100

- fix(ui): tilde en 'ubicacion' -> 'ubicación' en modal de respaldo

## build-99

- feat(settings): boton Restaurar rojo sangre y etiquetas Seleccionar ubicacion/Restaurar Datos/Iniciar respaldo

## build-98

- fix(backup): respaldar y restaurar opciones de avisos y actualizaciones

## build-97

- chore(build): unificar numero de build con GitHub (ultimo tag remoto + 1)

## build-96

- feat(control-legal): busqueda fija de documentos, zoom en el visor PDF y 7 PDFs nuevos

## build-95

- feat: actualizar guia_local.db con normas recientes (2025-2026)

## build-94

- feat: Control Legal pregunta session, PDF export and UI fixes

## build-93

- feat: boton importar respaldo en primer inicio, PDF y mejoras de impresion

## build-92

- feat: Control Legal completo, impresion Bluetooth y mejoras UI/UX

## build-91

- Listado de precios en carta con encabezado de fecha, usuario y rol

## build-90

- Numeracion de paginas y totales en listado de precios

## build-89

- Colores de existencia en listado de precios

## build-88

- Listado de precios con existencia y modal nativo cerrar caja

## build-87

- Permitir editar y eliminar gastos del dia con caja abierta sin cierre

## build-86

- Stock cero deshabilitado, contador en cero y CSV con pago/referencia

## build-85

- Pago en Linea en arqueo y referencia de pago en ventas

## build-84

- Vista previa nativa completa del recibo y estado verde en arqueo

## build-83

- Caja solo espera efectivo real y comprobante nativo sin WebView

## build-82

- EnZona cuadra visible y limpiar conteo limpia TM/EnZona

## build-81

- EnZona cuadra visible y limpiar conteo limpia TM/EnZona

## build-80

- Teclado visible en NewUserModal y arqueo contempla todos los pagos

## build-79

- Modal nativo de nuevo usuario con diseño exacto

## build-78

- Color verde en arqueo cuando cuadra

## build-77

- Color verde en arqueo cuando cuadra

## build-76

- feat: arqueo con confirmacion si no cuadra, diferencias TM/EnZona y boton + flotante en Ventas

## build-75

- fix: swipe horizontal claro y quitar boton + redundante en ventas

## build-74

- feat: usuarios con tema, boton + en ventas, swipe entre tabs, ajustes actualizaciones

## build-73

- feat: denominacion 1 CUP, total flotante, aviso deudas, quitar caja del header

## build-72

- feat: finalizar dia con arqueo, usuarios en header, caja en footer, tema en verde

## build-71

- feat: editar cargos personalizados, permisos por rol y aviso de stock minimo

## build-70

- feat: boton + en sesion actual y card Cargos personalizados en Usuarios

## build-69

- fix: etiquetas USD a CUP y EUR a CUP sin MN

## build-68

- feat: USD y EUR en una misma linea en Ajustes; circulos del PIN en verde bootstrap

## build-67

- feat: importar respaldo en primer arranque de AuthActivity y reiniciar a splash

## build-66

- build: recompilar DescomprimirSalvas.exe sin inyeccion Python (icono via Icon del Form)

## build-65

- feat: actualizaciones DescomprimirSalvas VB6/C++ y ajustes de build

## build-64

- feat: Contador de Dinero como pantalla integrada, colores por tema y mejoras de reportes

## build-63

- feat: Herramientas en el header con modal nativo, Contador de Dinero y tasas USD/EUR en Ajustes

## build-62

- feat: elegir respaldo comprimido (.json.gz) o JSON sin comprimir (.json) con casilla en el modal

## build-61

- Version nativa C++ de Descomprimir salvas sin dependencias

## build-60

- Descomprimir salvas en VB6 puro sin DLL ni PowerShell

## build-59

- Corregir tamano del boton y hacer funcionar barra de progreso (animacion)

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

## build-43

- Aplicar ideas 2, 4 y 8: XLSX, notificacion stock bajo y compresion

## build-42

- Aplicar ideas 2, 4 y 8: XLSX, notificacion stock bajo y compresion

## build-41

- Limpiar mapeo de iconos redundante

## build-40

- Limpiar mapeo de iconos redundante

## build-39

- Incluir codigo en listado de precios

## build-38

- Incluir codigo en listado de precios

## build-37

- Reorganizar reportes con pestanas e incluir listado en ajustes

## build-36

- Adaptar modal caja cerrada al tema y reducir ancho

## build-35

- Ajustar texto del modal cerrar sesion/aplicacion

## build-34

- Ajustar texto del modal cerrar sesion/aplicacion

## build-33

- Mejorar PDFs con icono, header, footer y numero de pagina

## build-32

- Agrandar boton Nueva Venta

## build-31

- Agrandar boton Nueva Venta

## build-30

- Hacer backdrop del modal caja cerrada semitransparente

## build-29

- Corregir icono Ir a Caja en modal caja cerrada

## build-28

- Corregir icono Ir a Caja en modal caja cerrada

## build-27

- Corregir modal caja cerrada: fecha debajo e iconos en botones

## build-26

- Quitar Caja del footer y modal nativo de caja cerrada

## build-25

- Ajustar icono del modal de datos de ejemplo

## build-24

- Ajustar icono del modal de datos de ejemplo

## build-23

- Permitir reabrir caja cerrada del dia para vender

## build-22

- Limpiar assets y codigo WebView no usado; corregir boton reabrir

## build-21

- Corregir modal primer inicio y agregar icono a boton reabrir

## build-20

- Implementar modal nativo con diseño exacto para primer inicio

## build-19

- Corregir visibilidad del modal de primer inicio

## build-18

- Corregir modal de primer inicio: offline, progreso y navegacion

## build-17

- Corregir modal de primer inicio: offline, progreso y navegacion

## build-16

- feat: modal de restaurar datos con el diseno Touch Moderno

## build-15

- feat: modal de respaldo y restauracion con progreso real, scroll estable en Ajustes y footer sin pestana Ajustes

## build-14

- feat: paginacion en productos, ventas y deudas, y feedback tactil adaptativo en modales

## build-13

- feat: modal nativo de permisos con diseno Touch Moderno y tema claro/oscuro

## build-12

- feat: mejora modal de usuarios, imagenes de productos y datos demo

## build-11

- feat: calendario WebView, seguridad PIN, Eliminar Pagadas, reporte ventas y Restaurar

## build-10

- feat: boton de permisos por usuario y actualizacion de UI

## build-9

- fix: espaciado vertical del teclado del PIN en inicio de sesión

## build-8

- feat: modal nativo de PIN incorrecto y ajustes de inicio de sesión

## build-7

- feat: PIN de 6 digitos, teclado compacto, iconos en botones y modal ¿Terminar Aplicación?

## build-6

- feat: acceso directo en Inicio y corregir boton Cerrar del modal de ayuda

## build-5

- chore: renumerar version a 1.0.5 build 5 con incremento automatico y assets debug/release separados

## build-3 (v1.0.5)

- Nuevo modal "Todo Actualizado" con diseño de ventana de Windows 11 (hero, comparación de versiones y botón "Comprobar de nuevo").
- En Ajustes, sección Datos: se deshabilita "Exportar CSV" cuando no hay productos en la base de datos.
- Versión actualizada a 1.0.5 (build 3).

Cada compilación de GitHub tiene su sección. La app abre la sección de la versión instalada.
Si la sección de una compilación no existe todavía, el enlace de NOVEDADES abre la página de esa release.
Cada build de GitHub añade su propia sección en este archivo, en la rama changelog. La rama main no cambia.

## Próxima compilación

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
- Versión renumerada a 1.0.5 Build 5; los builds siguientes se incrementan automáticamente (6, 7, 8...) usando el último tag `build-N`.
- Actualizador: descarga el APK correspondiente al tipo instalado (debug o release) y los assets de GitHub llevan nombres distintos para no sobrescribirse.
- Modal «¿Necesitas ayuda?»: enlace clicable «Sitio web» con https://www.unicorniosoftware.gt.tc/ después de Autor y Compañía.
- Modal «Cobrar venta»: opciones y botones alcanzables con el teclado visible.
- Ajustes: la tarjeta «Actualizaciones» muestra la versión y la compilación instaladas, igual que el modal al buscar una actualización.
- Compilación: sin valores fijos de versión o build en Java; el número se deriva de `-PbuildNumber`, del entorno del CI o del mayor tag `build-N` publicado en GitHub (coordinado con las releases), con los tags locales y el historial git como respaldo; aparece junto a la versión y en el nombre del APK.
