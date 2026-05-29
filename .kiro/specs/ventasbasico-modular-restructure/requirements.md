# Requirements Document

## Introduction

VentasBasico es una aplicación web Java/JSF (Jakarta EE + PrimeFaces + Hibernate + MySQL) desplegada en Tomcat. Actualmente expone vistas planas sin jerarquía de navegación. Esta reestructuración convierte el sistema en una aplicación modular con sidebar jerárquico desglosable, incorporando cuatro módulos principales: Dashboard, Inventario, Proveedores y Ventas. Se añaden entidades nuevas (Proveedor, Compra, AjusteSalida) y se refactorizan las existentes para soportar las relaciones de negocio requeridas.

---

## Glossary

- **Sistema**: La aplicación web VentasBasico en su conjunto.
- **Sidebar**: Panel de navegación lateral con secciones expandibles/colapsables.
- **Dashboard**: Vista principal con indicadores clave de rendimiento (KPI).
- **KPI**: Indicador clave de rendimiento (valor numérico resumen).
- **Módulo**: Agrupación funcional de vistas accesibles desde el Sidebar.
- **Producto**: Artículo del catálogo con nombre, código de barras, precio de costo, precio de venta y stock.
- **Stock**: Cantidad disponible de un Producto en inventario.
- **Stock_Crítico**: Condición en la que el stock de un Producto es menor a 5 unidades.
- **Proveedor**: Entidad comercial que suministra Productos, identificada por RUC o DNI, razón social, teléfono y dirección.
- **Compra**: Registro de ingreso de stock asociado a un Proveedor y a uno o más Productos, con precio de costo.
- **DetalleCompra**: Línea de una Compra que especifica el Producto, la cantidad y el precio de costo unitario.
- **AjusteSalida**: Registro de salida manual de stock (merma, daño, pérdida) independiente de una Venta.
- **Venta**: Transacción de venta de uno o más Productos a un cliente, con descuento automático de stock.
- **DetalleVenta**: Línea de una Venta que especifica el Producto, la cantidad y el precio unitario al momento de la venta.
- **Boleta**: Documento PDF generado al finalizar una Venta.
- **Kardex**: Historial cronológico de todos los movimientos de stock de un Producto (entradas por Compra, salidas por Venta y salidas por AjusteSalida).
- **POS**: Punto de Venta, interfaz de registro rápido de Ventas.
- **Reporte_Diario**: Resumen de ventas del día exportable a PDF.
- **MovimientoStock**: Evento que modifica el stock de un Producto (Compra, Venta o AjusteSalida).
- **InventarioService**: Servicio de la capa de negocio que gestiona los MovimientoStock.
- **VentaService**: Servicio de la capa de negocio que gestiona el ciclo de vida de una Venta.
- **CompraService**: Servicio de la capa de negocio que gestiona el ciclo de vida de una Compra.
- **AjusteService**: Servicio de la capa de negocio que gestiona los AjusteSalida.
- **ProveedorService**: Servicio de la capa de negocio que gestiona el CRUD de Proveedores.
- **ReporteService**: Servicio de la capa de negocio que genera documentos PDF.
- **NavigationBean**: Bean JSF de sesión que controla el estado del Sidebar y la vista activa.
- **DashboardBean**: Bean JSF que provee los KPI al Dashboard.
- **InventarioBean**: Bean JSF que gestiona las vistas del Módulo Inventario.
- **ProveedorBean**: Bean JSF que gestiona las vistas del Módulo Proveedores.
- **VentasBean**: Bean JSF que gestiona las vistas del Módulo Ventas.

---

## Requirements

---

### Requirement 1: Sidebar jerárquico con navegación modular

**User Story:** Como usuario del sistema, quiero un sidebar con módulos expandibles, para navegar rápidamente entre las secciones sin perder el contexto de la vista actual.

#### Acceptance Criteria

1. THE Sistema SHALL renderizar un Sidebar persistente en todas las vistas autenticadas que contenga los módulos: Dashboard, Inventario, Proveedores y Ventas.
2. WHEN el usuario hace clic en el encabezado de un módulo del Sidebar, THE NavigationBean SHALL alternar el estado expandido/colapsado de ese módulo sin recargar la página completa.
3. WHILE un módulo está expandido, THE Sidebar SHALL mostrar los ítems de navegación secundarios de ese módulo.
4. WHEN el usuario hace clic en un ítem de navegación secundario, THE NavigationBean SHALL actualizar la vista activa y marcar visualmente el ítem seleccionado.
5. THE Sistema SHALL preservar el estado expandido/colapsado del Sidebar durante la sesión del usuario.
6. IF el usuario no está autenticado, THEN THE Sistema SHALL redirigir al usuario a la página de login antes de mostrar el Sidebar y bloquear toda interacción con el Sidebar independientemente de cómo el usuario acceda a la página.

