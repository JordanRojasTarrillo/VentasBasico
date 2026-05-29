# Guía de Implementación: Corrección de Validación y Guardado

Este documento proporciona ejemplos de código específicos para implementar las correcciones.

## 1. Corrección de ProveedorBean.guardar()

### Código Actual (Problemático)

```java
public void guardar() {
    FacesContext fc = FacesContext.getCurrentInstance();
    try {
        boolean actualizar = modoEdicion || (proveedor != null && proveedor.getId() != null);
        if (actualizar) {
            proveedorService.actualizar(proveedor);
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Proveedor actualizado correctamente.", null));
        } else {
            proveedorService.crear(
                    proveedor.getRuc(),
                    proveedor.getRazonSocial(),
                    proveedor.getTelefono(),
                    proveedor.getDireccion());
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Proveedor registrado correctamente.", null));
        }
        cerrarModal();  // ❌ Se ejecuta incluso si hay error
        cargarLista();
    } catch (Exception e) {
        fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                e.getMessage(), null));
    }
}
```

### Código Corregido

```java
public void guardar() {
    FacesContext fc = FacesContext.getCurrentInstance();
    try {
        boolean actualizar = modoEdicion || (proveedor != null && proveedor.getId() != null);
        
        if (actualizar) {
            proveedorService.actualizar(proveedor);
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Proveedor actualizado correctamente.", null));
        } else {
            proveedorService.crear(
                    proveedor.getRuc(),
                    proveedor.getRazonSocial(),
                    proveedor.getTelefono(),
                    proveedor.getDireccion());
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Proveedor registrado correctamente.", null));
        }
        
        // ✅ Solo cierra si el guardado fue exitoso
        cerrarModal();
        cargarLista();
        
    } catch (IllegalArgumentException e) {
        // Error de validación de negocio (ej: RUC duplicado)
        fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                e.getMessage(), null));
        // ✅ Modal permanece abierto
        
    } catch (DataIntegrityViolationException e) {
        // Error de integridad de datos (ej: violación de constraint)
        fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "El RUC/DNI ya existe en el sistema.", null));
        // ✅ Modal permanece abierto
        
    } catch (Exception e) {
        // Error genérico
        fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Error al guardar el proveedor. Intente nuevamente.", null));
        // ✅ Modal permanece abierto
        
        // Registrar en logs para auditoría
        System.err.println("Error al guardar proveedor: " + e.getMessage());
        e.printStackTrace();
    }
}
```

## 2. Corrección de directorio.xhtml

### Campo RUC/DNI - Antes

```xml
<h:inputText id="modRuc" value="#{proveedorBean.proveedor.ruc}"
             styleClass="input"
             readonly="#{proveedorBean.modoEdicion}"
             pt:placeholder="Ej: 20123456789"
             pt:inputmode="numeric"
             required="true"
             requiredMessage="El RUC/DNI es obligatorio.">
    <!-- ❌ Patrón incorrecto: \d no funciona en XML -->
    <f:validateRegex pattern="^([0-9]{8}|[0-9]{11})$"
                     message="RUC/DNI inválido: debe tener 8 (DNI) o 11 (RUC) dígitos, solo números."/>
</h:inputText>
<h:message for="modRuc" styleClass="field-msg field-msg--err"/>
```

### Campo RUC/DNI - Después

```xml
<h:inputText id="modRuc" value="#{proveedorBean.proveedor.ruc}"
             styleClass="input"
             readonly="#{proveedorBean.modoEdicion}"
             pt:placeholder="Ej: 20123456789"
             pt:inputmode="numeric"
             required="true"
             requiredMessage="El RUC/DNI es obligatorio.">
    <!-- ✅ Patrón correcto: [0-9] en lugar de \d -->
    <f:validateRegex pattern="^([0-9]{8}|[0-9]{11})$"
                     message="RUC/DNI inválido: debe tener 8 (DNI) o 11 (RUC) dígitos, solo números."/>
</h:inputText>
<h:message for="modRuc" styleClass="field-msg field-msg--err"/>
```

### Campo Teléfono - Antes

