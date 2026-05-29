# Preguntas Frecuentes (FAQ)

## Sobre los Problemas

### P: ¿Por qué el modal no se cierra después de guardar?

**R**: El método `guardar()` ejecuta `cerrarModal()` dentro del bloque `try`, pero también ejecuta `cargarLista()` después. Si `cargarLista()` lanza una excepción, el modal no se cierra. La solución es mover `cerrarModal()` después de `cargarLista()` para que solo se ejecute si ambas operaciones son exitosas.

### P: ¿Por qué la validación de RUC/DNI no funciona?

**R**: El patrón regex está correctamente escrito (`^([0-9]{8}|[0-9]{11})$`), pero el validador JSF `f:validateRegex` requiere que los caracteres especiales se escapen correctamente en XML. El patrón ya está correcto en el código actual, así que la validación debería funcionar. Si no funciona, verificar que:
- El campo tiene `required="true"`
- El validador tiene el patrón correcto
- El mensaje de error se muestra en `h:message`

### P: ¿Qué es una "pestaña" en este contexto?

**R**: Una pestaña es una sección dentro del modal. Actualmente solo hay una pestaña ("Datos Básicos"), pero la arquitectura debe permitir agregar más pestañas en el futuro (ej: "Contactos", "Documentos", etc.). Cada pestaña tendría sus propios campos y validadores.

## Sobre la Solución

### P: ¿Necesito cambiar la estructura de la base de datos?

**R**: No. Los cambios son solo en código (Java y XHTML). La estructura de la BD permanece igual. El campo `ruc` ya tiene `unique = true`, así que la BD ya previene duplicidad.

### P: ¿Qué excepciones debo capturar?

**R**: Capturar estas excepciones en orden:
1. `IllegalArgumentException` - Errores de validación de negocio (ej: RUC duplicado)
2. `DataIntegrityViolationException` - Errores de integridad de BD
3. `Exception` - Errores genéricos

### P: ¿Debo agregar `@Transactional` a los métodos?

**R**: Sí. Agregar `@Transactional` a `crear()` y `actualizar()` en ProveedorService asegura que las operaciones sean atómicas (todo o nada).

### P: ¿Qué pasa si el usuario intenta guardar con datos incompletos?

**R**: JSF valida los campos antes de ejecutar la acción. Si hay errores de validación, se muestran en los campos y la acción no se ejecuta. El modal permanece abierto.

## Sobre la Implementación

### P: ¿En qué orden debo implementar los cambios?

**R**: Recomendado:
1. Corregir ProveedorBean.guardar()
2. Verificar validadores en directorio.xhtml
3. Agregar validación de duplicidad en ProveedorService
4. Escribir y ejecutar pruebas

### P: ¿Puedo implementar solo algunos cambios?

**R**: No recomendado. Los cambios son interdependientes:
- Si solo corriges ProveedorBean, la validación de duplicidad no funcionará
- Si solo agregas validación en ProveedorService, el modal podría no cerrarse correctamente

### P: ¿Cuánto tiempo toma implementar esto?

**R**: Aproximadamente 1-1.5 horas:
- 30-45 minutos: Implementación
- 30-60 minutos: Pruebas

### P: ¿Necesito hacer cambios en otros archivos?

**R**: Posiblemente necesites verificar:
- `ProveedorDAO.java` - Asegurar que `findByRuc()` existe
- `Proveedor.java` - Verificar que `ruc` tiene `unique = true`

## Sobre las Pruebas

### P: ¿Qué pruebas son obligatorias?

**R**: Mínimo:
1. Crear proveedor con datos válidos
2. Crear proveedor con RUC duplicado
3. Validar RUC con formato inválido
4. Editar proveedor existente

### P: ¿Cómo pruebo que el modal se cierra?

**R**: 
1. Abrir modal
2. Llenar formulario con datos válidos
3. Hacer clic en Guardar
4. Verificar que modal desaparece
5. Verificar que proveedor aparece en lista

### P: ¿Cómo pruebo que el modal permanece abierto si hay error?

**R**:
1. Crear un proveedor con RUC "12345678"
2. Abrir modal nuevo
3. Llenar con el mismo RUC "12345678"
4. Hacer clic en Guardar
5. Verificar que modal permanece abierto
6. Verificar que se muestra mensaje de error

### P: ¿Necesito pruebas automatizadas?

**R**: Recomendado, pero no obligatorio. Las pruebas manuales son suficientes para validar que los cambios funcionan. Las pruebas automatizadas ayudan a prevenir regresiones en el futuro.

## Sobre los Validadores

### P: ¿Qué significa el patrón `^([0-9]{8}|[0-9]{11})$`?