---

### Requirement 2: Dashboard principal con KPIs

**User Story:** Como usuario del sistema, quiero ver un dashboard con indicadores clave al iniciar sesión, para tener una visión rápida del estado del negocio sin necesidad de navegar a cada módulo.

#### Acceptance Criteria

1. WHEN el usuario navega al Dashboard, THE DashboardBean SHALL calcular y exponer los siguientes KPI del día en curso: total de ventas (suma monetaria), número de transacciones, cantidad de Productos en Stock_Crítico y cantidad de AjusteSalida registrados en el día.
2. THE Dashboard SHALL mostrar cada KPI en una tarjeta visual independiente sin gráficos complejos.
3. WHEN el DashboardBean calcula el total de ventas del día, THE DashboardBean SHALL sumar el campo `totalPagado` de todas las Ventas cuya `fechaHora` corresponda a la fecha actual del servidor.
4. WHEN el DashboardBean calcula los Productos en Stock_Crítico, THE DashboardBean SHALL contar los Productos cuyo stock sea menor a 5; los Productos con exactamente 5 unidades no se consideran en Stock_Crítico.
5. IF no existen Ventas en el día en curso, THEN THE DashboardBean SHALL exponer el valor cero en los KPI de ventas y transacciones mostrados al usuario.
6. THE Dashboard SHALL actualizarse con datos frescos en cada carga de página.

---

### Requirement 3: Modelo de datos — Proveedor

**User Story:** Como administrador, quiero registrar proveedores con sus datos fiscales y de contacto, para asociar las compras de stock a su origen comercial.

#### Acceptance Criteria

1. THE Sistema SHALL persistir la entidad Proveedor con los campos: id (PK autoincremental), ruc (VARCHAR 20, único), razonSocial (VARCHAR 150, obligatorio), telefono (VARCHAR 20), direccion (VARCHAR 255) y activo (BOOLEAN, por defecto true).
2. WHEN se intenta guardar un Proveedor con un ruc ya existente en la base de datos, THE ProveedorService SHALL lanzar una excepción de negocio con el mensaje "El RUC/DNI ya está registrado".
3. IF el campo razonSocial de un Proveedor está vacío o es nulo al momento de guardar, THEN THE ProveedorService SHALL lanzar una excepción de negocio con el mensaje "La razón social es obligatoria".
4. THE Sistema SHALL mantener la tabla `proveedores` en la base de datos con una restricción UNIQUE sobre la columna `ruc`.

---

### Requirement 4: Modelo de datos — Compra y DetalleCompra

**User Story:** Como encargado de inventario, quiero registrar compras ligadas a un proveedor, para que el stock de los productos aumente de forma trazable.

#### Acceptance Criteria

1. THE Sistema SHALL persistir la entidad Compra con los campos: id (PK autoincremental), fechaHora (DATETIME, obligatorio), proveedor (FK a `proveedores.id`, obligatorio), totalCosto (DOUBLE, obligatorio) y observacion (VARCHAR 255, opcional).
2. THE Sistema SHALL persistir la entidad DetalleCompra con los campos: id (PK autoincremental), compra (FK a `compras.id`, obligatorio), producto (FK a `producto.id`, obligatorio), cantidad (INT, obligatorio, mayor que cero) y precioCostoUnitario (DOUBLE, obligatorio, mayor que cero).
3. WHEN se persiste una Compra, THE CompraService SHALL incrementar el stock de cada Producto referenciado en los DetalleCompra por la cantidad indicada en cada línea, dentro de la misma transacción de base de datos.
4. WHEN se persiste una Compra, THE CompraService SHALL actualizar el campo `precioCosto` del Producto con el valor `precioCostoUnitario` del DetalleCompra correspondiente.
5. IF la cantidad de un DetalleCompra es menor o igual a cero al momento de guardar, THEN THE CompraService SHALL lanzar una excepción de negocio con el mensaje "La cantidad debe ser mayor a cero".
6. IF el proveedor referenciado en una Compra no existe en la base de datos, THEN THE CompraService SHALL lanzar una excepción de negocio con el mensaje "El proveedor no existe".

