package com.prueba.ProyectoAlquiler;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiDocumentationTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void servesSwaggerUiAndDocumentsTheApiContract() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());

        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags", hasSize(13)))
                .andExpect(jsonPath("$.paths.length()").value(26))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.components.schemas.JwtResponse.properties.access_token").exists())
                .andExpect(jsonPath("$.paths['/login'].post.security").doesNotExist())
                .andExpect(jsonPath("$.paths['/v1/clientes'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/v1/clientes'].post.responses['200']").doesNotExist())
                .andExpect(jsonPath("$.paths['/v1/clientes'].post.responses['201'].content"
                        + "['application/json'].schema['$ref']").value("#/components/schemas/ClienteDto"))
                .andExpect(jsonPath("$.paths['/v1/clientes/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/v1/clientes/{id}'].delete.responses['204'].content").doesNotExist())
                .andExpect(jsonPath("$.paths['/v1/clientes/{id}'].delete.responses['404']").exists());
    }
}
