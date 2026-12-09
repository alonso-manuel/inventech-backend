package pe.edu.inventech.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de la documentación de la API (Swagger UI en /swagger-ui.html).
 * Define el esquema "bearerAuth": en Swagger aparece el botón "Authorize", donde se pega
 * el token JWT obtenido en POST /api/auth/login para probar los demás endpoints.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Inventech API",
                version = "1.0",
                description = "API REST del sistema de gestión de inventario Inventech "
                        + "(Desarrollo de Aplicaciones Web I - Cibertec)"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