---

### Requirement 5: Modelo de datos — AjusteSalida

**User Story:** Como encargado de inventario, quiero registrar salidas manuales de stock (mermas, daños, pérdidas), para que el inventario refleje la realidad sin mezclar estas salidas con las ventas.

#### Acceptance Criteria

1. THE Sistema SHALL persistir la entidad AjusteSalida con los campos: id (PK autoincremental), fechaHora (DATETIME, obligatorio), producto (FK a `producto.id`, obligatorio), cantidad (INT, obligatorio, mayor que cero), motivo (ENUM: MERMA, DAÑO, PÉRDIDA, OTRO; obligatorio) y observacion (VARCHAR 255, opcional).
2. WHEN se persiste un AjusteSalida, THE AjusteService SHALL decrementar el stock del Producto referenciado por la cantidad indicada, dentro de la misma transacción de base de datos.
3. IF la cantidad de un AjusteSalida es mayor al stock actual del Producto al momento de guardar, THEN THE AjusteService SHALL lanzar una excepción de negocio con el mensaje "Stock insuficiente para el ajuste" y no permitir ajustes que resulten en stock negativo.
4. IF la cantidad de un AjusteSalida es menor o igual a cero, THEN THE AjusteService SHALL lanzar una excepción de negocio con el mensaje "La cantidad debe ser mayor a cero".
5. THE AjusteSalida SHALL registrarse de forma independiente a cualquier Venta, sin modificar la tabla `ventas` ni `detalle_ventas`.

---

### Requirement 6: Módulo Inventario — Entradas/Compras

**User Story:** Como encargado de inventario, quiero registrar el ingreso de stock a través de una compra asociada a un proveedor, para mantener el inventario actualizado con trazabilidad de origen.

#### Acceptance Criteria

1. WHEN el usuario accede a la vista "Entradas/Compras", THE InventarioBean SHALL cargar la lista de Proveedores activos para selección.
2. THE InventarioBean SHALL permitir al usuario seleccionar un Proveedor, agregar uno o más Productos con su cantidad y precio de costo unitario, y registrar la Compra.
3. WHEN el usuario confirma el registro de una Compra, THE CompraService SHALL persistir la Compra con sus DetalleCompra y actualizar el stock de cada Producto en la misma transacción, únicamente después de que el usuario haya confirmado el registro.
4. WHEN la Compra se registra exitosamente, THE InventarioBean SHALL mostrar un mensaje de confirmación con el id de la Compra generada y limpiar el formulario.
5. IF ocurre un error durante el registro de la Compra, THEN THE InventarioBean SHALL mostrar el mensaje de error al usuario sin persistir cambios parciales (rollback).
6. THE InventarioBean SHALL validar que se haya seleccionado al menos un Proveedor y al menos un DetalleCompra antes de invocar al CompraService.

---

### Requirement 7: Módulo Inventario — Ajustes de Salida

**User Story:** Como encargado de inventario, quiero registrar salidas manuales de stock con un motivo, para documentar mermas y pérdidas sin afectar el historial de ventas.

#### Acceptance Criteria

1. WHEN el usuario accede a la vista "Ajustes de Salida", THE InventarioBean SHALL cargar la lista de Productos con su stock actual.
2. THE InventarioBean SHALL permitir al usuario seleccionar un Producto, ingresar la cantidad a retirar, seleccionar el motivo (MERMA, DAÑO, PÉRDIDA, OTRO) y una observación opcional.
3. WHEN el usuario confirma el ajuste, THE AjusteService SHALL persistir el AjusteSalida y decrementar el stock del Producto en la misma transacción.
4. WHEN el AjusteSalida se registra exitosamente, THE InventarioBean SHALL mostrar un mensaje de confirmación y actualizar el stock visible del Producto en la lista.
5. IF el AjusteService lanza una excepción de negocio, THEN THE InventarioBean SHALL mostrar el mensaje de la excepción al usuario sin persistir cambios.

---

### Requirement 8: Módulo Inventario — Control de Stock

**User Story:** Como encargado de inventario, quiero ver la lista completa de productos con sus precios y cantidades actuales, para identificar rápidamente los productos con stock bajo.

#### Acceptance Criteria

