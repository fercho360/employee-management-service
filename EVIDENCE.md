# Evidence — Employee API

Real outputs from the verification run on **2026-12-01** (local machine, Java 17.0.21,
Maven 3.9.11, Spring Boot 3.5.16). The application was booted with
`java -jar target/employee-api-1.0.0.jar` and exercised with `curl`.
The JWT shown below is redacted to its first 20 characters.

## 1. Tests — `mvn clean verify`

```
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- in com.fernando.employees.controller.EmployeeControllerTest
[INFO] Tests run: 3,  Failures: 0, Errors: 0, Skipped: 0 -- in com.fernando.employees.repository.EmployeeRepositoryTest
[INFO] Tests run: 5,  Failures: 0, Errors: 0, Skipped: 0 -- in com.fernando.employees.security.SecurityIntegrationTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 -- in com.fernando.employees.service.EmployeeServiceImplTest
[INFO] Tests run: 29, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## 2. Application startup

```
Tomcat started on port 8080 (http) with context path '/'
Started EmployeeApiApplication in 16.248 seconds
```

## 3. Health check (no auth) — `GET /actuator/health`

```http
HTTP 200
{"status":"UP"}
```

## 4. Login — `POST /auth/login`

Request: `{"username":"admin","password":"admin123"}`

```http
HTTP 200
{"token":"eyJhbGciOiJIUzUxMiJ9...","type":"Bearer","expiresIn":3600}
```

Wrong password:

```http
HTTP 401
{"timestamp":"2026-12-01T23:15:11.613892172","status":401,"error":"Unauthorized","message":"Authentication failed","path":"/auth/login"}
```

## 5. Create one employee — `POST /api/v1/employees`

Request: `{"firstName":"Lucia","middleName":"Fernanda","paternalLastName":"Morales","maternalLastName":"Diaz","age":27,"gender":"FEMALE","birthDate":"10-03-1998","position":"QA Engineer"}`

```http
HTTP 201
[{"id":4,"firstName":"Lucia","middleName":"Fernanda","paternalLastName":"Morales","maternalLastName":"Diaz","age":27,"gender":"FEMALE","birthDate":"10-03-1998","position":"QA Engineer","createdAt":"2026-12-01T23:15:04","active":true}]
```

## 6. Create several employees — `POST /api/v1/employees`

Request: an array with Pedro Soto (DevOps Engineer) and Ana Vega (Frontend Developer).

```http
HTTP 201
[{"id":5,"firstName":"Pedro","middleName":null,"paternalLastName":"Soto","maternalLastName":null,"age":31,"gender":"MALE","birthDate":"05-07-1994","position":"DevOps Engineer","createdAt":"2026-12-01T23:15:05","active":true},{"id":6,"firstName":"Ana","middleName":null,"paternalLastName":"Vega","maternalLastName":"Campos","age":25,"gender":"FEMALE","birthDate":"19-11-2000","position":"Frontend Developer","createdAt":"2026-12-01T23:15:05","active":true}]
```

## 7. List employees — `GET /api/v1/employees`

```http
HTTP 200
[{"id":1,"firstName":"Carlos","middleName":"Andres","paternalLastName":"Ramirez","maternalLastName":"Lopez","age":34,"gender":"MALE","birthDate":"14-05-1991","position":"Backend Developer","createdAt":"2026-12-01T23:14:50","active":true},{"id":2,"firstName":"Mariana","middleName":null,"paternalLastName":"Gonzalez","maternalLastName":"Torres","age":29,"gender":"FEMALE","birthDate":"22-08-1996","position":"Full Stack Developer","createdAt":"2026-12-01T23:14:50","active":true},{"id":3,"firstName":"Diego","middleName":"Alejandro","paternalLastName":"Fernandez","maternalLastName":"Ruiz","age":41,"gender":"MALE","birthDate":"03-02-1984","position":"Tech Lead","createdAt":"2026-12-01T23:14:50","active":false},{"id":4,"firstName":"Lucia","middleName":"Fernanda","paternalLastName":"Morales","maternalLastName":"Diaz","age":27,"gender":"FEMALE","birthDate":"10-03-1998","position":"QA Engineer","createdAt":"2026-12-01T23:15:04","active":true},{"id":5,"firstName":"Pedro","middleName":null,"paternalLastName":"Soto","maternalLastName":null,"age":31,"gender":"MALE","birthDate":"05-07-1994","position":"DevOps Engineer","createdAt":"2026-12-01T23:15:05","active":true},{"id":6,"firstName":"Ana","middleName":null,"paternalLastName":"Vega","maternalLastName":"Campos","age":25,"gender":"FEMALE","birthDate":"19-11-2000","position":"Frontend Developer","createdAt":"2026-12-01T23:15:05","active":true}]
```

## 8. Get by id — `GET /api/v1/employees/1`

```http
HTTP 200
{"id":1,"firstName":"Carlos","middleName":"Andres","paternalLastName":"Ramirez","maternalLastName":"Lopez","age":34,"gender":"MALE","birthDate":"14-05-1991","position":"Backend Developer","createdAt":"2026-12-01T23:14:50","active":true}
```

## 9. Search — `GET /api/v1/employees/search?name=ram`

```http
HTTP 200
[{"id":1,"firstName":"Carlos","middleName":"Andres","paternalLastName":"Ramirez","maternalLastName":"Lopez","age":34,"gender":"MALE","birthDate":"14-05-1991","position":"Backend Developer","createdAt":"2026-12-01T23:14:50","active":true}]
```

## 10. Partial update — `PUT /api/v1/employees/4`

Request: `{"position":"Senior QA Engineer"}` (only the position changes; `createdAt` is untouched).

```http
HTTP 200
{"id":4,"firstName":"Lucia","middleName":"Fernanda","paternalLastName":"Morales","maternalLastName":"Diaz","age":27,"gender":"FEMALE","birthDate":"10-03-1998","position":"Senior QA Engineer","createdAt":"2026-12-01T23:15:04","active":true}
```

## 11. Delete — `DELETE /api/v1/employees/6`

```http
HTTP 204
(empty body)
```

## 12. Not found — `GET /api/v1/employees/999`

```http
HTTP 404
{"timestamp":"2026-12-01T23:15:05.881754655","status":404,"error":"Not Found","message":"Employee not found with id: 999","path":"/api/v1/employees/999"}
```

## 13. Validation error — `POST /api/v1/employees`

Request: `{"firstName":"","paternalLastName":"Morales","age":15,"birthDate":"10-03-2030","position":"QA Engineer"}`

```http
HTTP 400
{"timestamp":"2026-12-01T23:15:49.963919251","status":400,"error":"Bad Request","message":"birthDate: birthDate must be in the past; firstName: firstName is required; age: age must be at least 18","path":"/api/v1/employees"}
```

## 14. No token — `GET /api/v1/employees` (without Authorization header)

```http
HTTP 401
(empty body)
```

## 15. Swagger UI and OpenAPI docs

```http
GET /swagger-ui/index.html  -> HTTP 200
GET /v3/api-docs            -> HTTP 200
```
