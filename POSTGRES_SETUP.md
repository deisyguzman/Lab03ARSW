# 🐘 Instrucciones de Migración a PostgreSQL

## ✅ Cambios Implementados

### 1. Dependencias agregadas al `pom.xml`:
- `spring-boot-starter-data-jpa` - Para persistencia JPA
- `postgresql` - Driver de PostgreSQL

### 2. Modelos convertidos a entidades JPA:
- **Point**: Convertido de `record` a clase `@Embeddable`
- **Blueprint**: Ahora es una `@Entity` con:
  - `@Id` con generación automática
  - `@ElementCollection` para los puntos
  - Tabla `blueprints` con tabla asociada `blueprint_points`

### 3. Capa de persistencia PostgreSQL:
- **BlueprintRepository**: Interfaz Spring Data JPA
- **PostgresBlueprintPersistence**: Implementación usando JPA
- **DataLoader**: Carga datos de ejemplo al inicio

### 4. Configuración:
- **application.properties**: Configuración de conexión a PostgreSQL
- **docker-compose.yml**: PostgreSQL en Docker

---

## 🚀 Instrucciones de Ejecución

### Paso 1: Iniciar PostgreSQL con Docker
```bash
docker-compose up -d
```

Esto iniciará PostgreSQL en `localhost:5432` con:
- Base de datos: `blueprintsdb`
- Usuario: `postgres`
- Contraseña: `postgres`

### Paso 2: Compilar el proyecto
```bash
mvn clean install
```

### Paso 3: Ejecutar la aplicación
```bash
mvn spring-boot:run
```

La aplicación:
1. Se conectará a PostgreSQL
2. Creará las tablas automáticamente (`spring.jpa.hibernate.ddl-auto=update`)
3. Cargará datos de ejemplo (john/house, john/garage, jane/garden)

---

## 🧪 Probar la API

```bash
# Ver todos los blueprints
curl -s http://localhost:8080/api/v1/blueprints | jq

# Ver blueprints de un autor
curl -s http://localhost:8080/api/v1/blueprints/john | jq

# Ver un blueprint específico
curl -s http://localhost:8080/api/v1/blueprints/john/house | jq

# Crear un nuevo blueprint
curl -i -X POST http://localhost:8080/api/v1/blueprints \
  -H 'Content-Type: application/json' \
  -d '{"author":"john","name":"kitchen","points":[{"x":1,"y":1},{"x":2,"y":2}]}'

# Agregar un punto a un blueprint
curl -i -X PUT http://localhost:8080/api/v1/blueprints/john/kitchen/points \
  -H 'Content-Type: application/json' \
  -d '{"x":3,"y":3}'
```

---

## 🔍 Verificar datos en PostgreSQL

```bash
# Conectarse a PostgreSQL
docker exec -it blueprints-postgres psql -U postgres -d blueprintsdb

# Ver las tablas creadas
\dt

# Ver los blueprints
SELECT * FROM blueprints;

# Ver los puntos
SELECT * FROM blueprint_points;

# Salir
\q
```

---

## 📊 Estructura de la Base de Datos

### Tabla `blueprints`
| Columna | Tipo | Descripción |
|---------|------|-------------|
| id | BIGINT (PK) | Identificador único autogenerado |
| author | VARCHAR | Autor del blueprint |
| name | VARCHAR | Nombre del blueprint |

### Tabla `blueprint_points`
| Columna | Tipo | Descripción |
|---------|------|-------------|
| blueprint_id | BIGINT (FK) | Referencia a blueprint |
| x | INTEGER | Coordenada X |
| y | INTEGER | Coordenada Y |

---

## 🛑 Detener PostgreSQL

```bash
docker-compose down
```

Para eliminar también los datos:
```bash
docker-compose down -v
```

---

## ✨ Ventajas de la implementación

1. ✅ **Persistencia real**: Los datos se mantienen aunque se reinicie la aplicación
2. ✅ **@Primary**: PostgresBlueprintPersistence se usa automáticamente
3. ✅ **InMemory sigue disponible**: Se puede cambiar removiendo `@Primary`
4. ✅ **Spring Data JPA**: Reduce el código boilerplate
5. ✅ **Docker**: Fácil configuración del entorno
6. ✅ **Datos de ejemplo**: Se cargan automáticamente al inicio

---

## 🔄 Siguiente Paso: Punto 3 del Laboratorio

Ya completamos los puntos 1 y 2. El siguiente paso es implementar las buenas prácticas de API REST (Punto 3).
