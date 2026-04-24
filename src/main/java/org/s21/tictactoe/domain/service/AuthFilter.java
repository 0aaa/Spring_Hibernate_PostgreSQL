package org.s21.tictactoe.domain.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;

public class AuthFilter extends GenericFilterBean {
    private final JwtProvider jwtProvider;
    private final JwtUtil jwtUtil;

    public AuthFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
        jwtUtil = new JwtUtil();
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {
        var httpResponse = (HttpServletResponse) servletResponse;
        var header = ((HttpServletRequest) servletRequest).getHeader("Authorization");
        if (header != null) {
            var bearer = header.split("Bearer ");
            if (bearer.length == 2 && jwtProvider.validateAccessToken(bearer[1])) {
                SecurityContextHolder.getContext().setAuthentication(jwtUtil
                        .getAuthentication(jwtProvider.retrieveClaims(bearer[1]).getPayload()));
                filterChain.doFilter(servletRequest, httpResponse);
                return;
            }
        }
        httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    }
}