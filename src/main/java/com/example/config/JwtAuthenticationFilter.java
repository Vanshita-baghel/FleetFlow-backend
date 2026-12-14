package com.example.config;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{

    @Autowired
    private JwtUtil jwtUtil;

    protected void doFilterInternal(HttpServletRequest request,
         HttpServletResponse response,
        FilterChain filterChain
    ) throws IOException, ServletException{

        System.out.println("JWT FILTER RUNNING");

        String authHeader= request.getHeader("Authorization");

        if(authHeader!=null && authHeader.startsWith("Bearer ") 
            && SecurityContextHolder.getContext().getAuthentication()==null){
            String token= authHeader.substring(7);
            try{
                if (!jwtUtil.isTokenValid(token)) {
                    throw new RuntimeException("Invalid token");
                }
                String email= jwtUtil.extractEmail(token);
                String role= jwtUtil.extractRole(token);
                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority("ROLE_" + role);

                UsernamePasswordAuthenticationToken authentication= new UsernamePasswordAuthenticationToken(email, null, List.of(authority));
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            catch(Exception e){
                System.out.println("JWT invalid");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            }
        }
        filterChain.doFilter(request, response);
    }

    
}
