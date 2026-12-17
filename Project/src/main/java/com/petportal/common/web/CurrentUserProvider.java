package com.petportal.common.web;

import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import com.petportal.model.AppUser;

/** Reads the acting demo user stored on the current HTTP request by DemoUserInterceptor. */
@Component
public class CurrentUserProvider {

    public Optional<AppUser> currentUser() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return Optional.empty();
        }
        Object value = attributes.getAttribute(DemoUserInterceptor.CURRENT_USER_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        return value instanceof AppUser user ? Optional.of(user) : Optional.empty();
    }
}
