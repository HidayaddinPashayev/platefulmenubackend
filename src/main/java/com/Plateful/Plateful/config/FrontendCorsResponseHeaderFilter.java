package com.Plateful.Plateful.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Adds explicit CORS response headers so that browsers keep HttpOnly cookies when
 * making credentialed requests from the frontend.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FrontendCorsResponseHeaderFilter implements Filter {

    private final List<String> allowedOrigins;

    public FrontendCorsResponseHeaderFilter(Environment environment) {
        String[] configured = environment.getProperty("app.cors.allowed-origins", String[].class);
        if (configured == null || configured.length == 0) {
            this.allowedOrigins = List.of("http://localhost:3000");
        } else {
            this.allowedOrigins = Arrays.stream(configured)
                    .filter(StringUtils::hasText)
                    .map(String::trim)
                    .collect(Collectors.toList());
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String origin = httpRequest.getHeader("Origin");
        boolean allowedOrigin = origin != null && isAllowedOrigin(origin);

        if (allowedOrigin) {
            httpResponse.setHeader("Access-Control-Allow-Origin", origin);
            setOrAppendVary(httpResponse, "Origin");
            httpResponse.setHeader("Access-Control-Allow-Credentials", "true");
        }

        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            if (allowedOrigin) {
                httpResponse.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
                httpResponse.setHeader("Access-Control-Allow-Headers",
                        "Authorization,Content-Type,Accept,Origin,X-Requested-With");
                httpResponse.setStatus(HttpServletResponse.SC_OK);
            }
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isAllowedOrigin(String origin) {
        return allowedOrigins.stream().anyMatch(allowed -> allowed.equalsIgnoreCase(origin));
    }

    private void setOrAppendVary(HttpServletResponse response, String value) {
        String existing = response.getHeader("Vary");
        if (!StringUtils.hasText(existing)) {
            response.setHeader("Vary", value);
            return;
        }
        List<String> parts = Arrays.stream(existing.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
        if (parts.stream().noneMatch(part -> part.equalsIgnoreCase(value))) {
            parts.add(value);
            response.setHeader("Vary", String.join(", ", parts));
        }
    }
}


