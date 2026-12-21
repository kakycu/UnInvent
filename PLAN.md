# Plan de implementación — UnInvent®

## 0. Hecho en esta iteración
- Modal "Todo Actualizado": footer con "Comprobar de nuevo" y "Cerrar"; iconos de botones más grandes.
- CI: caché de Gradle en `setup-java` para reducir fallos 429 y tiempo.

## 1. Historial de ventas con búsqueda y filtro por fecha
- Objetivo: encontrar una venta por cliente o fecha para reenviar comprobante.
- Cambios:
  - `Db`: añadir `saleGroupsForMonth(String yyyyMM)` y `saleGroupsSearch(String query)` (por nombre de producto o cliente si se agrega campo).
  - `SalesScreen.buildList`: añadir caja de búsqueda y selector de mes (anterior/siguiente) además del día actual.
  - Reutilizar el botón "Reimprimir" existente.
- Esfuerzo: medio. Riesgo: bajo (UI existente).

## 2. Aviso de stock bajo y lista de reposición
- Estado actual: `Product.minStock`, `Db.lowStockCount()`, dashboard muestra avisos y "Ver todos los avisos" -> inventario filtrado.
- Mejoras:
  - Umbral por producto ya existe; asegurar que se guarde al crear/editar (ya).
  - Pantalla "qué comprar": ya `setLowOnly(true)`; añadir total estimado de reposición y botón "Reponer" por producto.
- Esfuerzo: bajo. Riesgo: bajo.

## 3. Confirmación clara y deshacer en acciones destructivas
- Estado actual: `confirmDelete` (producto) y `confirmWipe` (datos) ya usan `ConfirmDialog`.
- Mejoras:
  - Incluir el nombre exacto en el mensaje (producto ya; datos: listar cantidad de productos/ventas que se borrarán).
  - Borrar foto de producto: añadir botón "Eliminar imagen" en el diálogo de edición con confirmación con nombre del producto.
  - Deshacer: toast con acción "Deshacer" durante 5 s para borrar producto (restaurar registro). Requiere soft-delete o reinsertar.
- Esfuerzo: medio. Riesgo: medio (deshacer).

## 4. Build de CI más estable y rápido
- Hecho: `cache: gradle`.
- Adicional: cachear SDK de Android (platforms/build-tools) con `actions/cache` para evitar reinstalar; añadir `--offline` opcional; reintentos en el paso de build.
- Esfuerzo: bajo.

## 5. Reportes de ventas por período con gráficos
- Objetivo: ventas por día/semana/mes para decisiones.
- Cambios:
  - `Db`: `salesByDay(month)`, `salesByWeek`, `salesByMonth` (ya existe `salesByDay` y `totalsForMonth`).
  - Nueva pantalla o sección en Dashboard con gráfico de barras nativo (Canvas) por día del mes seleccionado.
  - Filtro de período (día/semana/mes).
- Librería: evitar dependencia externa; dibujar barras con `Canvas`/`Paint`.
- Esfuerzo: alto. Riesgo: medio.

## 6. Alertas de stock bajo (notificación)
- Enfoque local (sin servicio externo): usar `NotificationManager` + canal; comprobar stock bajo al abrir la app y una vez al día con `AlarmManager`/`WorkManager`.
- Notificación al dueño con lista de productos por debajo del mínimo y acción "Ver".
- Esfuerzo: medio. Riesgo: bajo.
- Alternativa externa: Firebase Cloud Messaging (requiere cuenta/servicio; usar gravity_index si se desea push remoto).

## 7. Recordatorios de deudas por vencer
- Enfoque local: notificación cuando una deuda vence en N días (configurable) usando `AlarmManager`.
- Mostrar deudor, monto y fecha; acción "Ver deudas".
- Esfuerzo: medio. Riesgo: bajo.

## 8. Búsqueda avanzada con filtros
- Inventario: filtrar por categoría, rango de precio y nivel de stock (bajo/normal/alto).
- UI: barra de filtros colapsable en `InventoryScreen` con chips y campos de min/max precio.
- `Db.products` ya acepta texto; añadir sobrecarga con filtros o filtrar en memoria.
- Esfuerzo: medio. Riesgo: bajo.

## Orden sugerido
1. CI (hecho) + modal (hecho).
2. Búsqueda/filtro ventas (1).
3. Búsqueda avanzada inventario (8).
4. Reportes con gráficos (5).
5. Notificaciones locales stock/deudas (6, 7).
6. Confirmaciones + deshacer (3).

## Notas
- Mantener minSdk 21; las notificaciones locales funcionan sin servicios externos.
- No añadir dependencias pesadas; dibujar gráficos con Canvas.
- Cada feature debe compilar con `./gradlew assembleDebug -PbuildNumber=N`.