# Cambios Resumidos: Corrección de Validación y Guardado

## Vista Rápida de Cambios

### 1. ProveedorBean.java - Método guardar()

**Línea**: ~95

**Cambio**: Mover `cerrarModal()` dentro del bloque try, después de `cargarLista()`

```diff
  public void guardar() {
      FacesContext fc = FacesContext.getCurrentInstance();
      try {
          // ... lógica de guardado ...
          
-         cerrarModal();
-         cargarLista();
+         cargarLista();
+         cerrarModal();  // ✅ Ahora solo se ejecuta si éxito
          
-     } catch (Exception e) {
+     } catch (IllegalArgumentException e) {
+         fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
+                 e.getMessage(), null));
+     } catch (DataIntegrityViolationException e) {
+         fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
+                 "El RUC/DNI ya existe en el sistema.", null));
+     } catch (Exception e) {
          fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
-                 e.getMessage(), null));
+                 "Error al guardar el proveedor. Intente nuevamente.", null));
      }
  }
```

### 2. directorio.xhtml - Campo RUC/DNI

**Línea**: ~150

**Cambio**: El patrón regex ya está correcto, solo verificar que está presente

```xml
<h:inputText id="modRuc" value="#{proveedorBean.proveedor.ruc}"
             styleClass="input"
             readonly="#{proveedorBean.modoEdicion}"
             pt:placeholder="Ej: 20123456789"
             pt:inputmode="numeric"
             required="true"
             requiredMessage="El RUC/DNI es obligatorio.">
    <f:validateRegex pattern="^([0-9]{8}|[0-9]{11})$"
                     message="RUC/DNI inválido: debe tener 8 (DNI) o 11 (RUC) dígitos, solo números."/>
</h:inputText>
<h:message for="modRuc" styleClass="field-msg field-msg--err"/>
```

### 3. directorio.xhtml - Campo Teléfono

**Línea**: ~170

**Cambio**: Verificar que el patrón regex es flexible

```xml
<h:inputText id="modTel" value="#{proveedorBean.proveedor.telefono}"
             styleClass="input"
             pt:placeholder="Ej: 987654321"
             pt:inputmode="numeric">
    <f:validateRegex pattern="^([0-9\s()+-]{6,20})?$"
                     message="Teléfono inválido: 6-20 caracteres permitidos. Permitidos: números, espacios, +, - y paréntesis."/>
</h:inputText>
<h:message for="modTel" styleClass="field-msg field-msg--err"/>
```

### 4. directorio.xhtml - Botón Guardar

**Línea**: ~190

**Cambio**: Verificar que tiene `process="@form"`

```xml
<h:commandButton value="#{proveedorBean.modoEdicion ? 'Actualizar' : 'Guardar'}"
                 action="#{proveedorBean.guardar}"
                 styleClass="btn-primary"
                 process="@form"
                 update="tablaProveedores modalProveedorCapa msgsGlobal"/>
```

### 5. ProveedorService.java - Método crear()

**Línea**: ~50

**Cambio**: Agregar validación de duplicidad

```diff
+ @Transactional
  public void crear(String ruc, String razonSocial, String telefono, String direccion) {
+     // Validar duplicidad
+     Proveedor existente = proveedorDAO.findByRuc(ruc);
+     if (existente != null) {
+         throw new IllegalArgumentException("RUC/DNI ya existe en el sistema.");
+     }
+     
      Proveedor p = new Proveedor(ruc, razonSocial, telefono, direccion);
      proveedorDAO.save(p);
  }
```

### 6. ProveedorService.java - Método actualizar()

**Línea**: ~60

**Cambio**: Agregar validación de duplicidad

```diff
+ @Transactional
  public void actualizar(Proveedor proveedor) {
+     // Validar que existe
+     Proveedor existente = proveedorDAO.findById(proveedor.getId());
+     if (existente == null) {
+         throw new IllegalArgumentException("Proveedor no existe.");
+     }
+     
+     // Validar duplicidad de RUC (si cambió)
+     if (!existente.getRuc().equals(proveedor.getRuc())) {
+         Proveedor conRucDuplicado = proveedorDAO.findByRuc(proveedor.getRuc());
+         if (conRucDuplicado != null) {
+             throw new IllegalArgumentException("RUC/DNI ya existe en el sistema.");
+         }
+     }
+     
      proveedorDAO.update(proveedor);
  }
```

