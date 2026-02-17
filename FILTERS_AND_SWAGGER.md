# 📊 OpenAPI/Swagger y Filtros de Blueprints

## 🔍 OpenAPI/Swagger UI

### Acceder a la documentación

Una vez la aplicación esté ejecutándose:

**Swagger UI (Interfaz interactiva):**
```
http://localhost:8080/swagger-ui.html
```

**OpenAPI JSON (especificación):**
```
http://localhost:8080/v3/api-docs
```

### Características de la documentación

✅ **Información detallada de la API:**
- Título, versión y descripción completa
- Información de contacto y licencia
- Múltiples servidores configurados

✅ **Endpoints documentados con:**
- `@Operation`: Resumen y descripción de cada endpoint
- `@ApiResponses`: Códigos HTTP y sus significados
- `@Tag`: Agrupación de endpoints relacionados

✅ **Interfaz interactiva:**
- Probar endpoints directamente desde el navegador
- Ver ejemplos de request/response
- Validación de datos en tiempo real

---

## 🔧 Filtros de Blueprints

Los filtros permiten transformar los puntos de un blueprint al recuperarlo.

### Filtros disponibles

#### 1️⃣ **IdentityFilter** (Por defecto)
- ✅ **Activo cuando:** No hay perfil configurado
- 📝 **Comportamiento:** Retorna el blueprint sin modificaciones
- 🎯 **Uso:** Desarrollo y debugging

#### 2️⃣ **RedundancyFilter**
- ✅ **Activo cuando:** `spring.profiles.active=redundancy`
- 📝 **Comportamiento:** Elimina puntos consecutivos duplicados
- 🎯 **Uso:** Optimizar blueprints con redundancia

**Ejemplo:**
```
Entrada:  [(1,1), (1,1), (2,2), (2,2), (3,3)]
Salida:   [(1,1), (2,2), (3,3)]
```

#### 3️⃣ **UndersamplingFilter**
- ✅ **Activo cuando:** `spring.profiles.active=undersampling`
- 📝 **Comportamiento:** Conserva 1 de cada 2 puntos (índices pares)
- 🎯 **Uso:** Reducir densidad de puntos para vistas de baja resolución

**Ejemplo:**
```
Entrada:  [(0,0), (1,1), (2,2), (3,3), (4,4)]
Salida:   [(0,0), (2,2), (4,4)]
```

---

## 🚀 Cómo activar un filtro

### Opción 1: Modificar application.properties

Editar `src/main/resources/application.properties`:

```properties
# Activar RedundancyFilter
spring.profiles.active=redundancy

# O activar UndersamplingFilter
# spring.profiles.active=undersampling
```

### Opción 2: Variable de entorno

```bash
# RedundancyFilter
export SPRING_PROFILES_ACTIVE=redundancy
mvn spring-boot:run

# UndersamplingFilter
export SPRING_PROFILES_ACTIVE=undersampling
mvn spring-boot:run
```

### Opción 3: Parámetro en línea de comandos

```bash
# RedundancyFilter
mvn spring-boot:run -Dspring-boot.run.profiles=redundancy

# UndersamplingFilter
mvn spring-boot:run -Dspring-boot.run.profiles=undersampling

# Sin filtro (IdentityFilter por defecto)
mvn spring-boot:run
```

### Opción 4: En IntelliJ IDEA

1. Run > Edit Configurations
2. En "Active profiles" escribir: `redundancy` o `undersampling`
3. Aplicar y ejecutar

---

## 🧪 Probar los filtros

### 1. Crear un blueprint con puntos duplicados

```bash
curl -i -X POST http://localhost:8080/api/v1/blueprints \
  -H 'Content-Type: application/json' \
  -d '{
    "author": "test",
    "name": "duplicates",
    "points": [
      {"x":1,"y":1},
      {"x":1,"y":1},
      {"x":2,"y":2},
      {"x":2,"y":2},
      {"x":3,"y":3}
    ]
  }'
```

