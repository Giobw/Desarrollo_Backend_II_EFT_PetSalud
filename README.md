# Backend Clínica PetSalud: microservicios, seguridad, pruebas, OpenAPI y HATEOAS

Backend Spring Boot 3.3 / Java 17 / MySQL con autenticación JWT, autorización por roles, pruebas automatizadas
(JUnit 5, Mockito y JaCoCo), documentación OpenAPI (Swagger UI) y enlaces HATEOAS para navegar entre recursos.

- **Asignatura:** Desarrollo Backend II (PBY2202)
- **Actividad:** Evaluación Final Transversal (EFT, semana 9): integración de microservicios, seguridad, pruebas y documentación
- **Autor:** Giovanni Bencini

## Entrega EFT S9

| Entregable | Ubicación |
|---|---|
| **Video de la presentación (Kaltura, 9:36)** | [`docs/EFT_S9_Video_Giovanni_Bencini.mp4`](docs/EFT_S9_Video_Giovanni_Bencini.mp4) |
| **Informe en PDF** | [`EFT_S9_Informe_PetSalud_Giovanni_Bencini.pdf`](EFT_S9_Informe_PetSalud_Giovanni_Bencini.pdf) |
| Código fuente | [`src/main`](src/main) |
| Pruebas (185, 0 fallos, cobertura JaCoCo 86 %) | [`src/test`](src/test) |
| Documentación OpenAPI y colecciones de Postman | [`docs/`](docs) |

## Contenido