### 7. ProveedorDAO.java - Método findByRuc()

**Línea**: ~100

**Cambio**: Verificar que existe (si no, agregarlo)

```java
public Proveedor findByRuc(String ruc) {
    try {
        return em.createQuery(
                "SELECT p FROM Proveedor p WHERE p.ruc = :ruc",
                Proveedor.class)
            .setParameter("ruc", ruc)
            .getSingleResult();
    } catch (NoResultException e) {
        return null;
    }
}
```

## Resumen de Cambios por Archivo

| Archivo | Cambios | Líneas | Complejidad |
|---------|---------|--------|------------|
| ProveedorBean.java | Mover cerrarModal(), agregar excepciones específicas | 95-110 | Media |
| directorio.xhtml | Verificar validadores (sin cambios si ya están) | 150-190 | Baja |
| ProveedorService.java | Agregar validación de duplicidad en crear() y actualizar() | 50-75 | Media |
| ProveedorDAO.java | Verificar que findByRuc() existe | 100 | Baja |

## Checklist de Cambios

### ProveedorBean.java
- [ ] Mover `cerrarModal()` después de `cargarLista()`
- [ ] Agregar captura de `IllegalArgumentException`
- [ ] Agregar captura de `DataIntegrityViolationException`
- [ ] Mejorar mensaje de error genérico
- [ ] Agregar `@Transactional` si no existe

### directorio.xhtml
- [ ] Verificar que RUC tiene `readonly="#{proveedorBean.modoEdicion}"`
- [ ] Verificar que RUC tiene patrón `^([0-9]{8}|[0-9]{11})$`
- [ ] Verificar que Teléfono tiene patrón `^([0-9\s()+-]{6,20})?$`
- [ ] Verificar que botón Guardar tiene `process="@form"`
- [ ] Verificar que botón Guardar tiene `update="tablaProveedores modalProveedorCapa msgsGlobal"`

### ProveedorService.java
- [ ] Agregar validación de duplicidad en `crear()`
- [ ] Agregar validación de duplicidad en `actualizar()`
- [ ] Agregar `@Transactional` a ambos métodos
- [ ] Lanzar `IllegalArgumentException` con mensajes descriptivos

### ProveedorDAO.java
- [ ] Verificar que `findByRuc()` existe
- [ ] Si no existe, agregarlo

## Impacto de Cambios

### Cambios Mínimos (Bajo Riesgo)
- Verificar validadores en directorio.xhtml
- Agregar `@Transactional` a métodos

### Cambios Moderados (Riesgo Medio)
- Mover `cerrarModal()` en ProveedorBean
- Agregar excepciones específicas

### Cambios Importantes (Riesgo Medio-Alto)
- Agregar validación de duplicidad en ProveedorService
- Cambiar flujo de guardado

## Pruebas Críticas

Después de implementar los cambios, ejecutar estas pruebas:

1. **Crear proveedor con datos válidos**
   - Modal debe cerrarse
   - Proveedor debe aparecer en lista
   - Mensaje de confirmación debe mostrarse

2. **Crear proveedor con RUC duplicado**
   - Modal debe permanecer abierto
   - Mensaje de error debe mostrarse
   - Datos no deben guardarse

3. **Validar RUC con formato inválido**
   - Error de validación debe mostrarse
   - Modal debe permanecer abierto

4. **Editar proveedor**
   - RUC debe estar deshabilitado
   - Cambios deben guardarse
   - Modal debe cerrarse

## Rollback (Si es Necesario)

Si algo sale mal, revertir cambios:

```bash
git checkout -- src/main/java/com/pe/senati/ventasbasico/controller/ProveedorBean.java
git checkout -- src/main/java/com/pe/senati/ventasbasico/service/ProveedorService.java
git checkout -- src/main/webapp/views/proveedores/directorio.xhtml
```

## Tiempo Estimado

- **Implementación**: 30-45 minutos
- **Pruebas**: 30-60 minutos
- **Total**: 1-1.5 horas

## Notas Importantes

1. **No cambiar la estructura de la BD**: Los cambios son solo en código
2. **Mantener compatibilidad**: Los cambios no rompen funcionalidad existente
3. **Validar en desarrollo**: Probar en ambiente local antes de producción
4. **Documentar cambios**: Actualizar documentación si es necesario
5. **Comunicar al equipo**: Informar sobre los cambios realizados

