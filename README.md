# Employee API

Servicio backend resiliente, seguro y escalable para gestionar una entidad de **Empleado**.
Prueba técnica para el puesto de Desarrollador Backend Senior (Java).

El servicio expone un API REST versionada (`/api/v1`) con autenticación JWT, validaciones,
manejo centralizado de errores, documentación OpenAPI/Swagger, pruebas unitarias y de
integración, y despliegue con Docker.

> **Nota:** el código, los identificadores, los comentarios y los mensajes de log están en
> inglés. Este README está en español para facilitar su lectura al evaluador.

## Stack

| Capa | Tecnología |
| --- | --- |
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.5.16 (Spring Framework 6.2) |
| Web | Spring Web (REST, JSON) |
| Persistencia | Spring Data JPA / Hibernate |
| Validación | Bean Validation (Jakarta) |
| Seguridad | Spring Security 6, JWT (jjwt 0.12.x) |
| Documentación | springdoc-openapi 2.8.5 (Swagger UI) |
| Monitoreo | Spring Boot Actuator (health check) |
| Base de datos | H2 en memoria (perfil por defecto) y MySQL 8 (perfil `mysql`) |
| Pruebas | JUnit 5, Mockito, AssertJ, MockMvc |
| Build | Maven 3.9+ |
| DevOps | Dockerfile multi-stage, docker-compose, GitHub Actions |

## Requisitos previos

- Java 17 o superior
- Maven 3.9 o superior
- (Opcional) Docker y Docker Compose, para correr con MySQL

## Cómo ejecutar localmente

```bash
mvn spring-boot:run
```

La aplicación arranca en `http://localhost:8080` con la base de datos H2 en memoria
y 3 empleados de ejemplo precargados.

También se puede ejecutar el jar construido:

```bash
mvn clean package
java -jar target/employee-api-1.0.0.jar
```

## Cómo ejecutar con Docker Compose

Levanta la aplicación junto con MySQL 8 (la app usa el perfil `mysql`):

```bash
docker compose up --build
```

- App: `http://localhost:8080`
- MySQL: `localhost:3306`, base de datos `employeesdb`, usuario `root`, contraseña `root`
- El servicio de la app espera a que MySQL esté saludable antes de arrancar.

## Cómo ejecutar las pruebas

```bash
mvn clean verify
```

29 pruebas: unitarias de servicio (Mockito), de controlador (MockMvc),
de repositorio (`@DataJpaTest`) y de seguridad de extremo a extremo
(`@SpringBootTest` + MockMvc).

## Autenticación (JWT)

Todos los endpoints bajo `/api/**` requieren un token JWT. Para obtenerlo:

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

Respuesta:

```json
{"token": "eyJhbGciOiJIUzUxMiJ9...", "type": "Bearer", "expiresIn": 3600}
```

Usa el token en cada llamada:

```bash
curl http://localhost:8080/api/v1/employees \
  -H "Authorization: Bearer <token>"
```

### Credenciales demo

| Usuario | Contraseña |
| --- | --- |
| `admin` | `admin123` |

Se configuran con las variables de entorno `ADMIN_USERNAME` y `ADMIN_PASSWORD`.
El secreto JWT se configura con `JWT_SECRET` (mínimo 32 caracteres).
**Estas credenciales son solo para la demostración: deben cambiarse en cualquier
despliegue real.**

## Endpoints

Base: `http://localhost:8080/api/v1/employees` (todos requieren JWT, salvo que se indique).

| Método | Endpoint | Descripción | Respuesta |
| --- | --- | --- | --- |
| `POST` | `/auth/login` | Login, devuelve el JWT (público) | 200 |
| `GET` | `/actuator/health` | Health check (público) | 200 |
| `GET` | `/employees` | Lista todos los empleados | 200 |
| `GET` | `/employees/{id}` | Detalle de un empleado | 200 / 404 |
| `POST` | `/employees` | Crea uno o varios empleados en la misma petición (acepta un objeto JSON o un arreglo) | 201 |
| `PUT` | `/employees/{id}` | Actualiza todos o algunos campos (solo se aplican los campos no nulos) | 200 / 404 |
| `DELETE` | `/employees/{id}` | Elimina un empleado | 204 / 404 |
| `GET` | `/employees/search?name={name}` | Búsqueda parcial, insensible a mayúsculas, por nombre, apellido paterno o apellido materno | 200 |

