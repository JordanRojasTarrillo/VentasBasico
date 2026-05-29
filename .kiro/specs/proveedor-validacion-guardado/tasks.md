# Plan de Implementación: Corrección de Validación y Guardado en Módulo de Proveedores

## Descripción General

Este plan implementa las correcciones necesarias para resolver los problemas de validación y guardado en el módulo de Proveedores. Las tareas están organizadas en orden de dependencia, comenzando con la corrección del flujo de guardado, seguida de la validación de campos, y finalizando con pruebas exhaustivas.

## Tareas

- [ ] 1. Corrección del Flujo de Guardado en ProveedorBean
  - [ ] 1.1 Mejorar el método guardar() para capturar excepciones específicas
    - Modificar `ProveedorBean.guardar()` para diferenciar entre errores de duplicidad, validación y BD
    - Implementar captura de `ConstraintViolationException` para RUC duplicado
    - Implementar captura de `EntityExistsException` para entidades duplicadas
    - Implementar captura genérica de `Exception` para otros errores
    - Asegurar que el modal solo se cierra si el guardado es exitoso
    - Mostrar mensajes descriptivos para cada tipo de error
    - _Requisitos: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8_

  - [ ] 1.2 Verificar que cerrarModal() se ejecuta solo después de guardado exitoso
    - Confirmar que `cerrarModal()` se llama dentro del bloque try (después de guardado exitoso)
    - Verificar que `cargarLista()` se ejecuta después de cerrar modal
    - Asegurar que el modal permanece abierto si hay excepciones
    - _Requisitos: 1.2, 1.5_

  - [ ] 1.3 Implementar actualización correcta de componentes JSF
    - Verificar que `update="tablaProveedores modalProveedorCapa msgsGlobal"` está en el botón Guardar
    - Asegurar que los mensajes globales se muestren correctamente
    - Verificar que la tabla se recarga después de guardar
    - _Requisitos: 1.3, 1.4_

- [ ] 2. Corrección de Validadores en directorio.xhtml
  - [ ] 2.1 Corregir validador de RUC/DNI con escapes XML correctos
    - Reemplazar patrón `^([0-9]{8}|[0-9]{11})$` en el campo modRuc
    - Verificar que el patrón acepta 8 dígitos (DNI) o 11 dígitos (RUC)
    - Verificar que rechaza otros formatos (menos de 8, 9-10, más de 11, caracteres no numéricos)
    - Asegurar que el mensaje de error es claro: "RUC/DNI inválido: debe tener 8 (DNI) o 11 (RUC) dígitos, solo números."
    - _Requisitos: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7, 2.8_

  - [ ] 2.2 Deshabilitar campo RUC/DNI en modo edición
    - Verificar que `readonly="#{proveedorBean.modoEdicion}"` está en el campo modRuc
    - Confirmar que el campo es de solo lectura cuando se edita un proveedor existente
    - _Requisitos: 2.8_

  - [ ] 2.3 Validar campo Razón Social
    - Verificar que existe `required="true"` en el campo modRazon
    - Verificar que existe `<f:validateLength minimum="2" maximum="120"/>`
    - Asegurar que el mensaje de error es claro
    - _Requisitos: 6.1, 6.2, 6.3, 6.4_

  - [ ] 2.4 Validar campo Teléfono (flexible)
    - Verificar que el campo modTel es opcional (sin required="true")
    - Implementar patrón regex flexible: `^([0-9\s()+-]{6,20})?$`
    - Permitir: números, espacios, paréntesis, guiones, signo más
    - Permitir campo vacío
    - Rechazar menos de 6 caracteres (si se llena)
    - Rechazar más de 20 caracteres
    - Asegurar que el mensaje de error es claro
    - _Requisitos: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7_

  - [ ] 2.5 Validar campo Dirección
    - Verificar que el campo modDir es opcional (sin required="true")
    - Verificar que existe `<f:validateLength maximum="160"/>`
    - Asegurar que el mensaje de error es claro
    - _Requisitos: 7.1, 7.2, 7.3_

  - [ ] 2.6 Verificar atributo process="@form" en botón Guardar
    - Confirmar que el botón Guardar tiene `process="@form"`
    - Esto asegura que todos los campos se validen antes de ejecutar la acción
    - _Requisitos: 1.1, 2.1, 6.1, 7.1_

