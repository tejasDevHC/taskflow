package com.taskflow.apigateway.filter.filterChain;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(1)
public class RequestIdFilter extends OncePerRequestFilter
{
    private static final String REQUEST_ID_HEADER = "X-Request-ID";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException
    {
        // generating a unique ID for the incoming specific request
        String requestId = UUID.randomUUID().toString();

        // Additing the ID available inside the current request
        request.setAttribute(REQUEST_ID_HEADER, requestId);

        // include the ID in the HTTP response header as well
        response.setHeader(REQUEST_ID_HEADER, requestId);

        // continue processing the request
        filterChain.doFilter(request, response);
    }
}
