# Documentación OpenAPI y navegación HATEOAS

## Cómo acceder
Con la aplicación en ejecución (`.\mvnw.cmd spring-boot:run`):

| Recurso | URL |
|---|---|
| Swagger UI (interfaz interactiva) | http://localhost:8080/swagger-ui.html |
| Especificación OpenAPI en JSON | http://localhost:8080/v3/api-docs |
| Especificación OpenAPI en YAML | http://localhost:8080/v3/api-docs.yaml |
| Raíz hipermedia de la API (requiere token) | http://localhost:8080/api |

Swagger UI y `/v3/api-docs` son públicos para poder explorarlos e importarlos en Postman. En un entorno de producción
conviene protegerlos o desactivarlos.

## Probar endpoints protegidos en Swagger UI
1. Abrir **Auth > POST /api/auth/login**, pulsar *Try it out* y ejecutar con un usuario de demostración
   (por ejemplo `admin@petsalud.cl` / `Admin123!`).
2. Copiar el valor de `token` de la respuesta.
3. Pulsar el botón **Authorize** (arriba a la derecha), pegar el token (sin la palabra Bearer) y confirmar.
4. Ejecutar cualquier endpoint: Swagger UI envía el header `Authorization: Bearer <token>`.

## Qué se documentó
- **Metadatos globales** en `config/OpenApiConfig`: título, versión, contacto, servidor y esquema de seguridad `bearerAuth` (JWT).
- **Controladores**: `@Tag` por recurso y, en cada método, `@Operation` (resumen y descripción de las reglas de negocio)
  y `@ApiResponses` (códigos 200/201/204/400/401/403/404/429 según corresponda), más `@Parameter` con ejemplos.
- **Modelos**: `@Schema` con descripción y ejemplo en las entidades y en los DTO de autenticación; los campos que asigna el
  sistema (id, fecha, total, relaciones) se marcan como solo lectura para que el ejemplo de la solicitud muestre únicamente
  lo que debe enviarse.

## HATEOAS (formato HAL)
Cada recurso se devuelve como `EntityModel` y cada colección como `CollectionModel`, con enlaces creados por un
`RepresentationModelAssembler` por entidad (paquete `hateoas`).

| Recurso | Enlaces principales |
|---|---|
| Cita | `self`, `citas`, `mascota`, `veterinario`, `expedientes-mascota`, `citas-mascota`, `agenda-veterinario`, `actualizar-estado`, `cancelar` |
| Expediente | `self`, `expedientes`, `mascota`, `veterinario`, `expedientes-mascota`, `citas-mascota` |
| Mascota | `self`, `propietario`, `mascotas-propietario`, `citas`, `expedientes`, `actualizar`, `eliminar` |
| Producto | `self`, `productos`, `categoria`, `actualizar`, `eliminar` |
| Venta | `self`, `ventas`, `cliente`, `ventas-cliente`, `producto` (uno por producto vendido) |
| Recompensa | `self`, `usuario`, `recompensas-usuario`, `eliminar` |
| Raíz `/api` | enlaces según el rol: productos, citas, expedientes, ventas, usuarios, recursos propios y documentación |

Las relaciones entre entidades ya no se serializan como objetos anidados (por ejemplo, una mascota no incluye su lista de
citas): se navegan mediante enlaces, lo que evita referencias circulares y respuestas gigantes.

Las operaciones de creación responden **201 Created** con el encabezado `Location` apuntando al nuevo recurso.

## Validación con Postman
1. Importar la especificación: *Import > Link* con `http://localhost:8080/v3/api-docs`.
2. Importar y ejecutar `docs/PetSalud-HATEOAS.postman_collection.json` con el Collection Runner (carpetas en orden).
   Valida los códigos de estado, la presencia de los enlaces y que los enlaces `self` y de relación se pueden seguir.

## Mantener la documentación actualizada
- La especificación se genera desde el código: al cambiar un controlador o una entidad, `/v3/api-docs` se actualiza solo.
- `DocumentacionHateoasTest` falla si desaparece un endpoint documentado o un enlace HATEOAS.
- Guardar `openapi.json` exportado en cada versión (por ejemplo `docs/openapi.json`) y revisar sus diferencias en cada pull request.

## Reportes y recordatorios (EFT)
| Endpoint | Rol | Qué hace |
|---|---|---|
| `GET /api/reportes/productos-mas-vendidos?limite=5` | ADMIN | Productos ordenados por unidades vendidas |
| `GET /api/reportes/reposicion-sugerida?umbral=5&meta=20` | ADMIN | Productos con stock bajo y unidades a pedir al proveedor |
| `POST /api/recordatorios/citas?horas=24` | VETERINARIO, ADMIN | Crea notificaciones de recordatorio para citas agendadas próximas |

Los tres documentan `200`, `400`, `401` y `403` con el esquema uniforme `ErrorRespuesta`. La carpeta 9 de la colección de
Postman valida estos endpoints y las reglas del expediente (registro completo, sin tratamiento y cliente sin permiso).