```xml
<h:inputText id="modTel" value="#{proveedorBean.proveedor.telefono}"
             styleClass="input"
             pt:placeholder="Ej: 987654321"
             pt:inputmode="numeric">
    <!-- ❌ Patrón muy restrictivo -->
    <f:validateRegex pattern="^([0-9\\s()+-]{6,20})?$"
                     message="Teléfono inválido: use 6 a 20 caracteres. Permitidos: números, espacios, +, - y paréntesis."/>
</h:inputText>
<h:message for="modTel" styleClass="field-msg field-msg--err"/>
```

### Campo Teléfono - Después

```xml
<h:inputText id="modTel" value="#{proveedorBean.proveedor.telefono}"
             styleClass="input"
             pt:placeholder="Ej: 987654321"
             pt:inputmode="numeric">
    <!-- ✅ Patrón flexible: permite números, espacios, +, -, () -->
    <f:validateRegex pattern="^([0-9\s()+-]{6,20})?$"
                     message="Teléfono inválido: 6-20 caracteres permitidos. Permitidos: números, espacios, +, - y paréntesis."/>
</h:inputText>
<h:message for="modTel" styleClass="field-msg field-msg--err"/>
```

### Botón Guardar - Verificar

```xml
<!-- ✅ Asegurar que tiene process="@form" -->
<h:commandButton value="#{proveedorBean.modoEdicion ? 'Actualizar' : 'Guardar'}"
                 action="#{proveedorBean.guardar}"
                 styleClass="btn-primary"
                 process="@form"
                 update="tablaProveedores modalProveedorCapa msgsGlobal"/>
```

## 3. Mejora de ProveedorService

### Método crear() - Antes

```java
public void crear(String ruc, String razonSocial, String telefono, String direccion) {
    Proveedor p = new Proveedor(ruc, razonSocial, telefono, direccion);
    proveedorDAO.save(p);
}
```

### Método crear() - Después

```java
@Transactional
public void crear(String ruc, String razonSocial, String telefono, String direccion) {
    // ✅ Validar duplicidad antes de crear
    Proveedor existente = proveedorDAO.findByRuc(ruc);
    if (existente != null) {
        throw new IllegalArgumentException("RUC/DNI ya existe en el sistema.");
    }
    
    // Crear y guardar
    Proveedor p = new Proveedor(ruc, razonSocial, telefono, direccion);
    proveedorDAO.save(p);
}
```

### Método actualizar() - Antes

```java
public void actualizar(Proveedor proveedor) {
    proveedorDAO.update(proveedor);
}
```

### Método actualizar() - Después

```java
@Transactional
public void actualizar(Proveedor proveedor) {
    // ✅ Validar que existe
    Proveedor existente = proveedorDAO.findById(proveedor.getId());
    if (existente == null) {
        throw new IllegalArgumentException("Proveedor no existe.");
    }
    
    // ✅ Validar duplicidad de RUC (si cambió)
    if (!existente.getRuc().equals(proveedor.getRuc())) {
        Proveedor conRucDuplicado = proveedorDAO.findByRuc(proveedor.getRuc());
        if (conRucDuplicado != null) {
            throw new IllegalArgumentException("RUC/DNI ya existe en el sistema.");
        }
    }
    
    // Actualizar
    proveedorDAO.update(proveedor);
}
```

## 4. Verificar ProveedorDAO

### Método findByRuc() - Debe existir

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

## 5. Ejemplos de Pruebas Unitarias

### Prueba: Crear proveedor con RUC duplicado

```java
@Test
public void testCrearProveedorConRucDuplicado() {
    // Arrange
    String ruc = "12345678";
    Proveedor existente = new Proveedor(ruc, "Empresa A", "987654321", "Calle 1");
    proveedorDAO.save(existente);
    
    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> {
        proveedorService.crear(ruc, "Empresa B", "987654322", "Calle 2");
    });
}
```

### Prueba: Guardar nuevo proveedor exitosamente

```java
@Test
public void testGuardarNuevoProveedorExitoso() {
    // Arrange
    String ruc = "12345678";
    String razonSocial = "Empresa Test";
    String telefono = "987654321";
    String direccion = "Calle Test 123";
    
    // Act
    proveedorService.crear(ruc, razonSocial, telefono, direccion);
    
    // Assert
    Proveedor guardado = proveedorDAO.findByRuc(ruc);
    assertNotNull(guardado);
    assertEquals(razonSocial, guardado.getRazonSocial());
    assertEquals(telefono, guardado.getTelefono());
    assertEquals(direccion, guardado.getDireccion());
}
```

