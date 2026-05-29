# Diseño: Corrección de Validación y Guardado en Módulo de Proveedores

## Descripción General

Este documento describe la solución arquitectónica para corregir los problemas de validación y guardado en el módulo de Proveedores de VentasBasico. La solución aborda tres áreas principales:

1. **Corrección del flujo de guardado**: Asegurar que el modal se cierre correctamente después de guardar
2. **Validación correcta de RUC/DNI**: Implementar validadores JSF con escapes XML correctos
3. **Arquitectura extensible de validación**: Preparar la base para validación por pestaña

## Arquitectura

### Componentes Principales

```
┌─────────────────────────────────────────────────────────────┐
│                    directorio.xhtml (Vista)                 │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  Modal Proveedor                                     │   │
│  │  ┌────────────────────────────────────────────────┐  │   │
│  │  │ Pestaña: Datos Básicos (actual)                │  │   │
│  │  │ - RUC/DNI (validador regex)                    │  │   │
│  │  │ - Razón Social (validador length)              │  │   │
│  │  │ - Teléfono (validador regex flexible)          │  │   │
│  │  │ - Dirección (validador length)                 │  │   │
│  │  └────────────────────────────────────────────────┘  │   │
│  │  [Guardar] [Cancelar]                               │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
         │
         │ (postback con process="@form")
         ▼
┌─────────────────────────────────────────────────────────────┐
│              ProveedorBean (Controlador JSF)                │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ guardar()                                            │   │
│  │ - Valida estado (modoEdicion vs nuevo)              │   │
│  │ - Llama a ProveedorService                          │   │
│  │ - Maneja excepciones específicas                    │   │
│  │ - Cierra modal solo si éxito                        │   │
│  │ - Recarga lista                                     │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
         │
         │ (inyección de dependencia)
         ▼
┌─────────────────────────────────────────────────────────────┐
│            ProveedorService (Lógica de Negocio)             │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ crear(ruc, razonSocial, telefono, direccion)        │   │
│  │ actualizar(proveedor)                               │   │
│  │ - Valida duplicidad de RUC                          │   │
│  │ - Lanza excepciones específicas                     │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
         │
         │ (acceso a datos)
         ▼
┌─────────────────────────────────────────────────────────────┐
│              ProveedorDAO (Persistencia)                    │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ save(proveedor)                                      │   │
│  │ update(proveedor)                                    │   │
│  │ findByRuc(ruc)                                       │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### Flujo de Guardado Corregido

```
Usuario completa formulario
         │
         ▼
Usuario hace clic en "Guardar"
         │
         ▼
JSF valida campos (client-side + server-side)
         │
    ┌────┴────┐
    │          │
   NO         SÍ (válido)
    │          │
    ▼          ▼
Mostrar    ProveedorBean.guardar()
errores        │
    │          ├─ Determina si crear o actualizar
    │          │
    │          ├─ Llama a ProveedorService
    │          │
    │          ├─ Captura excepciones específicas
    │          │
    │      ┌───┴────┐
    │      │         │
    │     OK      ERROR
    │      │         │
    │      ▼         ▼
    │   Cierra   Muestra error
    │   modal    Modal abierto
    │      │         │
    │      ▼         ▼
    └─────┴─────────┘
         │
         ▼
    Recarga lista
```

## Componentes y Interfaces

### 1. Vista (directorio.xhtml)

**Cambios principales:**

- **Validadores JSF correctamente escapados**: Los patrones regex deben usar `[0-9]` en lugar de `\d` para evitar conflictos con escapes XML
- **Atributo `process="@form"`**: Asegura que todos los campos se validen antes de ejecutar la acción
- **Atributo `update`**: Especifica qué componentes se actualizan después de la acción
- **Mensajes de error por campo**: Cada campo tiene su propio `h:message` para mostrar errores específicos

**Validadores:**

```xml
<!-- RUC/DNI: 8 o 11 dígitos -->
<f:validateRegex pattern="^([0-9]{8}|[0-9]{11})$"
                 message="RUC/DNI inválido: debe tener 8 (DNI) o 11 (RUC) dígitos."/>

<!-- Teléfono: 6-20 caracteres, números, espacios, +, -, () -->
<f:validateRegex pattern="^([0-9\s()+-]{6,20})?$"
                 message="Teléfono inválido: 6-20 caracteres permitidos."/>

<!-- Razón Social: 2-120 caracteres -->
<f:validateLength minimum="2" maximum="120"
                  message="Razón social: 2-120 caracteres."/>

<!-- Dirección: máximo 160 caracteres -->
<f:validateLength maximum="160"
                  message="Dirección: máximo 160 caracteres."/>
