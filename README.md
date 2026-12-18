# Inventario (x3devs)

App Android de inventario, ventas y deudas. Versión 1.3 (versionCode 4).

Los fuentes se recuperaron desde el APK `base.apk` (v1.3) con `jadx`, `aapt2` y `dexdump`
después de perder el código original.

## Características

- 100 % offline. Los datos se guardan en SQLite local (`inventario.db`). No usa Internet.
- 5 pestañas: Inicio, Inventario, Ventas, Deudas y Ajustes.
- Productos, categorías, stock mínimo, reposición y avisos de stock bajo.
- Ventas con carrito, pago en efectivo o fiado, cliente, cambio, historial por día y mes.
- Clientes, deudas, abonos, vencimientos y cobro total.
- Exportar e importar CSV, ajustes del negocio, moneda y borrado de datos.
- Acuerdo de licencia de x3devs.

## Base de datos SQLite

Tablas: `products`, `categories`, `sales`, `customers`, `debts`, `debt_payments`.
Definición completa en `app/src/main/java/com/x3devs/inventario/Db.java`.

## Compilar

Requisitos: JDK 17 o superior y Android SDK (plataforma 36, build-tools 36).

```bash
export JAVA_HOME="C:/Program Files/Eclipse Adoptium/jdk-21.0.12.101-hotspot"
export ANDROID_HOME="C:/Users/kakyc/AppData/Local/Android/Sdk"
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

`local.properties` no se sube al repositorio. Créalo con la ruta de tu Android SDK:

```properties
sdk.dir=C:/Users/kakyc/AppData/Local/Android/Sdk
```

El proyecto firma con la clave de depuración (`app/debug.keystore`). Para publicar en
APKLIS o Play se debe crear una clave de producción.

## Estructura

- `app/src/main/java/com/x3devs/inventario/`: código Java.
  - `MainActivity`: pestañas y navegación.
  - `DashboardScreen`, `InventoryScreen`, `SalesScreen`, `DebtsScreen`, `SettingsScreen`: pantallas.
  - `Db`: base SQLite y lógica de negocio.
  - `Csv`, `CsvImport`: exportar e importar CSV.
  - `Ui`, `License`: interfaz y acuerdo de licencia.
- `app/src/main/res/`: iconos, tema y colores.
