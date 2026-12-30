package com.taskflow.authservice.config;

import io.jsonwebtoken.Jwts;
import org.springframework.context.annotation.Configuration;

import java.security.interfaces.RSAPrivateKey;

@Configuration
public class JwtTokenProvider
{
    private final RSAPrivateKey rsaPrivateKey;

    public JwtTokenProvider(RSAPrivateKey rsaPrivateKey)
    {
        this.rsaPrivateKey = rsaPrivateKey;
    }

    public String signToken(
            java.util.Map<String, Object> claims,
            String userEmail,
            java.util.Date issuedAt,
            java.util.Date expiration
    )
    {
        return Jwts.builder()
                .claims(claims)
                .subject(userEmail)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .issuer("taskflow-auth-service")
                .signWith(rsaPrivateKey, Jwts.SIG.RS256)
                .compact();
    }
}
