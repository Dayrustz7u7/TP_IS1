package ar.uba.fi.ingsoft1.todo_template.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.junit.jupiter.api.Test;
import org.springdoc.core.customizers.OpenApiCustomizer;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestOpenApiConfiguration {

    @Test
    void testCustomerGlobalHeaderOpenApiCustomizer() {
        // Mock OpenAPI object
        OpenAPI openApi = mock(OpenAPI.class);
        Paths paths = new Paths();
        var operation = new Operation();
        operation.setTags(Collections.singletonList("TestTag"));
        operation.setResponses(new ApiResponses());
        paths.addPathItem("/test", new io.swagger.v3.oas.models.PathItem().get(operation));
        when(openApi.getPaths()).thenReturn(paths);

        // Instantiate OpenApiConfiguration
        OpenApiConfiguration config = new OpenApiConfiguration();
        OpenApiCustomizer customizer = config.customerGlobalHeaderOpenApiCustomizer();

        // Apply customizer
        customizer.customise(openApi);

    }
}