1. WHEN el usuario accede a la vista "Control de Stock", THE InventarioBean SHALL cargar todos los Productos ordenados por nombre ascendente.
2. THE InventarioBean SHALL exponer para cada Producto: nombre, código de barras, precio de costo, precio de venta y stock actual.
3. THE Sistema SHALL resaltar visualmente los Productos cuyo stock sea menor a 5 unidades (Stock_Crítico), incluyendo los Productos con stock igual a cero, con el mismo estilo visual que los Productos con stock entre 1 y 4 unidades.
4. THE InventarioBean SHALL permitir filtrar la lista de Productos por nombre o código de barras mediante una búsqueda en tiempo real en el cliente.
5. WHEN el usuario edita el precio de venta o el precio de costo de un Producto directamente en la lista, THE InventarioBean SHALL persistir el cambio mediante el ProductoDAO.

---

### Requirement 9: Módulo Inventario — Reportes e Historial (Kardex)

**User Story:** Como encargado de inventario, quiero ver el historial de movimientos de stock de cada producto y exportarlo a PDF, para auditar entradas, salidas y ajustes.

#### Acceptance Criteria

1. WHEN el usuario accede a la vista "Reportes e Historial", THE InventarioBean SHALL permitir seleccionar un Producto y un rango de fechas.
2. WHEN el usuario consulta el Kardex de un Producto, THE InventarioService SHALL retornar la lista de MovimientoStock del Producto en el rango de fechas indicado, ordenada cronológicamente ascendente.
3. THE InventarioService SHALL incluir en el Kardex los movimientos de tipo: ENTRADA (Compra), SALIDA_VENTA (DetalleVenta) y SALIDA_AJUSTE (AjusteSalida), con fecha, tipo, cantidad, stock resultante y referencia (id de la Compra, Venta o AjusteSalida).
4. WHEN el usuario solicita exportar el Kardex a PDF, THE ReporteService SHALL generar un documento PDF con la tabla de movimientos del Producto seleccionado en el rango de fechas indicado.
5. WHEN el PDF del Kardex se genera exitosamente, THE Sistema SHALL enviarlo al navegador como descarga con el nombre `kardex_{nombreProducto}_{fecha}.pdf`; IF la generación del PDF falla, THEN THE Sistema SHALL mostrar un mensaje de error al usuario sin enviar ningún contenido al navegador.
6. IF no existen movimientos para el Producto en el rango de fechas seleccionado, THEN THE InventarioBean SHALL mostrar el mensaje "No hay movimientos en el período seleccionado" sin generar el PDF.

---

### Requirement 10: Módulo Proveedores — Directorio/Registro (CRUD)

**User Story:** Como administrador, quiero gestionar el directorio de proveedores con operaciones de alta, consulta, modificación y baja lógica, para mantener actualizada la información de los suministradores.

#### Acceptance Criteria

1. WHEN el usuario accede a la vista "Directorio/Registro", THE ProveedorBean SHALL cargar la lista de todos los Proveedores activos ordenados por razón social ascendente.
2. THE ProveedorBean SHALL permitir crear un nuevo Proveedor con los campos: ruc, razonSocial, telefono y direccion.
3. WHEN el usuario guarda un nuevo Proveedor, THE ProveedorService SHALL validar los campos obligatorios y la unicidad del ruc antes de persistir; IF cualquier validación falla, THEN THE ProveedorService SHALL impedir el guardado por completo y retornar el mensaje de error correspondiente.
4. THE ProveedorBean SHALL permitir editar los campos telefono, direccion y razonSocial de un Proveedor existente.
5. WHEN el usuario solicita eliminar un Proveedor, THE ProveedorService SHALL realizar una baja lógica estableciendo el campo `activo` en false, sin eliminar el registro de la base de datos.
6. IF un Proveedor tiene Compras asociadas y el usuario intenta eliminarlo, THEN THE ProveedorService SHALL realizar la baja lógica sin eliminar las Compras históricas.
7. THE ProveedorBean SHALL permitir buscar Proveedores por razón social o ruc mediante un filtro en la lista.

---

### Requirement 11: Módulo Proveedores — Historial de Compras por Proveedor

**User Story:** Como administrador, quiero ver el historial de compras realizadas a cada proveedor con el gasto total acumulado, para evaluar la relación comercial con cada suministrador.

#### Acceptance Criteria

