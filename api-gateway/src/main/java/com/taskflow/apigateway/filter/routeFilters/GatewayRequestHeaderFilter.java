package com.taskflow.apigateway.filter.routeFilters;

import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

public class GatewayRequestHeaderFilter
{
    public static HandlerFilterFunction<ServerResponse, ServerResponse> addGatewaySourceHeader()
    {
        return (request, next) -> {

            // Create a modified copy of the incoming request
            ServerRequest modifiedRequest = ServerRequest.from(request)
                    .header("X-Gateway-Source", "TaskFlow-Gateway")
                    .build();

            ServerResponse response =  next.handle(modifiedRequest);

            return ServerResponse.from(response)
                    .header("X-Processed-By", "TaskFlow-Gateway")
                    .build();
        };
    }
}
