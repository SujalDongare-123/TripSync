package com.tripsync.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService
{
    private final SecretKey signingKey;

    private final Long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") Long expirationMs)
    {
        byte[] keyBytes = Decoders.BASE64.decode(secret);

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);

        this.expirationMs = expirationMs;
    }

    public String generateToken(String email)
    {
        Date now = new Date();

        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token)
    {
    	Claims claims = extractClaims(token);
    	
    	if(claims.getExpiration() == null || !claims.getExpiration().after(new Date()))
    	{
    		throw new JwtException("Invalid expiration");
    	}
    	
        return claims.getSubject();
    }

    

    private Claims extractClaims(String token)
    {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getExpirationSeconds()
    {
        return expirationMs / 1000;
    }
}