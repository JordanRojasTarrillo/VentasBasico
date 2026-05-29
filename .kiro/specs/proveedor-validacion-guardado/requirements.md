# Requisitos: Corrección de Validación y Guardado en Módulo de Proveedores

## Introducción

El módulo de Proveedores presenta tres problemas críticos que impiden el funcionamiento correcto del CRUD:

1. **Error al guardar**: El modal no se cierra y el proveedor no se persiste en la base de datos
2. **Validación de RUC/DNI inefectiva**: El patrón regex no se aplica correctamente debido a escapes XML
3. **Falta de validación por pestaña**: Aunque actualmente existe una sola pestaña, la arquitectura debe permitir validación independiente por pestaña

Este spec aborda la corrección de estos problemas en el contexto de Jakarta Faces (JSF) con validadores nativos.

## Glosario

- **RUC**: Registro Único de Contribuyente (11 dígitos) - identificador fiscal peruano
- **DNI**: Documento Nacional de Identidad (8 dígitos) - identificador personal peruano
- **Validador**: Componente JSF que verifica la integridad de datos antes de procesarlos
- **Postback**: Envío de datos del formulario al servidor para procesamiento
- **Modal**: Diálogo emergente que requiere interacción antes de continuar
- **Pestaña**: Sección dentro del modal (actualmente una sola, pero extensible)
- **Proveedor**: Entidad comercial que suministra productos

## Requisitos

### Requisito 1: Corrección del Guardado de Proveedores

**Historia de Usuario**: Como usuario del módulo de Proveedores, quiero guardar un nuevo proveedor o actualizar uno existente, para que los cambios se persistan en la base de datos y el modal se cierre automáticamente.

#### Criterios de Aceptación

1. WHEN el usuario completa el formulario con datos válidos y hace clic en "Guardar", THEN el sistema SHALL crear o actualizar el proveedor en la base de datos
2. WHEN el guardado es exitoso, THEN el sistema SHALL cerrar el modal automáticamente
3. WHEN el guardado es exitoso, THEN el sistema SHALL mostrar un mensaje de confirmación (verde/info)
4. WHEN el guardado es exitoso, THEN el sistema SHALL recargar la lista de proveedores en la tabla
5. WHEN ocurre un error durante el guardado, THEN el sistema SHALL mantener el modal abierto con los datos intactos
6. WHEN ocurre un error durante el guardado, THEN el sistema SHALL mostrar un mensaje de error descriptivo
7. WHEN el usuario está en modo edición, THEN el sistema SHALL actualizar el proveedor existente (no crear uno nuevo)
8. WHEN el usuario está en modo creación, THEN el sistema SHALL crear un nuevo proveedor con los datos del formulario

### Requisito 2: Validación Correcta de RUC/DNI

**Historia de Usuario**: Como usuario del módulo de Proveedores, quiero que el campo RUC/DNI valide correctamente que solo acepta 8 dígitos (DNI) o 11 dígitos (RUC), para evitar guardar datos inválidos.

#### Criterios de Aceptación

1. WHEN el usuario ingresa un DNI válido (8 dígitos numéricos), THEN el sistema SHALL aceptar el valor sin mostrar error
2. WHEN el usuario ingresa un RUC válido (11 dígitos numéricos), THEN el sistema SHALL aceptar el valor sin mostrar error
3. WHEN el usuario ingresa menos de 8 dígitos, THEN el sistema SHALL mostrar un mensaje de error de validación
4. WHEN el usuario ingresa 9 o 10 dígitos, THEN el sistema SHALL mostrar un mensaje de error de validación
5. WHEN el usuario ingresa más de 11 dígitos, THEN el sistema SHALL mostrar un mensaje de error de validación
6. WHEN el usuario ingresa caracteres no numéricos, THEN el sistema SHALL mostrar un mensaje de error de validación
7. WHEN el usuario intenta guardar sin llenar el RUC/DNI, THEN el sistema SHALL mostrar un mensaje de error indicando que es obligatorio
8. WHEN el usuario está en modo edición, THEN el sistema SHALL deshabilitar el campo RUC/DNI (solo lectura)

### Requisito 3: Validación Obligatoria por Pestaña

**Historia de Usuario**: Como arquitecto del sistema, quiero que la validación sea independiente por pestaña, para que en el futuro se puedan agregar más pestañas sin afectar la validación existente.

#### Criterios de Aceptación