1. WHEN el usuario selecciona un Proveedor en la vista "Historial de Compras", THE ProveedorBean SHALL cargar todas las Compras asociadas a ese Proveedor ordenadas por fechaHora descendente.
2. THE ProveedorBean SHALL mostrar para cada Compra: id, fechaHora, lista de productos comprados con cantidades y precios de costo, y totalCosto.
3. THE ProveedorBean SHALL calcular y mostrar el gasto total acumulado del Proveedor seleccionado como la suma de `totalCosto` de todas sus Compras.
4. THE ProveedorBean SHALL permitir filtrar el historial de Compras por rango de fechas.
5. IF el Proveedor seleccionado no tiene Compras registradas, THEN THE ProveedorBean SHALL mostrar el mensaje "Sin compras registradas para este proveedor" y el gasto acumulado exactamente en cero.

---

### Requirement 12: Módulo Ventas — Punto de Venta (POS)

**User Story:** Como cajero, quiero registrar ventas rápidamente desde el POS, para que el stock se descuente automáticamente y se genere la boleta al finalizar.

#### Acceptance Criteria

1. WHEN el usuario accede a la vista "Punto de Venta", THE PosBean SHALL cargar la lista de Productos disponibles con stock mayor a cero.
2. THE PosBean SHALL permitir buscar Productos por nombre o código de barras; WHEN se ingresa un código de barras exacto, THE PosBean SHALL agregar el Producto al carrito automáticamente.
3. THE PosBean SHALL mantener un carrito de compra con los Productos seleccionados, sus cantidades y subtotales, y mostrar el total acumulado en tiempo real.
4. WHEN el usuario finaliza la venta, THE VentaService SHALL persistir la Venta con sus DetalleVenta y decrementar el stock de cada Producto en la misma transacción de base de datos.
5. WHEN la Venta se persiste exitosamente, THE ReporteService SHALL generar la Boleta en PDF y THE Sistema SHALL redirigir al navegador al PDF generado; IF la Venta falla, THE Sistema SHALL mostrar el error sin generar PDF ni redirigir.
6. IF el stock de algún Producto en el carrito es insuficiente al momento de finalizar la venta, THEN THE VentaService SHALL lanzar una excepción de negocio con el mensaje "Stock insuficiente para [nombre del producto]" y no persistir ningún cambio.
7. IF el carrito está vacío al intentar finalizar la venta, THEN THE PosBean SHALL mostrar el mensaje "El carrito está vacío" sin invocar al VentaService.

---

### Requirement 13: Módulo Ventas — Historial de Ventas

**User Story:** Como administrador, quiero consultar el historial de boletas y facturas emitidas, para auditar las transacciones realizadas.

#### Acceptance Criteria

1. WHEN el usuario accede a la vista "Historial de Ventas", THE VentasBean SHALL cargar las Ventas del día en curso por defecto, ordenadas por fechaHora descendente.
2. THE VentasBean SHALL permitir filtrar el historial por rango de fechas.
3. THE VentasBean SHALL mostrar para cada Venta: id, fechaHora, nombre del cliente, lista de productos con cantidades y precios unitarios, y totalPagado.
4. WHEN el usuario selecciona una Venta del historial, THE VentasBean SHALL permitir regenerar y descargar la Boleta en PDF de esa Venta.
5. IF no existen Ventas en el rango de fechas seleccionado, THEN THE VentasBean SHALL mostrar el mensaje "No hay ventas en el período seleccionado".

---

### Requirement 14: Módulo Ventas — Reporte Diario / Cierre de Caja (PDF)

**User Story:** Como administrador, quiero generar el reporte de cierre de caja del día en PDF, para tener un resumen imprimible de las ventas, ingresos y ganancias del día.

#### Acceptance Criteria

1. WHEN el usuario accede a la vista "Reporte Diario/PDF", THE VentasBean SHALL calcular para la fecha seleccionada: total recaudado, ganancia neta, número de transacciones y lista de Ventas del día.
2. WHEN el usuario solicita exportar el reporte a PDF, THE ReporteService SHALL generar un documento PDF con el resumen del día: fecha, total recaudado, ganancia neta, número de transacciones y tabla de Ventas con sus detalles.
3. WHEN el PDF del reporte diario se genera exitosamente, THE Sistema SHALL enviarlo al navegador como descarga con el nombre `reporte_diario_{fecha}.pdf`.
4. THE VentasBean SHALL calcular la ganancia neta del día como la suma de `(precioUnitario - precioCosto) * cantidad` de todos los DetalleVenta de las Ventas del día.
5. IF no existen Ventas en la fecha seleccionada, THEN THE ReporteService SHALL generar igualmente el PDF con los totales en cero e indicar "Sin ventas registradas en la fecha"; WHEN existen Ventas con ganancia neta igual a cero (por ejemplo, ventas al precio de costo), THE ReporteService SHALL generar el PDF con los totales calculados aunque sean cero.

