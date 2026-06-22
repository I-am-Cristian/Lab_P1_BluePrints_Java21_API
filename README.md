## Laboratorio #4 – REST API Blueprints (Java 21 / Spring Boot 3.3.x)
# Escuela Colombiana de Ingeniería – Arquitecturas de Software  

---

## 📋 Requisitos
- Java 21
- Maven 3.9+

## ▶️ Ejecución del proyecto
```bash
mvn clean install
mvn spring-boot:run
```
Probar con `curl`:
```bash
curl -s http://localhost:8080/blueprints | jq
curl -s http://localhost:8080/blueprints/john | jq
curl -s http://localhost:8080/blueprints/john/house | jq
curl -i -X POST http://localhost:8080/blueprints -H 'Content-Type: application/json' -d '{ "author":"john","name":"kitchen","points":[{"x":1,"y":1},{"x":2,"y":2}] }'
curl -i -X PUT  http://localhost:8080/blueprints/john/kitchen/points -H 'Content-Type: application/json' -d '{ "x":3,"y":3 }'
```

> Si deseas activar filtros de puntos (reducción de redundancia, *undersampling*, etc.), implementa nuevas clases que implementen `BlueprintsFilter` y cámbialas por `IdentityFilter` con `@Primary` o usando configuración de Spring.
---

Abrir en navegador:  
- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)  
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)  

---

## 🗂️ Estructura de carpetas (arquitectura)

```
src/main/java/edu/eci/arsw/blueprints
  ├── model/         # Entidades de dominio: Blueprint, Point
  ├── persistence/   # Interfaz + repositorios (InMemory, Postgres)
  │    └── impl/     # Implementaciones concretas
  ├── services/      # Lógica de negocio y orquestación
  ├── filters/       # Filtros de procesamiento (Identity, Redundancy, Undersampling)
  ├── controllers/   # REST Controllers (BlueprintsAPIController)
  └── config/        # Configuración (Swagger/OpenAPI, etc.)
```

> Esta separación sigue el patrón **capas lógicas** (modelo, persistencia, servicios, controladores), facilitando la extensión hacia nuevas tecnologías o fuentes de datos.

---

## 📖 Actividades del laboratorio

### 1. Familiarización con el código base
- Revisa el paquete `model` con las clases `Blueprint` y `Point`.  
- Entiende la capa `persistence` con `InMemoryBlueprintPersistence`.  
- Analiza la capa `services` (`BlueprintsServices`) y el controlador `BlueprintsAPIController`.



### 2. Migración a persistencia en PostgreSQL
- Configura una base de datos PostgreSQL (puedes usar Docker).  
- Implementa un nuevo repositorio `PostgresBlueprintPersistence` que reemplace la versión en memoria.  
- Mantén el contrato de la interfaz `BlueprintPersistence`.  

Que se hizo:
Primero, agregamos las dependencias necesarias para PostgreSQL y JPA en el Pom.xml:

![alt text](Resources/image.png)

Configuración de PostgreSQL con Docker

![alt text](Resources/image-1.png)

Actualiza con la configuración de PostgreSQL en application.properties:

![alt text](Resources/image-2.png)

Creamos las entidades JPA 

![alt text](Resources/image-3.png)

Creamos el Repository

![alt text](Resources/image-4.png)

Crear el DataLoader para Datos de Ejemplo

![alt text](Resources/image-5.png)

Implementar PostgresBlueprintPersistence

![alt text](Resources/image-6.png)

Desactivar InMemoryBlueprintPersistence

![alt text](Resources/image-7.png)

Ahora Levantar y Probar con docker

docker-compose up -d

docker ps

![alt text](Resources/image-8.png)

Conectar a PostgreSQL

docker exec -it blueprints-db psql -U postgres -d blueprintsdb

Ahora deberías ver las tablas

\dt

Ver los datos
- SELECT * FROM blueprints;
- SELECT * FROM blueprint_points;

Salir

\q

![alt text](Resources/image-9.png)

![alt text](Resources/image-10.png)

### lo Implementado