1. WHEN el usuario intenta guardar sin completar campos obligatorios en la pestaña actual, THEN el sistema SHALL mostrar errores de validación solo para esa pestaña
2. WHEN existen múltiples pestañas, THEN el sistema SHALL permitir navegar entre pestañas sin validar la pestaña no activa
3. WHEN el usuario hace clic en "Guardar", THEN el sistema SHALL validar solo los campos de la pestaña activa
4. WHEN la pestaña actual tiene todos los campos válidos, THEN el sistema SHALL permitir el guardado
5. WHEN se agregan nuevas pestañas en el futuro, THEN la arquitectura de validación SHALL permitir agregar validadores sin modificar la lógica existente

### Requisito 4: Manejo de Errores de Guardado

**Historia de Usuario**: Como usuario del módulo de Proveedores, quiero recibir mensajes de error claros cuando algo falla al guardar, para entender qué salió mal y cómo corregirlo.

#### Criterios de Aceptación

1. WHEN ocurre un error de duplicidad (RUC/DNI ya existe), THEN el sistema SHALL mostrar un mensaje indicando que el RUC/DNI ya está registrado
2. WHEN ocurre un error de base de datos, THEN el sistema SHALL mostrar un mensaje genérico sin exponer detalles técnicos
3. WHEN ocurre un error de validación en el servidor, THEN el sistema SHALL mostrar un mensaje descriptivo del problema
4. WHEN el usuario intenta guardar con datos incompletos, THEN el sistema SHALL mostrar errores de validación antes de intentar guardar
5. WHEN ocurre un error, THEN el sistema SHALL registrar el error en los logs del servidor para auditoría

### Requisito 5: Validación de Teléfono Flexible

**Historia de Usuario**: Como usuario del módulo de Proveedores, quiero que el campo de teléfono sea flexible en su formato, para poder ingresar números con diferentes formatos (con espacios, guiones, paréntesis, etc.).

#### Criterios de Aceptación

1. WHEN el usuario deja el campo de teléfono vacío, THEN el sistema SHALL aceptar el valor (campo opcional)
2. WHEN el usuario ingresa un teléfono con solo números, THEN el sistema SHALL aceptar el valor
3. WHEN el usuario ingresa un teléfono con espacios, guiones o paréntesis, THEN el sistema SHALL aceptar el valor
4. WHEN el usuario ingresa un teléfono con el prefijo internacional (+), THEN el sistema SHALL aceptar el valor
5. WHEN el usuario ingresa menos de 6 caracteres en el teléfono, THEN el sistema SHALL mostrar un mensaje de error
6. WHEN el usuario ingresa más de 20 caracteres en el teléfono, THEN el sistema SHALL mostrar un mensaje de error
7. WHEN el usuario ingresa caracteres especiales no permitidos, THEN el sistema SHALL mostrar un mensaje de error

### Requisito 6: Validación de Razón Social

**Historia de Usuario**: Como usuario del módulo de Proveedores, quiero que el campo de razón social tenga validación de longitud, para asegurar que se ingrese un nombre válido.

#### Criterios de Aceptación

1. WHEN el usuario intenta guardar sin llenar la razón social, THEN el sistema SHALL mostrar un mensaje de error indicando que es obligatoria
2. WHEN el usuario ingresa menos de 2 caracteres, THEN el sistema SHALL mostrar un mensaje de error
3. WHEN el usuario ingresa entre 2 y 120 caracteres, THEN el sistema SHALL aceptar el valor
4. WHEN el usuario ingresa más de 120 caracteres, THEN el sistema SHALL mostrar un mensaje de error

### Requisito 7: Validación de Dirección

**Historia de Usuario**: Como usuario del módulo de Proveedores, quiero que el campo de dirección tenga validación de longitud máxima, para mantener la consistencia de datos.

#### Criterios de Aceptación

1. WHEN el usuario deja el campo de dirección vacío, THEN el sistema SHALL aceptar el valor (campo opcional)
2. WHEN el usuario ingresa hasta 160 caracteres, THEN el sistema SHALL aceptar el valor
3. WHEN el usuario ingresa más de 160 caracteres, THEN el sistema SHALL mostrar un mensaje de error

## Notas Técnicas

- El patrón regex para RUC/DNI debe escaparse correctamente en XML: `^([0-9]{8}|[0-9]{11})$`
- El validador `f:validateRegex` de JSF requiere que los caracteres especiales se escapen en el atributo `pattern`
- La validación debe ocurrir antes del postback para mejorar la experiencia del usuario
- Los mensajes de error deben ser claros y específicos para cada tipo de validación
- El modal debe permanecer abierto si hay errores de validación
- El modal debe cerrarse solo después de un guardado exitoso
