package com.petportal.common.web;

import com.petportal.common.exception.ForbiddenRoleException;
import com.petportal.common.exception.UnauthenticatedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import com.petportal.model.AppUser;
import com.petportal.repository.AppUserRepository;

/**
 * Identifies the acting demo user from the X-Demo-User header and enforces @AllowedRoles.
 * This is a demonstration role selector, not authentication.
 */
@Component
public class DemoUserInterceptor implements HandlerInterceptor {

    public static final String DEMO_USER_HEADER = "X-Demo-User";
    public static final String CURRENT_USER_ATTRIBUTE = "currentAppUser";

    private static final String MISSING_USER_MESSAGE = "Send the X-Demo-User header with a known user email.";
    private static final String FORBIDDEN_ROLE_MESSAGE = "Your role cannot perform this action.";

    private final AppUserRepository appUserRepository;

    public DemoUserInterceptor(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        AllowedRoles allowedRoles = findAllowedRoles(handlerMethod);
        if (allowedRoles == null) {
            return true;
        }

        String rawEmail = request.getHeader(DEMO_USER_HEADER);
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new UnauthenticatedException(MISSING_USER_MESSAGE);
        }

        AppUser user = appUserRepository.findByEmailIgnoreCase(rawEmail.trim())
                .orElseThrow(() -> new UnauthenticatedException(MISSING_USER_MESSAGE));

        boolean roleAllowed = Arrays.asList(allowedRoles.value()).contains(user.getRole());
        if (!roleAllowed) {
            throw new ForbiddenRoleException(FORBIDDEN_ROLE_MESSAGE);
        }

        request.setAttribute(CURRENT_USER_ATTRIBUTE, user);
        return true;
    }

    private AllowedRoles findAllowedRoles(HandlerMethod handlerMethod) {
        AllowedRoles methodAnnotation = AnnotatedElementUtils.findMergedAnnotation(
                handlerMethod.getMethod(), AllowedRoles.class);
        if (methodAnnotation != null) {
            return methodAnnotation;
        }
        return AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(), AllowedRoles.class);
    }
}
