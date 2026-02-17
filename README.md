# Blueprints REST API

**Laboratorio #4 – Arquitecturas de Software (ARSW)**  
Escuela Colombiana de Ingeniería Julio Garavito

<div align="center">

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.9-brightgreen?style=for-the-badge&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=for-the-badge&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-3.9+-red?style=for-the-badge&logo=apachemaven)

</div>

---

## Tabla de Contenidos

- [Descripción](#-descripción)
- [Características](#-características)
- [Requisitos Previos](#-requisitos-previos)
- [Instalación y Ejecución](#-instalación-y-ejecución)
- [Uso de la API](#-uso-de-la-api)
- [Filtros de Blueprints](#-filtros-de-blueprints)
- [Arquitectura](#-arquitectura)
- [Documentación Adicional](#-documentación-adicional)
- [Implementación del Laboratorio](#-implementación-del-laboratorio)

---

## Descripción

REST API completa para la gestión de blueprints (planos arquitectónicos) desarrollada con **Java 21** y **Spring Boot 3.3.x**. El sistema permite crear, consultar y modificar blueprints con persistencia en PostgreSQL, documentación automática con Swagger/OpenAPI, y filtros configurables para procesamiento de puntos.

### Objetivos del Laboratorio

1. ✅ Familiarización con arquitectura en capas (MVC + Servicios + Persistencia)
2. ✅ Migración de persistencia en memoria a PostgreSQL con JPA
3. ✅ Implementación de buenas prácticas REST (versionamiento, códigos HTTP, respuestas uniformes)
4. ✅ Documentación automática con OpenAPI/Swagger
5. ✅ Sistema de filtros configurables mediante perfiles de Spring

---

## Características

- 🌐 **API REST Versionada** (`/api/v1/blueprints`)
- 🐘 **Persistencia PostgreSQL** con Spring Data JPA
- 📊 **Documentación Interactiva** Swagger UI
- 🔄 **Respuestas Uniformes** con `ApiResponse<T>`
- 🎚️ **Filtros Configurables** (Redundancy, Undersampling)
- ✅ **Códigos HTTP Correctos** (200, 201, 202, 400, 404)
- 🐳 **Docker Compose** para PostgreSQL
- 🔍 **Logging Detallado** con SLF4J

---

## Requisitos Previos

| Herramienta | Versión | Descarga |
|-------------|---------|----------|
| **Java JDK** | 21+ | [Adoptium](https://adoptium.net/temurin/releases/?version=21) |
| **Maven** | 3.9+ | [Maven](https://maven.apache.org/download.cgi) |
| **Docker Desktop** | Latest | [Docker](https://www.docker.com/products/docker-desktop) |

### Verificar instalación:

```bash
java -version    # Debe mostrar Java 21
mvn -version     # Debe mostrar Maven 3.9+
docker --version # Debe mostrar Docker instalado
```

---

## Instalación y Ejecución

### Paso 1: Clonar el repositorio

```bash
git clone <url-del-repositorio>
cd Lab_P1_BluePrints_Java21_API
```

### Paso 2: Iniciar PostgreSQL

```bash
docker-compose up -d
```

Esto iniciará PostgreSQL en `localhost:5432` con:
- Base de datos: `blueprintsdb`
- Usuario: `postgres`
- Contraseña: `postgres`

### Paso 3: Compilar el proyecto

```bash
mvn clean install
```

### Paso 4: Ejecutar la aplicación

```bash
mvn spring-boot:run
```

**Para activar filtros**, editar `src/main/resources/application.properties`:
```properties
# RedundancyFilter (elimina duplicados)
spring.profiles.active=redundancy

# UndersamplingFilter (reduce densidad)
spring.profiles.active=undersampling
```

### Paso 5: Verificar que esté corriendo

La aplicación estará disponible en:
- **Puerto por defecto:** http://localhost:8081
- **Swagger UI:** http://localhost:8081/swagger-ui.html

Verás en los logs:
```
Started BlueprintsApplication in X.XXX seconds
```

---

## Uso de la API

### Endpoints Disponibles

| Método | Endpoint | Descripción | Código |
|--------|----------|-------------|--------|
| GET | `/api/v1/blueprints` | Obtener todos los blueprints | 200 |
| GET | `/api/v1/blueprints/{author}` | Blueprints de un autor | 200, 404 |
| GET | `/api/v1/blueprints/{author}/{name}` | Blueprint específico | 200, 404 |
| POST | `/api/v1/blueprints` | Crear blueprint | 201, 400 |
| PUT | `/api/v1/blueprints/{author}/{name}/points` | Agregar punto | 202, 404 |

### Acceso Rápido

- **Swagger UI (Recomendado):** http://localhost:8081/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8081/v3/api-docs
- **API Base:** http://localhost:8081/api/v1/blueprints

### Ejemplos de Uso

#### Obtener todos los blueprints

![alt text](image.png)

#### crear un nuevo blueprint

![alt text](image-2.png)


#### Consultar blueprint específico

![alt text](image-3.png)

#### Blueprint no encontrado

![alt text](image-4.png)



## Filtros de Blueprints

Los filtros transforman los puntos de un blueprint **solo al consultarlo** (no modifican la base de datos).

### Filtros Disponibles

| Filtro | Perfil | Comportamiento |
|--------|--------|----------------|
| **IdentityFilter** | (ninguno) | Sin cambios |
| **RedundancyFilter** | `redundancy` | Elimina duplicados consecutivos |
| **UndersamplingFilter** | `undersampling` | Mantiene 1 de cada 2 puntos |


### Activar un Filtro

Editar `src/main/resources/application.properties`:

properties
### Sin filtro (comentar la línea)
spring.profiles.active=

### Con RedundancyFilter
spring.profiles.active=redundancy

### Con UndersamplingFilter
spring.profiles.active=undersampling



## Arquitectura

### Estructura del Proyecto

```
src/main/java/edu/eci/arsw/blueprints/
├── 📦 model/              # Entidades de dominio
│   ├── Blueprint.java     # Entidad JPA principal
│   ├── Point.java         # Embeddable para coordenadas
│   └── ApiResponse.java   # DTO para respuestas uniformes
│
├── 🗄️ persistence/        # Capa de datos
│   ├── BlueprintPersistence.java           # Interfaz del contrato
│   ├── PostgresBlueprintPersistence.java   # Implementación PostgreSQL
│   └── BlueprintRepository.java            # Spring Data JPA Repository
│
├── ⚙️ services/           # Lógica de negocio
│   └── BlueprintsServices.java  # Orquestación y aplicación de filtros
│
├── 🔧 filters/            # Procesamiento de puntos
│   ├── BlueprintsFilter.java     # Interfaz de filtros
│   ├── IdentityFilter.java       # Sin transformación (default)
│   ├── RedundancyFilter.java     # Elimina duplicados
│   └── UndersamplingFilter.java  # Reduce densidad
│
├── 🌐 controllers/        # Endpoints REST
│   └── BlueprintsAPIController.java  # Controlador principal
│
└── 📋 config/             # Configuración
    ├── OpenApiConfig.java   # Configuración Swagger/OpenAPI
    └── DataLoader.java      # Carga de datos iniciales
```

### Patrón de Arquitectura en Capas

```
┌─────────────────────────────────┐
│     REST API Layer              │
│  (BlueprintsAPIController)      │
│  - Endpoints HTTP               │
│  - Validación                   │
└───────────┬─────────────────────┘
            │
┌───────────▼─────────────────────┐
│      Service Layer              │
│   (BlueprintsServices)          │
│   - Lógica de negocio           │
│   - Aplicación de filtros       │
└───────────┬─────────────────────┘
            │
┌───────────▼─────────────────────┐
│    Persistence Layer            │
│ (PostgresBlueprintPersistence)  │
│   - Acceso a datos              │
│   - Transacciones               │
└───────────┬─────────────────────┘
            │
┌───────────▼─────────────────────┐
│      Database Layer             │
│       (PostgreSQL)              │
│   - Almacenamiento              │
└─────────────────────────────────┘
```

### Tecnologías Utilizadas

| Categoría | Tecnología | Propósito |
|-----------|-----------|-----------|
| **Framework** | Spring Boot 3.3.9 | Framework principal |
| **Persistencia** | Spring Data JPA | ORM y repositorios |
| **Base de Datos** | PostgreSQL 16 | Base de datos relacional |
| **Documentación** | Springdoc OpenAPI | Swagger UI automático |
| **Validación** | Jakarta Validation | Validación de datos |
| **Logging** | SLF4J + Logback | Sistema de logs |
| **Contenedores** | Docker Compose | Orquestación PostgreSQL |
| **Build** | Maven 3.9+ | Gestión de dependencias |

---

## Base de Datos

### Esquema PostgreSQL

**Tabla `blueprints`:**
| Columna | Tipo | Restricción |
|---------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| author | VARCHAR(255) | NOT NULL |
| name | VARCHAR(255) | NOT NULL |

**Tabla `blueprint_points`:**
| Columna | Tipo | Restricción |
|---------|------|-------------|
| blueprint_id | BIGINT | FOREIGN KEY → blueprints(id) |
| x | INTEGER | NOT NULL |
| y | INTEGER | NOT NULL |

### Consultar la Base de Datos


Conectarse a PostgreSQL y
Ver blueprints

![alt text](image-5.png)

Ver puntos
![alt text](image-6.png)


## Pruebas con Swagger UI

La forma más fácil de probar la API es usando **Swagger UI**.

### Paso a Paso

1. **Abrir Swagger UI:** http://localhost:8081/swagger-ui.html

2. **Explorar endpoints:** Verás todos agrupados bajo "Blueprints"

3. **Probar GET:**
   - Click en `GET /api/v1/blueprints`
   - Click en "Try it out"
   - Click en "Execute"
   - Ver respuesta con código 200

4. **Probar POST:**
   - Click en `POST /api/v1/blueprints`
   - Click en "Try it out"
   - Modificar el JSON
   - Click en "Execute"
   - Ver respuesta con código 201

---

## Implementación del Laboratorio

### Punto 1: Familiarización

**Archivos revisados:**
- `model/Blueprint.java` - Entidad principal
- `model/Point.java` - Coordenadas
- `persistence/` - Capa de datos
- `services/BlueprintsServices.java` - Lógica de negocio
- `controllers/BlueprintsAPIController.java` - REST endpoints

### Punto 2: Migración a PostgreSQL

**Implementado:**
1. Dependencias JPA y PostgreSQL en `pom.xml`
2. Entidades JPA (`@Entity`, `@Embeddable`)
3. Spring Data Repository (`BlueprintRepository`)
4. Implementación PostgreSQL (`PostgresBlueprintPersistence`)
5. Docker Compose para base de datos

📖 **[Ver guía completa →](POSTGRES_SETUP.md)**

### Punto 3: Buenas Prácticas REST

**Implementado:**
1. Path versionado: `/api/v1/blueprints`
2. Clase `ApiResponse<T>` uniforme
3. Códigos HTTP correctos (200, 201, 202, 400, 404)
4. Manejo global de excepciones
5. Validación con Jakarta Validation

### Punto 4: OpenAPI/Swagger

**Implementado:**
1. Configuración detallada en `OpenApiConfig`
2. Anotaciones `@Operation`, `@ApiResponses`, `@Tag`
3. Documentación accesible en `/swagger-ui.html`
4. Schemas automáticos de modelos

### Punto 5: Filtros de Blueprints

**Implementado:**
1. Interfaz `BlueprintsFilter`
2. `IdentityFilter` (sin cambios)
3. `RedundancyFilter` (elimina duplicados)
4. `UndersamplingFilter` (reduce densidad)
5. Activación por perfiles de Spring

📖 **[Ver guía de filtros →](FILTERS_AND_SWAGGER.md)**

---

## Documentación Adicional

| Documento | Descripción |
|-----------|-------------|
| [POSTGRES_SETUP.md](POSTGRES_SETUP.md) | Guía de PostgreSQL y migración |
| [FILTERS_AND_SWAGGER.md](FILTERS_AND_SWAGGER.md) | Filtros y Swagger detallado |

---

## Solución de Problemas

### Puerto 8081 en uso

**Problema:** `Port 8081 is already in use`

**Solución:** Cambiar puerto en `application.properties`:
```properties
server.port=8082
```

## Autores

**Desarrollado para:** Laboratorio ARSW - Escuela Colombiana de Ingeniería
**Desarrollado por:** Deisy Lorena Guzmán Cabrales