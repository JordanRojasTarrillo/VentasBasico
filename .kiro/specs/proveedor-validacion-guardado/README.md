# Spec: Corrección de Validación y Guardado en Módulo de Proveedores

## Resumen Ejecutivo

Este spec aborda tres problemas críticos en el módulo de Proveedores de VentasBasico:

1. **Error al guardar**: El modal no se cierra después de guardar un proveedor
2. **Validación de RUC/DNI inefectiva**: El patrón regex no funciona debido a escapes XML incorrectos
3. **Falta de validación por pestaña**: La arquitectura no está preparada para múltiples pestañas

## Problemas Identificados

### Problema 1: Modal No Se Cierra

**Síntoma**: Usuario completa formulario, hace clic en "Guardar", pero el modal permanece abierto.

**Causa Raíz**: El método `guardar()` en ProveedorBean ejecuta `cerrarModal()` incluso si ocurre una excepción.

**Impacto**: Usuario no puede confirmar si el guardado fue exitoso, experiencia confusa.

### Problema 2: Validación de RUC/DNI No Funciona

**Síntoma**: El campo RUC/DNI acepta valores inválidos (menos de 8 dígitos, más de 11, caracteres no numéricos).

**Causa Raíz**: El patrón regex `^([0-9]{8}|[0-9]{11})$` está correctamente escrito, pero el validador JSF `f:validateRegex` requiere escapes XML correctos.

**Impacto**: Se guardan datos inválidos en la base de datos, inconsistencia de datos.

### Problema 3: Falta de Validación por Pestaña

**Síntoma**: Aunque actualmente solo hay una pestaña, la arquitectura no está preparada para agregar más.

**Causa Raíz**: La validación está acoplada al formulario completo, no a pestañas individuales.

**Impacto**: Difícil de extender en el futuro, riesgo de romper funcionalidad existente.

## Solución Propuesta

### Corrección del Flujo de Guardado

```
Antes:
try {
    guardar()
    cerrarModal()  // ❌ Se ejecuta incluso si hay error
} catch (Exception e) {
    mostrarError()
}

Después:
try {
    guardar()
    cerrarModal()  // ✅ Solo si éxito
} catch (IllegalArgumentException e) {
    mostrarError()  // Modal permanece abierto
}
```

### Validadores Correctos

```xml
<!-- RUC/DNI: 8 o 11 dígitos -->
<f:validateRegex pattern="^([0-9]{8}|[0-9]{11})$"
                 message="RUC/DNI inválido: debe tener 8 (DNI) o 11 (RUC) dígitos."/>

<!-- Teléfono: flexible, 6-20 caracteres -->
<f:validateRegex pattern="^([0-9\s()+-]{6,20})?$"
                 message="Teléfono inválido: 6-20 caracteres permitidos."/>
```

### Arquitectura Extensible

```xml
<!-- Pestaña 1: Datos Básicos -->
<h:panelGroup rendered="#{proveedorBean.pestanaActiva == 'datos'}">
    <!-- Validadores para datos básicos -->
</h:panelGroup>

<!-- Pestaña 2: Contactos (futura) -->
<h:panelGroup rendered="#{proveedorBean.pestanaActiva == 'contactos'}">
    <!-- Validadores para contactos -->
</h:panelGroup>
```

## Archivos del Spec

- **requirements.md**: Requisitos detallados con criterios de aceptación
- **design.md**: Diseño arquitectónico, componentes, flujos
- **tasks.md**: Plan de implementación con tareas específicas
- **IMPLEMENTACION.md**: Ejemplos de código y guía paso a paso
- **README.md**: Este archivo

## Requisitos Clave

### Requisito 1: Corrección del Guardado
- El modal debe cerrarse solo después de un guardado exitoso
- Si hay error, el modal permanece abierto con datos intactos
- Se muestra mensaje de confirmación o error

### Requisito 2: Validación de RUC/DNI
- Acepta 8 dígitos (DNI) o 11 dígitos (RUC)
- Rechaza otros formatos
- Campo deshabilitado en modo edición

### Requisito 3: Validación Flexible de Teléfono
- Campo opcional
- Permite números, espacios, paréntesis, guiones, signo más
- 6-20 caracteres si se llena

### Requisito 4: Manejo de Errores
- Mensajes descriptivos para cada tipo de error
- Validación de duplicidad de RUC
- Registro de errores en logs

## Impacto

### Beneficios

- ✅ Experiencia de usuario mejorada (feedback claro)
- ✅ Integridad de datos (validación correcta)
- ✅ Arquitectura extensible (preparada para futuras pestañas)
- ✅ Manejo de errores robusto

### Riesgos Mitigados

- ❌ Datos inválidos en BD
- ❌ Modal atrapado sin poder cerrar
- ❌ Dificultad para extender funcionalidad

## Estimación

- **Análisis**: 1 hora
- **Implementación**: 3-4 horas
- **Pruebas**: 2-3 horas
- **Total**: 6-8 horas

## Próximos Pasos

1. Revisar este spec con el equipo
2. Ejecutar tareas en orden (tasks.md)
3. Ejecutar pruebas después de cada tarea
4. Validar en ambiente de desarrollo
5. Desplegar a producción

## Contacto

Para preguntas o aclaraciones sobre este spec, consultar con el arquitecto del proyecto.

---

**Versión**: 1.0  
**Fecha**: 2024  
**Estado**: Listo para implementación