```

### 2. Controlador (ProveedorBean.java)

**Cambios principales:**

- **Método `guardar()` mejorado**: 
  - Captura excepciones específicas (duplicidad, validación, etc.)
  - Cierra modal solo si el guardado es exitoso
  - Muestra mensajes descriptivos
  - Recarga la lista

- **Manejo de excepciones**:
  ```java
  try {
      // Lógica de guardado
      cerrarModal();  // Solo si éxito
      cargarLista();
  } catch (ConstraintViolationException e) {
      // RUC duplicado
      addMessage("RUC/DNI ya existe");
  } catch (EntityExistsException e) {
      // Entidad duplicada
      addMessage("Proveedor ya existe");
  } catch (Exception e) {
      // Error genérico
      addMessage("Error al guardar: " + e.getMessage());
  }
  ```

- **Validación de estado**:
  ```java
  boolean actualizar = modoEdicion || (proveedor != null && proveedor.getId() != null);
  if (actualizar) {
      proveedorService.actualizar(proveedor);
  } else {
      proveedorService.crear(...);
  }
  ```

### 3. Servicio (ProveedorService.java)

**Cambios principales:**

- **Validación de duplicidad**: Verifica que el RUC no exista antes de crear
- **Excepciones específicas**: Lanza excepciones descriptivas para cada tipo de error
- **Transacciones**: Asegura que las operaciones sean atómicas

```java
public void crear(String ruc, String razonSocial, String telefono, String direccion) {
    // Validar duplicidad
    if (proveedorDAO.findByRuc(ruc) != null) {
        throw new IllegalArgumentException("RUC/DNI ya existe en el sistema");
    }
    
    // Crear y guardar
    Proveedor p = new Proveedor(ruc, razonSocial, telefono, direccion);
    proveedorDAO.save(p);
}

public void actualizar(Proveedor proveedor) {
    // Validar que existe
    Proveedor existente = proveedorDAO.findById(proveedor.getId());
    if (existente == null) {
        throw new IllegalArgumentException("Proveedor no existe");
    }
    
    // Validar duplicidad de RUC (si cambió)
    if (!existente.getRuc().equals(proveedor.getRuc())) {
        if (proveedorDAO.findByRuc(proveedor.getRuc()) != null) {
            throw new IllegalArgumentException("RUC/DNI ya existe");
        }
    }
    
    // Actualizar
    proveedorDAO.update(proveedor);
}
```

### 4. Modelo (Proveedor.java)

**Sin cambios principales**, pero se asegura que:
- El campo `ruc` es único en la base de datos
- Los campos obligatorios están marcados como `nullable = false`
- Las longitudes de columnas coinciden con las validaciones

## Modelos de Datos

### Proveedor

```java
@Entity
@Table(name = "proveedores")
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(nullable = false, length = 20, unique = true)
    private String ruc;  // 8 o 11 dígitos
    
    @Column(name = "razon_social", nullable = false, length = 150)
    private String razonSocial;  // 2-120 caracteres
    
    @Column(length = 20)
    private String telefono;  // Opcional, 6-20 caracteres
    
    @Column(length = 255)
    private String direccion;  // Opcional, máximo 160 caracteres
    
    @Column(nullable = false)
    private Boolean activo = true;
}
```

## Estrategia de Validación Extensible

### Arquitectura para Múltiples Pestañas

Para preparar el sistema para futuras pestañas, se implementa una estructura que permite:

1. **Validadores por pestaña**: Cada pestaña puede tener sus propios validadores
2. **Validación independiente**: Solo se valida la pestaña activa
3. **Fácil extensión**: Agregar nuevas pestañas no requiere cambios en la lógica existente

**Estructura propuesta:**

```xml
<!-- Pestaña 1: Datos Básicos (actual) -->
<h:panelGroup id="tabDatosBasicos" rendered="#{proveedorBean.pestanaActiva == 'datos'}">
    <!-- Validadores para datos básicos -->
</h:panelGroup>

<!-- Pestaña 2: Contactos (futura) -->
<h:panelGroup id="tabContactos" rendered="#{proveedorBean.pestanaActiva == 'contactos'}">
    <!-- Validadores para contactos -->
</h:panelGroup>

<!-- Botón Guardar: valida solo la pestaña activa -->
<h:commandButton action="#{proveedorBean.guardar}"
                 process="@form"
                 update="..."/>