### 2. Sin filtro (IdentityFilter)

```bash
# Iniciar sin perfil
mvn spring-boot:run

# Consultar - Retorna 5 puntos sin modificar
curl -s http://localhost:8080/api/v1/blueprints/test/duplicates | jq
```

**Resultado esperado:** 5 puntos

### 3. Con RedundancyFilter

```bash
# Iniciar con perfil redundancy
mvn spring-boot:run -Dspring-boot.run.profiles=redundancy

# Consultar - Retorna sin duplicados consecutivos
curl -s http://localhost:8080/api/v1/blueprints/test/duplicates | jq
```

**Resultado esperado:** 3 puntos `[(1,1), (2,2), (3,3)]`

### 4. Con UndersamplingFilter

```bash
# Crear blueprint con más puntos
curl -i -X POST http://localhost:8080/api/v1/blueprints \
  -H 'Content-Type: application/json' \
  -d '{
    "author": "test",
    "name": "sampling",
    "points": [
      {"x":0,"y":0},
      {"x":1,"y":1},
      {"x":2,"y":2},
      {"x":3,"y":3},
      {"x":4,"y":4}
    ]
  }'

# Iniciar con perfil undersampling
mvn spring-boot:run -Dspring-boot.run.profiles=undersampling

# Consultar - Retorna 1 de cada 2 puntos
curl -s http://localhost:8080/api/v1/blueprints/test/sampling | jq
```

**Resultado esperado:** 3 puntos `[(0,0), (2,2), (4,4)]`

---

## 📋 Verificar qué filtro está activo

Al iniciar la aplicación, revisa los logs:

```
INFO  - IdentityFilter: No transformation applied...
```

O con filtros activos:

```
INFO  - RedundancyFilter applied to test/duplicates: 2 points removed (from 5 to 3)
INFO  - UndersamplingFilter applied to test/sampling: reduced from 5 to 3 points
```

---

## 🎯 Casos de uso

| Escenario | Filtro recomendado |
|-----------|-------------------|
| Desarrollo/Testing | IdentityFilter (ninguno) |
| Datos con redundancia | RedundancyFilter |
| Visualización de baja resolución | UndersamplingFilter |
| Reducir tamaño de respuesta | UndersamplingFilter |
| Optimizar almacenamiento | RedundancyFilter |

---

## 📊 Impacto en las respuestas

### Sin filtro
```json
{
  "code": 200,
  "message": "Blueprint retrieved successfully",
  "data": {
    "id": 1,
    "author": "test",
    "name": "duplicates",
    "points": [
      {"x":1,"y":1},
      {"x":1,"y":1},
      {"x":2,"y":2},
      {"x":2,"y":2},
      {"x":3,"y":3}
    ]
  }
}
```

### Con RedundancyFilter
```json
{
  "code": 200,
  "message": "Blueprint retrieved successfully",
  "data": {
    "id": 1,
    "author": "test",
    "name": "duplicates",
    "points": [
      {"x":1,"y":1},
      {"x":2,"y":2},
      {"x":3,"y":3}
    ]
  }
}
```

---

## ⚠️ Notas importantes

1. **Los filtros NO modifican la base de datos** - solo transforman la respuesta
2. **Los filtros se aplicam en `BlueprintsServices.getBlueprint()`** - solo en consultas individuales
3. **@Primary** asegura que el filtro del perfil activo sea usado automáticamente
4. **Los logs** ayudan a verificar qué transformaciones se están aplicando
5. **Swagger UI** muestra los datos tal como los retorna el filtro activo

---

## 🔄 Crear tu propio filtro

```java
@Component
@Profile("custom")
@Primary
public class CustomFilter implements BlueprintsFilter {
    
    @Override
    public Blueprint apply(Blueprint bp) {
        // Tu lógica de transformación aquí
        return bp;
    }
}
```

Activar: `spring.profiles.active=custom`