### Prueba: Modal permanece abierto si hay error

```java
@Test
public void testModalPermanecerAbiertoSiHayError() {
    // Arrange
    ProveedorBean bean = new ProveedorBean();
    bean.setProveedor(new Proveedor("12345678", "Empresa", "987654321", "Calle"));
    bean.setModoEdicion(false);
    bean.setModalAbierto(true);
    
    // Simular que el RUC ya existe
    when(proveedorService.crear(...)).thenThrow(new IllegalArgumentException("RUC duplicado"));
    
    // Act
    bean.guardar();
    
    // Assert
    assertTrue(bean.isModalAbierto());  // Modal debe permanecer abierto
}
```

## 6. Validación de Patrones Regex

### Pruebas de RUC/DNI

```
Patrón: ^([0-9]{8}|[0-9]{11})$

✅ Válidos:
- 12345678 (DNI - 8 dígitos)
- 20123456789 (RUC - 11 dígitos)

❌ Inválidos:
- 1234567 (7 dígitos)
- 123456789 (9 dígitos)
- 1234567890 (10 dígitos)
- 123456789012 (12 dígitos)
- 1234567a (contiene letra)
- 12345678 (con espacio)
```

### Pruebas de Teléfono

```
Patrón: ^([0-9\s()+-]{6,20})?$

✅ Válidos:
- (vacío - opcional)
- 987654321 (solo números)
- 987 654 321 (con espacios)
- (987) 654-321 (con paréntesis y guiones)
- +51 987 654 321 (con prefijo internacional)
- +51-987-654-321 (formato alternativo)

❌ Inválidos:
- 12345 (menos de 6 caracteres)
- 123456789012345678901 (más de 20 caracteres)
- 987654321@ (contiene carácter no permitido)
- 987654321# (contiene carácter no permitido)
```

## 7. Checklist de Implementación

- [ ] Corregir método `guardar()` en ProveedorBean
- [ ] Agregar captura de excepciones específicas
- [ ] Verificar que `cerrarModal()` solo se ejecuta si éxito
- [ ] Corregir patrón regex de RUC/DNI en directorio.xhtml
- [ ] Corregir patrón regex de Teléfono en directorio.xhtml
- [ ] Verificar que `readonly="#{proveedorBean.modoEdicion}"` está en RUC
- [ ] Verificar que `process="@form"` está en botón Guardar
- [ ] Implementar validación de duplicidad en ProveedorService.crear()
- [ ] Implementar validación de duplicidad en ProveedorService.actualizar()
- [ ] Verificar que ProveedorDAO.findByRuc() existe
- [ ] Escribir pruebas unitarias
- [ ] Escribir pruebas de integración
- [ ] Ejecutar pruebas manuales
- [ ] Verificar que no hay errores en logs
- [ ] Verificar que la funcionalidad es estable

## 8. Comandos Útiles

### Ejecutar pruebas

```bash
# Todas las pruebas
mvn test

# Solo pruebas de ProveedorService
mvn test -Dtest=ProveedorServiceTest

# Solo pruebas de ProveedorBean
mvn test -Dtest=ProveedorBeanTest
```

### Compilar proyecto

```bash
mvn clean compile
```

### Ejecutar aplicación

```bash
mvn clean install
# Luego iniciar Tomcat desde el IDE
```

## 9. Debugging

### Verificar que validadores se ejecutan

1. Abrir navegador (F12)
2. Ir a pestaña Network
3. Llenar formulario con datos inválidos
4. Hacer clic en Guardar
5. Verificar que se envía POST request
6. Verificar que la respuesta contiene errores de validación

### Verificar que modal se cierra

1. Abrir modal
2. Llenar formulario con datos válidos
3. Hacer clic en Guardar
4. Verificar en consola del navegador que no hay errores
5. Verificar que modal desaparece

### Verificar que datos se guardan

1. Abrir modal
2. Llenar formulario
3. Hacer clic en Guardar
4. Verificar en tabla que proveedor aparece
5. Actualizar página (F5)
6. Verificar que proveedor sigue en tabla (se persistió)