1. [Roles](#roles)
2. [Requisitos y ejecución](#requisitos-y-ejecución)
3. [Uso de la API](#uso-de-la-api)
4. [Documentación OpenAPI y HATEOAS](#documentación-openapi-y-hateoas)
5. [Medidas de seguridad](#medidas-de-seguridad)
6. [Pruebas unitarias y de integración](#pruebas-unitarias-y-de-integración)
7. [Estructura del proyecto](#estructura-del-proyecto)

## Roles

| Rol | Alcance |
|---|---|
| CLIENTE | Sus propios datos, mascotas, citas, expedientes, notificaciones y recompensas |
| VETERINARIO | Atiende citas y registra expedientes clínicos; gestiona inventario y notificaciones; puede enviar recordatorios |
| ADMIN | Todo lo anterior, más gestión de usuarios, eliminaciones, ventas globales y reportes de gestión |

## Requisitos y ejecución

Requisitos: Java 17 o superior, Docker Desktop (solo para ejecutar la aplicación) y Postman (opcional).

1. Levantar MySQL con Docker (el ejemplo publica el puerto 3307 porque el 3306 puede estar ocupado):
   ```
   docker run --name petsalud-mysql -e MYSQL_ROOT_PASSWORD=root123 -e MYSQL_DATABASE=petsalud_db -p 3307:3306 -d mysql:8
   ```
2. Revisar en `src/main/resources/application.properties` que el puerto de `spring.datasource.url` coincida con el
   del contenedor (3307 en el ejemplo). La opción `allowPublicKeyRetrieval=true` es necesaria en local con MySQL 8 sin SSL.
3. Definir las variables de entorno y ejecutar (PowerShell):
   ```
   $env:DB_PASSWORD="root123"
   .\mvnw.cmd spring-boot:run
   ```
   Variables disponibles: `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` (Base64, mínimo 256 bits) y `JWT_EXPIRATION_MS`.
   Hay un secreto por defecto solo para desarrollo.

> **Si ya tenías la base de datos de una versión anterior** (roles EMPLEADO y GERENTE), bórrala una vez para que se
> cree con los roles actuales: `docker exec -it petsalud-mysql mysql -uroot -p -e "DROP DATABASE petsalud_db;"` y
> vuelve a ejecutar la aplicación (la base se crea sola con `createDatabaseIfNotExist=true` y se cargan los usuarios demo).

Usuarios de demostración (solo desarrollo, `app.seed-demo-users`):

| Correo | Contraseña | Rol |
|---|---|---|
| admin@petsalud.cl | Admin123! | ADMIN |
| veterinario@petsalud.cl | Veterinario123! | VETERINARIO |
| cliente@petsalud.cl | Cliente123! | CLIENTE |

## Uso de la API

- `POST /api/auth/registro`: crea un usuario CLIENTE (el rol nunca se toma del cuerpo de la solicitud).
- `POST /api/auth/login`: devuelve `{ token, tipo: "Bearer", expiraEnMs, email, rol }`.
- Resto de la API (`/api/usuarios`, `/api/mascotas`, `/api/citas`, `/api/expedientes`, `/api/productos`,
  `/api/ventas`, `/api/notificaciones`, `/api/recompensas`, `/api/reportes`, `/api/recordatorios`): requiere el header
  `Authorization: Bearer {token}`.

### Funciones de gestión del caso

| Necesidad del caso | Cómo se resuelve |
|---|---|
| Citas sin choques de horario | `POST /api/citas` rechaza fechas pasadas y veterinarios ocupados |
| Historial médico digital | `POST /api/expedientes` exige descripción, diagnóstico y tratamiento; solo lo registra un VETERINARIO |
| Control de stock en tiempo real | `POST /api/ventas` descuenta stock y no guarda nada si algún producto está agotado |
| Pedidos a proveedores con stock bajo | `GET /api/reportes/reposicion-sugerida?umbral=5&meta=20` (ADMIN) calcula cuántas unidades pedir |
| Reporte de productos más demandados | `GET /api/reportes/productos-mas-vendidos?limite=5` (ADMIN) |
| Puntos por compras | Cada venta suma 1 punto por cada $1.000 de forma automática (`/api/recompensas/usuario/{id}`) |
| Recordatorios de controles | `POST /api/recordatorios/citas?horas=24` (VETERINARIO, ADMIN) notifica a los dueños de citas próximas |

En `docs/` hay una colección de Postman con pruebas de autenticación, roles, token alterado, SQL Injection, XSS y CSRF.

## Documentación OpenAPI y HATEOAS

Con la aplicación en ejecución:

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Especificación OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Raíz hipermedia (requiere token) | http://localhost:8080/api |

- Todos los endpoints están documentados con `@Tag`, `@Operation`, `@ApiResponses` y ejemplos (`springdoc-openapi` 2.6.0).
- Las respuestas de Cita, Expediente, Mascota, Producto, Venta y Recompensa son `EntityModel` / `CollectionModel`
  (HAL) con enlaces como `self`, `mascota`, `veterinario`, `expedientes-mascota` o `actualizar-estado`.
- Las creaciones responden `201 Created` con el encabezado `Location`.
- Swagger UI incluye el botón **Authorize** para probar los endpoints protegidos con el token JWT.

Guía completa en [`docs/OPENAPI.md`](docs/OPENAPI.md). Colección de Postman con validación de enlaces:
`docs/PetSalud-HATEOAS.postman_collection.json`.

## Medidas de seguridad

- Contraseñas con BCrypt; JWT firmado con HS256, secreto externo y expiración de 1 hora.
- Sesión sin estado (STATELESS) y filtro que valida el token en cada solicitud.
- `@PreAuthorize` en todos los endpoints, más reglas de propiedad para que un cliente solo acceda a sus datos.
- Bloqueo temporal tras 5 intentos de login fallidos y registro de auditoría (`SEGURIDAD_AUDITORIA`).
- Validación de entrada, escape de HTML contra XSS (conserva tildes), consultas parametrizadas con JPA
  y cabeceras CSP, X-Frame-Options y nosniff.
- CSRF deshabilitado de forma deliberada: la identidad viaja en el header `Authorization`, no en cookies.

## Pruebas unitarias y de integración

Para ejecutarlas **no hace falta MySQL ni Docker**: el perfil `test` usa una base H2 en memoria.

```
.\mvnw.cmd test
```

- Resultados por clase: `target/surefire-reports/`
- Cobertura (HTML): `target/site/jacoco/index.html`

| Resumen | Valor |
|---|---|
| Pruebas | 185 pruebas, 0 fallos y 0 errores: servicios, entidades, seguridad, documentación y HATEOAS (ver `target/surefire-reports/`) |
| Cobertura | JaCoCo: 86 % de instrucciones y 79 % de ramas; seguridad 98 %, servicios 86 % (abrir `target/site/jacoco/index.html`) |
| Postman | Validación de enlaces y flujo completo: 141 pruebas pasadas; seguridad: 17 pruebas pasadas |

Qué valida cada paquete de pruebas:

| Paquete | Pruebas |
|---|---|
| `service` | Reglas de negocio de Cita, ExpedienteMedico, Mascota, Producto, Venta y Usuario con repositorios simulados (Mockito) |
| `entity` | Construcción de las entidades, relaciones y consistencia de datos |
| `security` | JwtUtil, UsuarioDetails, SeguridadService, LoginAttemptService y, de punta a punta, login, JWT y autorización por rol (MockMvc + H2) |

El detalle del diseño de las pruebas, la convención de nombres y cómo leer los reportes está en
[`docs/PRUEBAS.md`](docs/PRUEBAS.md).

## Estructura del proyecto

```
src/main/java/com/petsalud/backendpetsalud
├── config        Usuarios de demostración y metadatos OpenAPI
├── controller    Endpoints REST protegidos con @PreAuthorize
├── dto           Objetos de entrada y salida (login, registro, usuario)
├── entity        Entidades JPA
├── exception     Manejo centralizado de errores
├── hateoas       Assemblers que agregan los enlaces HATEOAS a cada recurso
├── repository    Repositorios Spring Data
├── security      JWT, filtro, reglas de propiedad y monitoreo de intentos
└── service       Lógica de negocio
src/test          Pruebas unitarias y de integración (JUnit 5, Mockito, MockMvc)
docs              Video de la presentación, colecciones de Postman, guía de pruebas (PRUEBAS.md) y guía OpenAPI/HATEOAS (OPENAPI.md)
```