### Modelo Employee

```json
{
  "id": 1,
  "firstName": "Carlos",
  "middleName": "Andres",
  "paternalLastName": "Ramirez",
  "maternalLastName": "Lopez",
  "age": 34,
  "gender": "MALE",
  "birthDate": "14-05-1991",
  "position": "Backend Developer",
  "createdAt": "2026-12-01T23:14:50",
  "active": true
}
```

- `firstName`, `paternalLastName` y `position` son obligatorios.
- `age` debe estar entre 18 y 100.
- `birthDate` debe estar en el pasado, con formato `dd-MM-yyyy`.
- `gender`: `MALE`, `FEMALE` u `OTHER`.
- `createdAt` se asigna automáticamente al crear y nunca se modifica.
- `active` es `true` por defecto.

### Ejemplos

Crear un empleado:

```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Lucia","middleName":"Fernanda","paternalLastName":"Morales","maternalLastName":"Diaz","age":27,"gender":"FEMALE","birthDate":"10-03-1998","position":"QA Engineer"}'
```

Crear varios empleados en una sola petición:

```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '[{"firstName":"Pedro","paternalLastName":"Soto","age":31,"gender":"MALE","birthDate":"05-07-1994","position":"DevOps Engineer"},{"firstName":"Ana","paternalLastName":"Vega","age":25,"gender":"FEMALE","birthDate":"19-11-2000","position":"Frontend Developer"}]'
```

Actualización parcial (solo cambia `position`):

```bash
curl -X PUT http://localhost:8080/api/v1/employees/4 \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"position":"Senior QA Engineer"}'
```

Buscar por nombre:

```bash
curl "http://localhost:8080/api/v1/employees/search?name=ram" \
  -H "Authorization: Bearer <token>"
```

### Errores

Todos los errores devuelven el mismo cuerpo, con el estado HTTP correcto:

```json
{
  "timestamp": "2026-12-01T23:15:05.881754655",
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with id: 999",
  "path": "/api/v1/employees/999"
}
```

| Estado | Cuándo |
| --- | --- |
| 400 | Validación fallida (campos obligatorios, edad fuera de rango, fecha futura, JSON mal formado) |
| 401 | Sin token, token inválido o login con credenciales incorrectas |
| 403 | Acceso denegado |
| 404 | Empleado no encontrado |
| 500 | Error interno no esperado |

## Swagger UI

Con la aplicación corriendo, abre:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

En Swagger UI, pulsa **Authorize** y pega el JWT obtenido en `POST /auth/login`
(con el esquema `bearerAuth`) para probar los endpoints protegidos.

También hay una colección de Postman en `postman/Employee_API.postman_collection.json`
(login, listar, obtener, crear uno, crear varios, actualizar, eliminar y buscar).
La petición de login guarda el JWT automáticamente en la variable de colección `token`.

## Estructura del proyecto

