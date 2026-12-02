package com.prueba.ProyectoAlquiler.security;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Clase S2
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtRequest {
    @Schema(description = "Nombre de la cuenta", example = "empleado.demo",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;
    @Schema(description = "Contraseña de la cuenta", format = "password",
            accessMode = Schema.AccessMode.WRITE_ONLY, requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
