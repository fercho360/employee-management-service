# Employee API

Servicio backend resiliente, seguro y escalable para gestionar una entidad de **Empleado**.

El servicio expone un API REST (`/api/v1`) con autenticación JWT, validaciones,
manejo centralizado de errores, documentación OpenAPI/Swagger, pruebas unitarias, pruebas de
integración, y despliegue con Docker.

> **Nota:** Este README está en español para facilitar su lectura al evaluador.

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
y 3 empleados precargados.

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