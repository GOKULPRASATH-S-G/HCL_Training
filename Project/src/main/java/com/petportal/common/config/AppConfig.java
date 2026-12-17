package com.petportal.common.config;

import com.petportal.common.web.AllowedRoles;
import com.petportal.common.web.DemoUserInterceptor;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import java.time.Clock;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/** Application-wide beans, CORS policy (NFR-03), demo role interceptor, and OpenAPI header customization. */
@Configuration
public class AppConfig implements WebMvcConfigurer {

    private static final String DEMO_USER_HEADER_DESCRIPTION =
            "User email: "
                    + "admin@petportal.local (ADMIN), "
                    + "staff@petportal.local (SHELTER_STAFF), "
                    + "vet@petportal.local (VETERINARIAN), "
                    + "asha@example.com (ADOPTER).";

    private final String allowedOrigin;
    private final DemoUserInterceptor demoUserInterceptor;

    public AppConfig(@Value("${app.cors.allowed-origin}") String allowedOrigin,
            DemoUserInterceptor demoUserInterceptor) {
        this.allowedOrigin = allowedOrigin;
        this.demoUserInterceptor = demoUserInterceptor;
    }

    /** UTC clock, injected wherever "now" is needed so tests can control time. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public OpenApiCustomizer demoUserHeaderCustomizer(
            @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping) {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            Set<String> protectedOperations = findProtectedOperations(handlerMapping);
            openApi.getPaths().forEach((path, pathItem) ->
                    pathItem.readOperationsMap().forEach((httpMethod, operation) -> {
                        if (protectedOperations.contains(httpMethod.name() + " " + path)) {
                            addDemoUserHeader(operation);
                        }
                    }));
        };
    }

    private Set<String> findProtectedOperations(RequestMappingHandlerMapping handlerMapping) {
        Set<String> keys = new HashSet<>();
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMapping.getHandlerMethods().entrySet()) {
            HandlerMethod method = entry.getValue();
            boolean hasRoleAnnotation = AnnotatedElementUtils.hasAnnotation(method.getMethod(), AllowedRoles.class)
                    || AnnotatedElementUtils.hasAnnotation(method.getBeanType(), AllowedRoles.class);
            if (!hasRoleAnnotation) {
                continue;
            }
            RequestMappingInfo info = entry.getKey();
            for (String pattern : info.getPatternValues()) {
                for (RequestMethod httpMethod : info.getMethodsCondition().getMethods()) {
                    keys.add(httpMethod.name() + " " + pattern);
                }
            }
        }
        return keys;
    }

    private void addDemoUserHeader(Operation operation) {
        boolean alreadyPresent = operation.getParameters() != null
                && operation.getParameters().stream()
                .anyMatch(param -> DemoUserInterceptor.DEMO_USER_HEADER.equalsIgnoreCase(param.getName()));
        if (alreadyPresent) {
            return;
        }
        operation.addParametersItem(new Parameter()
                .in("header")
                .name(DemoUserInterceptor.DEMO_USER_HEADER)
                .required(true)
                .schema(new StringSchema())
                .description(DEMO_USER_HEADER_DESCRIPTION));
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigin)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(demoUserInterceptor)
                .addPathPatterns("/api/**");
    }
}
