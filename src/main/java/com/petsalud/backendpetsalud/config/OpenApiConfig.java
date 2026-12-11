package com.petsalud.backendpetsalud.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Metadatos globales de la documentación OpenAPI (springdoc-openapi).
 * Swagger UI: /swagger-ui.html  |  Especificación JSON: /v3/api-docs
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Clínica Veterinaria PetSalud",
                version = "1.0.0",
                description = "Backend de PetSalud: gestión de citas, expedientes médicos, mascotas, productos, ventas y recompensas. "
                        + "Las respuestas incluyen enlaces HATEOAS (formato HAL) para navegar entre recursos. "
                        + "Para probar los endpoints protegidos, obtenga un token en POST /api/auth/login y use el botón Authorize.",
                contact = @Contact(name = "Giovanni Bencini", url = "https://github.com/Giobw"),
                license = @License(name = "Uso académico - Duoc UC")
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Servidor de desarrollo local")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER,
        description = "Token JWT obtenido en POST /api/auth/login. Se envía como Authorization: Bearer {token}."
)
public class OpenApiConfig {
}
