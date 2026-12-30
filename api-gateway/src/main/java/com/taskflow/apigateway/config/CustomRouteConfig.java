package com.taskflow.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static com.taskflow.apigateway.filter.routeFilters.GatewayRequestHeaderFilter.addGatewaySourceHeader;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.rewritePath;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

@Configuration
public class CustomRouteConfig
{
    // External URL ( for testing ): GET http://localhost:8080/java-learning/api/tasks/123

    @Bean
    public RouterFunction<ServerResponse> taskJavaLearningRoute()
    {
        return route("task-java-learning-route")
                .GET("/java-learning/api/tasks/**", http())
                .filter(addGatewaySourceHeader())
                .before(uri("http://localhost:8083"))
                .before(rewritePath(
                        "/java-learning/(?<remaining>.*)",
                        "/${remaining}"
                ))
                .build();
    }
}
