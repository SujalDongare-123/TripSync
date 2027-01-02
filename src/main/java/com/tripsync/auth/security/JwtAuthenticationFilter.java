package com.tripsync.auth.security;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter
{
    private final JwtService jwtService;

    private final UserDetailsService userDetailService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException
    {
        String header = request.getHeader("Authorization");

        if (header != null
                && header.regionMatches(true, 0, "Bearer ", 0, 7)
                && SecurityContextHolder.getContext()
                        .getAuthentication() == null)
        {
            String token = header.substring(7).strip();

            if (!token.isEmpty())
            {
                authenticate(request, token);
            }
        }

        filterChain.doFilter(request, response);
    }

    private void authenticate(
            HttpServletRequest request,
            String token)
    {
        String email;

        try
        {
            email = jwtService.extractUsername(token);
        }
        catch (JwtException | IllegalArgumentException ex)
        {
            return;
        }

        if (email == null || email.isBlank())
        {
            return;
        }

        UserDetails user;

        try
        {
            user = userDetailService.loadUserByUsername(email);
        }
        catch (UsernameNotFoundException ex)
        {
            return;
        }

        if (!email.equals(user.getUsername())  || !user.isEnabled())
        {
            return;
        }

        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        user,
                        null,
                        user.getAuthorities()
                );

        authentication.setDetails( new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);
    }
}