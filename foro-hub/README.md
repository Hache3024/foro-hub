# ForoHub API

API REST para gestionar tópicos de un foro. Incluye persistencia con SQLite (vía Spring Data JPA) y autenticación con JWT para proteger los endpoints.

## Tecnologías

- Java 17
- Spring Boot 4
- Spring Web
- Spring Data JPA (Hibernate)
- SQLite
- Spring Security + JWT (Auth0 `java-jwt`)

## Arquitectura

Arquitectura multicapa, organizada por paquetes:

- `com.hache.demo.topico.controller`: controllers REST (`/topicos`)
- `com.hache.demo.topico.service`: lógica de negocio (validaciones, duplicados, etc.)
- `com.hache.demo.topico.repository`: acceso a datos (`JpaRepository`)
- `com.hache.demo.topico.domain`: entidades JPA y enums
- `com.hache.demo.topico.dto`: DTOs (records) de request/response
- `com.hache.demo.infra`: manejo centralizado de errores (exception handler)
- `com.hache.demo.infra.security`: seguridad (login, JWT, filtro, configuración)

## Reglas de negocio implementadas

- Todos los campos son obligatorios para crear/actualizar un tópico.
- No se permiten tópicos duplicados con el mismo `titulo` y `mensaje`.
- `fechaCreacion` y `status` se asignan automáticamente al crear:
  - `fechaCreacion`: timestamp actual
  - `status`: `ABIERTO`

## Configuración

El proyecto usa un archivo SQLite local llamado `foro-hub.db` (se genera automáticamente y está ignorado por git).

Propiedades relevantes en `src/main/resources/application.properties`:

- `spring.datasource.url=jdbc:sqlite:foro-hub.db`
- `jwt.secret` (se recomienda setear vía variable de entorno `JWT_SECRET`)
- `jwt.expiration` en minutos (se recomienda setear vía variable de entorno `JWT_EXPIRATION`)

Variables de entorno opcionales:

- `JWT_SECRET`: secreto para firmar tokens (por defecto: `dev-secret-change-me`)
- `JWT_EXPIRATION`: expiración en minutos (por defecto: `120`)

## Cómo correrlo

### Requisitos

- Java 17

### Ejecutar tests

```bash
./mvnw test
```

### Levantar la API

```bash
./mvnw spring-boot:run
```

Por defecto levanta en `http://localhost:8080`.

## Autenticación (JWT)

1) Generar token en `POST /login` enviando `login` y `clave`.
2) Enviar el token en cada request protegida con header:

`Authorization: Bearer <TOKEN>`

Usuario inicial (en memoria):

- `login`: `admin`
- `clave`: `admin`

Ejemplo para obtener token:

```bash
curl -i -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"login":"admin","clave":"admin"}'
```

Respuesta:

```json
{ "token": "..." }
```

## Endpoints

Todos los endpoints de `/topicos/**` requieren JWT válido.

### Login

- `POST /login` (público)

Body:

```json
{ "login": "admin", "clave": "admin" }
```

### Tópicos

- `POST /topicos` (creación)

Body:

```json
{ "titulo": "Mi titulo", "mensaje": "Mi mensaje", "autor": "Yo", "curso": "Spring" }
```

- `GET /topicos/{id}` (detalle)

- `PUT /topicos/{id}` (actualización; todos los campos obligatorios)

Body:

```json
{ "titulo": "Nuevo titulo", "mensaje": "Nuevo mensaje", "autor": "Yo", "curso": "Spring" }
```

- `DELETE /topicos/{id}` (eliminación)

Ejemplo con token para consultar un tópico:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/login -H "Content-Type: application/json" \
  -d '{"login":"admin","clave":"admin"}' | sed -n 's/.*"token":"\\([^"]*\\)".*/\\1/p')

curl -i http://localhost:8080/topicos/1 -H "Authorization: Bearer $TOKEN"
```

## Códigos de respuesta (resumen)

- `201 Created`: tópico creado
- `200 OK`: consulta/actualización exitosa
- `204 No Content`: eliminación exitosa
- `400 Bad Request`: validación (campos faltantes o `id` inválido)
- `401 Unauthorized`: falta token o token inválido/expirado
- `404 Not Found`: tópico no existe
- `409 Conflict`: tópico duplicado (`titulo` + `mensaje`)

## Autor

Hugo Ramirez