```

## Manejo de Errores

### Tipos de Errores y Mensajes

| Error | Causa | Mensaje | Acción |
|-------|-------|---------|--------|
| Validación RUC | Formato inválido | "RUC/DNI inválido: debe tener 8 (DNI) o 11 (RUC) dígitos." | Mostrar en campo |
| Validación Razón Social | Longitud inválida | "Razón social: 2-120 caracteres." | Mostrar en campo |
| Validación Teléfono | Formato inválido | "Teléfono inválido: 6-20 caracteres permitidos." | Mostrar en campo |
| Validación Dirección | Longitud inválida | "Dirección: máximo 160 caracteres." | Mostrar en campo |
| Duplicidad RUC | RUC ya existe | "RUC/DNI ya existe en el sistema." | Mostrar global + mantener modal |
| Error BD | Fallo de persistencia | "Error al guardar el proveedor. Intente nuevamente." | Mostrar global + mantener modal |
| Error genérico | Excepción no capturada | "Error inesperado. Contacte al administrador." | Mostrar global + mantener modal |

### Flujo de Manejo de Errores

```
Validación JSF (client + server)
    │
    ├─ Error de validación
    │  └─ Mostrar mensaje en campo
    │  └─ Mantener modal abierto
    │
    └─ Válido
       └─ Ejecutar guardar()
          │
          ├─ Error de duplicidad
          │  └─ Mostrar mensaje global
          │  └─ Mantener modal abierto
          │
          ├─ Error de BD
          │  └─ Mostrar mensaje global
          │  └─ Mantener modal abierto
          │  └─ Registrar en logs
          │
          └─ Éxito
             └─ Cerrar modal
             └─ Mostrar mensaje de confirmación
             └─ Recargar lista
```

## Estrategia de Pruebas

### Pruebas Unitarias

**ProveedorService:**
- Crear proveedor con datos válidos
- Crear proveedor con RUC duplicado (debe lanzar excepción)
- Actualizar proveedor existente
- Actualizar proveedor con RUC duplicado (debe lanzar excepción)
- Validar que los datos se persisten correctamente

**ProveedorBean:**
- Guardar nuevo proveedor (modo creación)
- Guardar proveedor existente (modo edición)
- Cerrar modal después de guardar exitoso
- Mantener modal abierto si hay error
- Mostrar mensajes correctos

### Pruebas de Integración

- Flujo completo: llenar formulario → guardar → verificar en BD → verificar en lista
- Validación de RUC con diferentes formatos (8 dígitos, 11 dígitos, inválidos)
- Validación de teléfono con diferentes formatos
- Manejo de errores de BD (duplicidad, conexión, etc.)

### Pruebas Manuales

- Abrir modal nuevo
- Llenar formulario con datos válidos
- Hacer clic en Guardar
- Verificar que modal se cierra
- Verificar que proveedor aparece en lista
- Editar proveedor
- Verificar que RUC está deshabilitado
- Cambiar datos y guardar
- Verificar que cambios se reflejan en lista

## Notas de Implementación

### Escapes XML en Patrones Regex

En JSF, los patrones regex en XML deben escaparse correctamente:

- ❌ `\d` → Conflicto con escapes XML
- ✅ `[0-9]` → Funciona correctamente
- ❌ `\s` → Conflicto con escapes XML
- ✅ `[ ]` o `\s` (depende del contexto)

**Ejemplo correcto:**
```xml
<f:validateRegex pattern="^([0-9]{8}|[0-9]{11})$"
                 message="RUC/DNI inválido."/>
```

### Atributos JSF Importantes

- `process="@form"` → Procesa todos los campos del formulario
- `update="..."` → Especifica qué componentes se actualizan
- `immediate="true"` → Ejecuta sin validar (para Cancelar)
- `rendered="..."` → Controla si el componente se renderiza
- `readonly="..."` → Deshabilita edición (para RUC en modo edición)

### Transacciones

Todas las operaciones de guardado deben ser transaccionales:

```java
@Transactional
public void crear(...) { ... }

@Transactional
public void actualizar(...) { ... }
```

## Decisiones de Diseño

1. **Validación dual (client + server)**: Mejora UX (feedback inmediato) y seguridad (validación en servidor)
2. **Excepciones específicas**: Permite manejar diferentes tipos de errores de forma diferenciada
3. **Modal permanece abierto en error**: Permite al usuario corregir datos sin perder el contexto
4. **Arquitectura extensible**: Preparada para múltiples pestañas sin cambios mayores
5. **Mensajes descriptivos**: Ayudan al usuario a entender qué salió mal

## Riesgos y Mitigaciones

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|-------------|--------|-----------|
| Validación regex no funciona | Media | Alto | Pruebas exhaustivas con diferentes formatos |
| Modal no se cierra | Media | Alto | Verificar lógica de cerrarModal() |
| Datos se guardan pero modal no cierra | Media | Alto | Separar lógica de guardado y cierre |
| RUC duplicado no se detecta | Baja | Alto | Validación en BD + índice único |
| Mensajes de error no se muestran | Baja | Medio | Verificar update de h:messages |

