package br.unitins.tp1.openapi;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.microprofile.openapi.OASFilter;
import org.eclipse.microprofile.openapi.models.OpenAPI;
import org.eclipse.microprofile.openapi.models.Operation;
import org.eclipse.microprofile.openapi.models.PathItem;
import org.eclipse.microprofile.openapi.models.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.models.security.SecurityScheme;

import io.quarkus.smallrye.openapi.OpenApiFilter;

@OpenApiFilter(stages = { OpenApiFilter.RunStage.BUILD })
public class RoleSecurityDocumentationFilter implements OASFilter {

    @Override
    public void filterOpenAPI(OpenAPI openAPI) {
        if (openAPI.getComponents() == null || openAPI.getPaths() == null
                || openAPI.getComponents().getSecuritySchemes() == null) {
            return;
        }

        Map<String, SecurityScheme> securitySchemes = openAPI.getComponents().getSecuritySchemes();
        for (PathItem pathItem : openAPI.getPaths().getPathItems().values()) {
            if (pathItem.getOperations() == null) {
                continue;
            }
            for (Operation operation : pathItem.getOperations().values()) {
                if (operation.getSecurity() == null) {
                    continue;
                }

                Set<String> requiredRoles = new LinkedHashSet<>();
                for (SecurityRequirement requirement : operation.getSecurity()) {
                    Map<String, List<String>> schemes = requirement.getSchemes();
                    if (schemes == null) {
                        continue;
                    }
                    for (Map.Entry<String, List<String>> schemeEntry : schemes.entrySet()) {
                        SecurityScheme scheme = securitySchemes.get(schemeEntry.getKey());
                        if (scheme != null && scheme.getType() == SecurityScheme.Type.HTTP
                                && schemeEntry.getValue() != null && !schemeEntry.getValue().isEmpty()) {
                            requiredRoles.addAll(schemeEntry.getValue());
                            requirement.addScheme(schemeEntry.getKey(), List.of());
                        }
                    }
                }
                if (!requiredRoles.isEmpty()) {
                    operation.addExtension("x-required-roles", List.copyOf(requiredRoles));
                }
            }
        }
    }
}