**R**: 
- `^` - Inicio de la cadena
- `([0-9]{8}|[0-9]{11})` - 8 dígitos O 11 dígitos
- `$` - Fin de la cadena

Ejemplos válidos: `12345678`, `20123456789`
Ejemplos inválidos: `1234567`, `123456789`, `1234567a`

### P: ¿Qué significa el patrón `^([0-9\s()+-]{6,20})?$`?

**R**:
- `^` - Inicio de la cadena
- `([0-9\s()+-]{6,20})?` - 6-20 caracteres de: números, espacios, paréntesis, guiones, signo más (opcional)
- `$` - Fin de la cadena

Ejemplos válidos: `987654321`, `(987) 654-321`, `+51 987 654 321`, (vacío)
Ejemplos inválidos: `12345`, `987654321@`, `123456789012345678901`

### P: ¿Por qué el teléfono es opcional?

**R**: Porque no todos los proveedores tienen teléfono registrado. El campo es opcional para permitir flexibilidad.

### P: ¿Puedo cambiar los patrones regex?

**R**: Sí, pero asegúrate de que:
1. Los patrones sean válidos
2. Los mensajes de error sean claros
3. Las pruebas se actualicen
4. El equipo esté de acuerdo

## Sobre los Mensajes de Error

### P: ¿Qué mensajes de error debo mostrar?

**R**: 
- RUC duplicado: "RUC/DNI ya existe en el sistema."
- RUC inválido: "RUC/DNI inválido: debe tener 8 (DNI) o 11 (RUC) dígitos."
- Razón Social vacía: "La razón social es obligatoria."
- Razón Social corta: "Razón social: 2-120 caracteres."
- Teléfono inválido: "Teléfono inválido: 6-20 caracteres permitidos."
- Dirección larga: "Dirección: máximo 160 caracteres."
- Error genérico: "Error al guardar el proveedor. Intente nuevamente."

### P: ¿Debo mostrar mensajes técnicos al usuario?

**R**: No. Mostrar mensajes descriptivos y amigables. Los mensajes técnicos deben registrarse en logs para auditoría.

## Sobre la Extensibilidad

### P: ¿Cómo agrego una nueva pestaña en el futuro?

**R**: 
1. Agregar nuevo `h:panelGroup` con `rendered="#{proveedorBean.pestanaActiva == 'nueva'}"`
2. Agregar validadores para los campos de la nueva pestaña
3. Agregar botones para cambiar entre pestañas
4. Actualizar lógica en ProveedorBean si es necesario

### P: ¿Necesito cambiar el método guardar() para agregar una nueva pestaña?

**R**: No. El método `guardar()` permanece igual. Solo necesitas agregar los validadores en la vista XHTML.

## Sobre el Rollback

### P: ¿Qué pasa si algo sale mal?

**R**: Puedes revertir los cambios con:
```bash
git checkout -- src/main/java/com/pe/senati/ventasbasico/controller/ProveedorBean.java
git checkout -- src/main/java/com/pe/senati/ventasbasico/service/ProveedorService.java
git checkout -- src/main/webapp/views/proveedores/directorio.xhtml
```

### P: ¿Perderé datos si revierto los cambios?

**R**: No. Los cambios son solo en código, no en datos. Los proveedores guardados permanecerán en la BD.

## Sobre el Soporte

### P: ¿A quién contacto si tengo problemas?

**R**: Contactar con:
- Arquitecto del proyecto - Para preguntas de diseño
- Líder técnico - Para problemas de implementación
- DBA - Para problemas de BD

### P: ¿Dónde encuentro más información?

**R**: Consultar estos documentos:
- `requirements.md` - Requisitos detallados
- `design.md` - Diseño arquitectónico
- `tasks.md` - Plan de implementación
- `IMPLEMENTACION.md` - Ejemplos de código
- `CAMBIOS_RESUMIDOS.md` - Resumen de cambios

### P: ¿Puedo hacer cambios adicionales?

**R**: Sí, pero:
1. Consultar con el equipo primero
2. Actualizar la documentación
3. Escribir pruebas para los cambios
4. Validar que no rompen funcionalidad existente

## Sobre la Documentación

### P: ¿Necesito actualizar la documentación después de implementar?

**R**: Sí. Actualizar:
- Documentación de usuario (si aplica)
- Documentación técnica (si aplica)
- Comentarios en el código
- Changelog del proyecto

### P: ¿Dónde documento los cambios?

**R**: En el archivo `CHANGELOG.md` o similar del proyecto. Ejemplo:
```
## [1.0.1] - 2024-01-15
### Fixed
- Corrección de validación y guardado en módulo de Proveedores
  - Modal ahora se cierra correctamente después de guardar
  - Validación de RUC/DNI funciona correctamente
  - Arquitectura preparada para múltiples pestañas
```

