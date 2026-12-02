package com.prueba.ProyectoAlquiler.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static io.swagger.v3.oas.models.PathItem.HttpMethod.*;

@Configuration
public class OpenApiConfig {
    private static final String JWT = "bearerAuth";

    @Bean
    OpenAPI lucyApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Alquiler de Vestimentas Lucy")
                        .version("v1")
                        .description("Inicia sesión con POST /login. Copia el valor de access_token y pégalo "
                                + "en Authorize para probar los recursos protegidos."))
                .components(new Components().addSecuritySchemes(JWT, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }

    @Bean
    OpenApiCustomizer documentApiResponses() {
        return api -> api.getPaths().forEach((path, item) ->
                item.readOperationsMap().forEach((method, operation) -> {
                    describeResponse(operation, "500", "Error interno del servidor");

                    if (path.equals("/login")) {
                        describeResponse(operation, "400", "Solicitud JSON inválida");
                        describeResponse(operation, "401", "Credenciales inválidas o cuenta deshabilitada");
                        return;
                    }

                    operation.addSecurityItem(new SecurityRequirement().addList(JWT));
                    describeResponse(operation, "401", "JWT ausente, inválido o vencido");
                    describeResponse(operation, "403", "La cuenta no tiene permiso para esta operación");

                    boolean receivesBody = method == POST || method == PUT;
                    boolean receivesId = path.endsWith("/{id}");
                    if (receivesBody || receivesId) {
                        describeResponse(operation, "400", "Datos de entrada inválidos");
                    }
                    if (receivesId || path.equals("/v1/empleados/me")) {
                        String message = receivesId ? "Registro no encontrado"
                                : "La cuenta no tiene una ficha de empleado vinculada";
                        describeResponse(operation, "404", message);
                    }
                    if (receivesBody || method == DELETE) {
                        describeResponse(operation, "409", "La operación incumple una restricción de datos");
                    }
                }));
    }

    private static void describeResponse(Operation operation, String code, String description) {
        operation.getResponses().putIfAbsent(code, new ApiResponse().description(description));
    }
}