- [ ] 3. Mejora de ProveedorService para Validación de Duplicidad
  - [ ] 3.1 Implementar validación de RUC duplicado en crear()
    - Verificar que `proveedorDAO.findByRuc(ruc)` retorna null antes de crear
    - Lanzar `IllegalArgumentException` con mensaje: "RUC/DNI ya existe en el sistema"
    - _Requisitos: 4.1, 1.1_

  - [ ] 3.2 Implementar validación de RUC duplicado en actualizar()
    - Verificar que el proveedor existe antes de actualizar
    - Si el RUC cambió, verificar que el nuevo RUC no existe en otro proveedor
    - Lanzar `IllegalArgumentException` con mensaje descriptivo
    - _Requisitos: 4.1, 1.7_

  - [ ] 3.3 Implementar manejo de excepciones en ProveedorBean
    - Capturar `IllegalArgumentException` y mostrar mensaje al usuario
    - Capturar `DataIntegrityViolationException` para errores de BD
    - Capturar excepciones genéricas y mostrar mensaje seguro
    - _Requisitos: 4.1, 4.2, 4.3, 4.4, 4.5_

- [ ] 4. Pruebas Unitarias
  - [ ]* 4.1 Escribir pruebas para ProveedorService.crear()
    - Prueba: crear proveedor con datos válidos
    - Prueba: crear proveedor con RUC duplicado (debe lanzar excepción)
    - Prueba: verificar que los datos se persisten correctamente
    - _Requisitos: 1.1, 4.1_

  - [ ]* 4.2 Escribir pruebas para ProveedorService.actualizar()
    - Prueba: actualizar proveedor existente
    - Prueba: actualizar con RUC duplicado (debe lanzar excepción)
    - Prueba: verificar que los cambios se persisten
    - _Requisitos: 1.7, 4.1_

  - [ ]* 4.3 Escribir pruebas para ProveedorBean.guardar()
    - Prueba: guardar nuevo proveedor (modo creación)
    - Prueba: guardar proveedor existente (modo edición)
    - Prueba: verificar que modal se cierra después de guardar exitoso
    - Prueba: verificar que modal permanece abierto si hay error
    - _Requisitos: 1.1, 1.2, 1.5, 1.6_

- [ ] 5. Pruebas de Validación de Campos
  - [ ]* 5.1 Pruebas de validación de RUC/DNI
    - Prueba: DNI válido (8 dígitos) - debe aceptar
    - Prueba: RUC válido (11 dígitos) - debe aceptar
    - Prueba: menos de 8 dígitos - debe rechazar
    - Prueba: 9-10 dígitos - debe rechazar
    - Prueba: más de 11 dígitos - debe rechazar
    - Prueba: caracteres no numéricos - debe rechazar
    - Prueba: campo vacío - debe rechazar (obligatorio)
    - _Requisitos: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7_

  - [ ]* 5.2 Pruebas de validación de Razón Social
    - Prueba: campo vacío - debe rechazar (obligatorio)
    - Prueba: menos de 2 caracteres - debe rechazar
    - Prueba: 2-120 caracteres - debe aceptar
    - Prueba: más de 120 caracteres - debe rechazar
    - _Requisitos: 6.1, 6.2, 6.3, 6.4_

  - [ ]* 5.3 Pruebas de validación de Teléfono
    - Prueba: campo vacío - debe aceptar (opcional)
    - Prueba: solo números - debe aceptar
    - Prueba: con espacios, guiones, paréntesis - debe aceptar
    - Prueba: con prefijo internacional (+) - debe aceptar
    - Prueba: menos de 6 caracteres - debe rechazar
    - Prueba: más de 20 caracteres - debe rechazar
    - Prueba: caracteres especiales no permitidos - debe rechazar
    - _Requisitos: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7_

  - [ ]* 5.4 Pruebas de validación de Dirección
    - Prueba: campo vacío - debe aceptar (opcional)
    - Prueba: hasta 160 caracteres - debe aceptar
    - Prueba: más de 160 caracteres - debe rechazar
    - _Requisitos: 7.1, 7.2, 7.3_

