package com.example.tips.tipsplit.security;

import java.io.IOException;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(1)
public class ManagerKeyFilter implements Filter {
    private final String managerKey = System.getenv("MANAGER_KEY");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) req;
        if (r.getRequestURI().startsWith("/api/admin/")) {
            String header = r.getHeader("X-Manager-Key");
            if (managerKey == null || managerKey.isBlank() || header == null || !header.equals(managerKey)) {
                ((HttpServletResponse) res).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid manager key");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