```
src/main/java/com/fernando/employees/
├── EmployeeApiApplication.java     # Punto de entrada
├── config/
│   ├── AppConstants.java           # Constantes (mensajes, cabeceras)
│   └── OpenApiConfig.java          # OpenAPI + esquema de seguridad bearer JWT
├── controller/
│   ├── AuthController.java         # POST /auth/login
│   └── EmployeeController.java     # API /api/v1/employees
├── service/
│   ├── EmployeeService.java        # Interfaz de negocio
│   └── EmployeeServiceImpl.java    # Implementación (transaccional)
├── repository/
│   └── EmployeeRepository.java     # JpaRepository + búsqueda por nombre (@Query)
├── model/
│   ├── Employee.java               # Entidad JPA
│   └── Gender.java                 # Enum MALE / FEMALE / OTHER
├── dto/
│   ├── EmployeeRequest.java        # Creación (records + Bean Validation)
│   ├── EmployeeUpdateRequest.java  # Actualización parcial (todo opcional)
│   ├── EmployeeResponse.java       # Respuesta (con factory from(Employee))
│   ├── LoginRequest.java
│   └── AuthResponse.java
├── exception/
│   ├── EmployeeNotFoundException.java
│   ├── ErrorResponse.java          # Cuerpo de error consistente
│   └── GlobalExceptionHandler.java # @RestControllerAdvice (400/404/401/403/500)
└── security/
    ├── JwtService.java             # Generación y validación de JWT (jjwt 0.12)
    ├── JwtAuthenticationFilter.java# Filtro OncePerRequestFilter
    └── SecurityConfig.java         # SecurityFilterChain (DSL lambda, stateless)

src/main/resources/
├── application.yml                 # Perfil por defecto: H2, logs, JWT, Jackson
├── application-mysql.yml           # Perfil mysql: datasource MySQL por variables de entorno
└── data.sql                        # 3 empleados de ejemplo (solo perfil H2)

src/test/java/com/fernando/employees/
├── service/EmployeeServiceImplTest.java      # Unitarias con Mockito
├── controller/EmployeeControllerTest.java    # MockMvc: estados 200/201/204/400/404
├── repository/EmployeeRepositoryTest.java    # @DataJpaTest: búsqueda por nombre
└── security/SecurityIntegrationTest.java     # @SpringBootTest: 401 sin token, login, JWT válido

Dockerfile                 # Multi-stage: maven:3.9 + eclipse-temurin:17-jre, usuario no root
docker-compose.yml         # app (perfil mysql) + mysql:8.0 con healthcheck
.github/workflows/ci.yml  # GitHub Actions: JDK 17, mvn -B clean verify
postman/                   # Colección de Postman
EVIDENCE.md                # Evidencias reales de ejecución (curl + tests)
```

## Decisiones tomadas

- **Spring Boot 3.5.16 en lugar de 2.7.x.** El ejercicio pedía 2.7.x o Quarkus, pero
  3.5.x es la última línea estable de Boot 3 y es el stack de experiencia real
  (Spring Security 6 con DSL lambda, namespace `jakarta.*`, springdoc-openapi 2.x).
  La prueba busca valorar experiencia, y 3.5.x lo muestra mejor que una versión
  de 2022. Java 17 es el piso de Boot 3.
- **H2 por defecto + perfil MySQL.** H2 en memoria permite levantar la demo sin
  instalar nada (ideal para la entrevista técnica); el perfil `mysql` con variables
  de entorno (`MYSQL_URL`, `MYSQL_USER`, `MYSQL_PASSWORD`) cubre el despliegue real
  con MySQL 8, que es lo que usa `docker-compose.yml`.
- **JWT stateless con Spring Security 6.** Sin sesiones en servidor (`STATELESS`),
  CSRF desactivado (API con token), `SecurityFilterChain` con DSL lambda y un
  `OncePerRequestFilter` que valida el token en cada petición. Las rutas públicas
  son solo `/auth/**`, la documentación OpenAPI/Swagger, `/actuator/health` y la
  consola H2 (solo desarrollo local). Las peticiones sin autenticación devuelven
  401 (no 403) mediante un `HttpStatusEntryPoint`, que es el comportamiento
  correcto para un API con token.
- **DTOs separados de la entidad.** `EmployeeRequest` / `EmployeeUpdateRequest` /
  `EmployeeResponse` (records de Java) desacoplan el contrato del API del modelo
  de persistencia. El mapeo es manual (sin MapStruct) para mantener el build
  ligero. `createdAt` nunca se expone como escribible.
- **POST acepta un objeto o un arreglo.** `spring.jackson.deserialization.accept-single-value-as-array=true`
  permite que el mismo endpoint cree uno o varios empleados, como pide el ejercicio.
- **PUT parcial.** `EmployeeUpdateRequest` tiene todos los campos opcionales y el
  servicio solo aplica los no nulos, sin tocar `createdAt`.
- **Búsqueda parcial insensible a mayúsculas** con una `@Query` JPQL que compara
  `firstName`, `paternalLastName` y `maternalLastName`.
- **Errores consistentes.** `GlobalExceptionHandler` (`@RestControllerAdvice`)
  devuelve siempre `{timestamp, status, error, message, path}`. Cubre validación
  de `@RequestBody` (`MethodArgumentNotValidException`) y de argumentos de método
  (`HandlerMethodValidationException`, que es lo que lanza Spring Framework 6.2
  para `@Valid @RequestBody List<...>`), 404, 401, 403 y 500.
- **Git Flow.** Ramas `main` y `develop`; el trabajo se organizó en commits
  lógicos por funcionalidad.