- [ ] 6. Pruebas de Integración
  - [ ]* 6.1 Flujo completo: crear nuevo proveedor
    - Abrir modal nuevo
    - Llenar formulario con datos válidos
    - Hacer clic en Guardar
    - Verificar que modal se cierra
    - Verificar que proveedor aparece en lista
    - Verificar que datos se persisten en BD
    - _Requisitos: 1.1, 1.2, 1.3, 1.4, 2.1, 6.1, 7.1_

  - [ ]* 6.2 Flujo completo: editar proveedor existente
    - Abrir modal de edición
    - Verificar que RUC está deshabilitado
    - Cambiar datos (excepto RUC)
    - Hacer clic en Guardar
    - Verificar que modal se cierra
    - Verificar que cambios se reflejan en lista
    - Verificar que cambios se persisten en BD
    - _Requisitos: 1.7, 1.8, 2.8_

  - [ ]* 6.3 Flujo de error: RUC duplicado
    - Crear proveedor con RUC "12345678"
    - Intentar crear otro proveedor con el mismo RUC
    - Verificar que se muestra mensaje de error
    - Verificar que modal permanece abierto
    - Verificar que datos no se guardan
    - _Requisitos: 4.1, 1.5, 1.6_

  - [ ]* 6.4 Flujo de error: validación de campos
    - Intentar guardar sin llenar RUC/DNI
    - Verificar que se muestra error de validación
    - Verificar que modal permanece abierto
    - Llenar RUC/DNI con formato inválido
    - Verificar que se muestra error de validación
    - _Requisitos: 2.3, 2.7, 1.5_

- [ ] 7. Pruebas Manuales de Interfaz
  - [ ]* 7.1 Verificar mensajes de error se muestran correctamente
    - Abrir modal nuevo
    - Intentar guardar sin datos
    - Verificar que se muestran errores en cada campo
    - Verificar que los mensajes son claros y específicos
    - _Requisitos: 1.6, 2.3, 6.1, 7.1_

  - [ ]* 7.2 Verificar que modal se cierra después de guardar exitoso
    - Abrir modal nuevo
    - Llenar formulario con datos válidos
    - Hacer clic en Guardar
    - Verificar que modal se cierra automáticamente
    - Verificar que se muestra mensaje de confirmación
    - _Requisitos: 1.2, 1.3_

  - [ ]* 7.3 Verificar que modal permanece abierto si hay error
    - Abrir modal nuevo
    - Llenar formulario con datos válidos
    - Crear un proveedor con el mismo RUC (para simular error)
    - Intentar guardar
    - Verificar que modal permanece abierto
    - Verificar que se muestra mensaje de error
    - _Requisitos: 1.5, 1.6_

- [ ] 8. Checkpoint - Verificar todas las pruebas pasan
  - Ejecutar todas las pruebas unitarias
  - Ejecutar todas las pruebas de integración
  - Ejecutar pruebas manuales
  - Verificar que no hay errores en logs
  - Verificar que la funcionalidad es estable
  - _Requisitos: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7, 2.8, 4.1, 4.2, 4.3, 4.4, 4.5, 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 6.1, 6.2, 6.3, 6.4, 7.1, 7.2, 7.3_

## Notas

- Las tareas marcadas con `*` son opcionales y pueden saltarse para un MVP más rápido
- Cada tarea referencia los requisitos específicos que valida
- Las pruebas son críticas para asegurar que los problemas se resuelven correctamente
- Se recomienda ejecutar las pruebas en orden, ya que algunas dependen de otras
- Los cambios en directorio.xhtml deben validarse en un navegador para asegurar que los validadores funcionan correctamente