---

### Requirement 15: Integridad transaccional de los movimientos de stock

**User Story:** Como administrador del sistema, quiero que todos los cambios de stock sean atómicos, para garantizar que el inventario nunca quede en un estado inconsistente.

#### Acceptance Criteria

1. WHEN el CompraService persiste una Compra, THE CompraService SHALL ejecutar la persistencia de la Compra, los DetalleCompra y la actualización del stock de cada Producto en una única transacción de base de datos; IF cualquier operación falla, THEN THE CompraService SHALL revertir todos los cambios de esa transacción.
2. WHEN el VentaService persiste una Venta, THE VentaService SHALL ejecutar la persistencia de la Venta, los DetalleVenta y el decremento del stock de cada Producto en una única transacción de base de datos; IF cualquier operación falla, THEN THE VentaService SHALL revertir todos los cambios de esa transacción.
3. WHEN el AjusteService persiste un AjusteSalida, THE AjusteService SHALL ejecutar la persistencia del AjusteSalida y el decremento del stock del Producto en una única transacción de base de datos; IF cualquier operación falla, THEN THE AjusteService SHALL revertir todos los cambios de esa transacción.
4. THE Sistema SHALL garantizar que el stock de un Producto nunca sea negativo como resultado de una Venta o AjusteSalida.

---

### Requirement 16: Generación de PDF con OpenPDF

**User Story:** Como usuario del sistema, quiero que los documentos PDF (boletas, Kardex, reporte diario) se generen con la librería OpenPDF ya incluida en el proyecto, para no introducir dependencias adicionales.

#### Acceptance Criteria

1. THE ReporteService SHALL generar todos los documentos PDF utilizando la librería `com.github.librepdf:openpdf` ya declarada en el `pom.xml`.
2. THE ReporteService SHALL codificar todos los textos de los PDF en UTF-8 para soportar caracteres especiales del español (tildes, ñ).
3. WHEN el ReporteService genera un PDF, THE ReporteService SHALL escribir el contenido directamente en el `OutputStream` del `HttpServletResponse` con el Content-Type `application/pdf`.
4. THE ReporteService SHALL establecer el encabezado `Content-Disposition: attachment; filename="{nombre}.pdf"` en el `HttpServletResponse` antes de escribir el PDF.

---

### Requirement 17: Refactorización del modelo Cliente/Proveedor

**User Story:** Como desarrollador, quiero separar la entidad Proveedor de la entidad Cliente, para que cada una tenga sus propios campos específicos y las relaciones de negocio sean explícitas.

#### Acceptance Criteria

1. THE Sistema SHALL mantener la entidad `Cliente` (tabla `clientes`) con los campos actuales para las ventas que requieren datos del comprador.
2. THE Sistema SHALL crear la entidad `Proveedor` (tabla `proveedores`) como entidad independiente de `Cliente`, con los campos definidos en el Requerimiento 3.
3. THE Sistema SHALL actualizar la entidad `Compra` para que su FK `proveedor_id` referencie la tabla `proveedores` y no la tabla `clientes`.
4. WHEN se migra la base de datos, THE Sistema SHALL preservar los datos existentes en la tabla `clientes` sin modificarlos; la vinculación de Compras históricas a registros de Proveedor requerirá limpieza manual de datos.

---

### Requirement 18: Estructura de paquetes Java para los nuevos componentes

**User Story:** Como desarrollador, quiero que los nuevos beans, servicios y DAOs sigan la estructura de paquetes existente del proyecto, para mantener la coherencia del código base.

#### Acceptance Criteria

1. THE Sistema SHALL ubicar las nuevas entidades JPA en el paquete `com.pe.senati.ventasbasico.model`.
2. THE Sistema SHALL ubicar los nuevos DAOs en el paquete `com.pe.senati.ventasbasico.dao`.
3. THE Sistema SHALL ubicar los nuevos servicios de negocio en el paquete `com.pe.senati.ventasbasico.service`.
4. THE Sistema SHALL ubicar los nuevos beans JSF en el paquete `com.pe.senati.ventasbasico.controller`.
5. THE Sistema SHALL ubicar las nuevas vistas XHTML en el directorio `src/main/webapp/views/` organizadas por módulo: `views/inventario/`, `views/proveedores/` y `views/ventas/`.
