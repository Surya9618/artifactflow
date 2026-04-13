package com.packageimport.backend.security;

import com.packageimport.backend.config.ApplicationProperties;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.ldap.userdetails.InetOrgPerson;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    private final ApplicationProperties properties;

    public CurrentUserService(ApplicationProperties properties) {
        this.properties = properties;
    }

    public AuthenticatedUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return new AuthenticatedUser("anonymous", "anonymous");
        }

        Object principal = authentication.getPrincipal();
        String fallbackName = authentication.getName();

        if (principal instanceof InetOrgPerson) {
            InetOrgPerson person = (InetOrgPerson) principal;
            String userId = firstNonBlank(
                    person.getAttributeValue(properties.getLdap().getUserIdAttribute()),
                    person.getUid(),
                    fallbackName
            );
            String username = firstNonBlank(
                    person.getAttributeValue(properties.getLdap().getDisplayNameAttribute()),
                    person.getCn() != null && person.getCn().length > 0 ? person.getCn()[0] : null,
                    fallbackName
            );
            return new AuthenticatedUser(userId, username);
        }

        return new AuthenticatedUser(fallbackName, fallbackName);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "unknown";
    }
}