| Componente | Archivo | Descripción |
|------------|----------|-------------|
| Dependencias | `pom.xml` | Configuración de PostgreSQL, JPA y Spring Data. |
| Configuración | `application.properties` | Parámetros del datasource y configuración de JPA. |
| Entidad Point | `PointEntity.java` | Clase embebible que representa puntos dentro de un plano. |
| Entidad Blueprint | `BlueprintEntity.java` | Entidad JPA principal para almacenar blueprints. |
| Repository | `BlueprintRepository.java` | Repositorio basado en Spring Data JPA. |
| Persistencia | `PostgresBlueprintPersistence.java` | Implementación de la capa de persistencia utilizando JPA. |
| DataLoader | `DataLoader.java` | Carga automática de datos de ejemplo al iniciar la aplicación. |
| Docker | `docker-compose.yml` | Definición del contenedor PostgreSQL para el entorno de desarrollo. |

### 3. Buenas prácticas de API REST
- Cambia el path base de los controladores a `/api/v1/blueprints`.  
- Usa **códigos HTTP** correctos:  
  - `200 OK` (consultas exitosas).  
  - `201 Created` (creación).  
  - `202 Accepted` (actualizaciones).  
  - `400 Bad Request` (datos inválidos).  
  - `404 Not Found` (recurso inexistente).  
- Implementa una clase genérica de respuesta uniforme:
  ```java
  public record ApiResponse<T>(int code, String message, T data) {}
  ```
  Ejemplo JSON:
  ```json
  {
    "code": 200,
    "message": "execute ok",
    "data": { "author": "john", "name": "house", "points": [...] }
  }
  ```

Creamos el ApiResponse en el dto

![alt text](Resources/image-11.png)

Hacemos pruebas 

![alt text](Resources/image-12.png)


### 4. OpenAPI / Swagger
- Configura `springdoc-openapi` en el proyecto.  
- Expón documentación automática en `/swagger-ui.html`.  
- Anota endpoints con `@Operation` y `@ApiResponse`.

| Componente | Archivo | Propósito |
|------------|----------|-----------|
| Dependencia | `pom.xml` | Incluir la librería `springdoc-openapi-starter-webmvc-ui` para generar documentación OpenAPI/Swagger. |
| Configuración | `OpenApiConfig.java` | Definir el título, descripción, versión y metadatos de la API. |
| Propiedades | `application.properties` | Configurar las rutas de acceso a Swagger UI y a los documentos OpenAPI. |
| Anotaciones | Controladores | Utilizar anotaciones como `@Operation`, `@ApiResponses` y `@Tag` para documentar los endpoints. |

Pruebas a Swagger UI

Abrir: http://localhost:8080/swagger-ui.html

![alt text](Resources/image-13.png)

![alt text](Resources/image-14.png)

Pruebas el JSON de OpenAPI

Abrir: http://localhost:8080/v3/api-docs

![alt text](Resources/image-15.png)

### 5. Filtros de *Blueprints*
- Implementa filtros:
  - **RedundancyFilter**: elimina puntos duplicados consecutivos.  
  - **UndersamplingFilter**: conserva 1 de cada 2 puntos.  
- Activa los filtros mediante perfiles de Spring (`redundancy`, `undersampling`).  

Comenzamos con RedundancyFilter y ponemos la condicion de si el blueprint tiene menos de 2 puntos, no hay duplicados que eliminar

![alt text](Resources/image-16.png)

Ahora en UndersamplingFilter si tiene 2 o menos puntos, conservamos todos

![alt text](Resources/image-17.png)

Probamos

![alt text](Resources/image-20.png)

---

## ✅ Entregables

1. Repositorio en GitHub con:  
   - Código fuente actualizado.  
   - Configuración PostgreSQL (`application.yml` o script SQL).  
   - Swagger/OpenAPI habilitado.  
   - Clase `ApiResponse<T>` implementada.  

2. Documentación:  
   - Informe de laboratorio con instrucciones claras.  
   - Evidencia de consultas en Swagger UI y evidencia de mensajes en la base de datos.  
   - Breve explicación de buenas prácticas aplicadas.  

---

## 📊 Criterios de evaluación

| Criterio | Peso |
|----------|------|
| Diseño de API (versionamiento, DTOs, ApiResponse) | 25% |
| Migración a PostgreSQL (repositorio y persistencia correcta) | 25% |
| Uso correcto de códigos HTTP y control de errores | 20% |
| Documentación con OpenAPI/Swagger + README | 15% |
| Pruebas básicas (unitarias o de integración) | 15% |

**Bonus**:  

- Imagen de contenedor (`spring-boot:build-image`).  
- Métricas con Actuator.  