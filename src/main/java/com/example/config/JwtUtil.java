package com.example.config;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.entity.Owner;
import com.example.repository.OwnerRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    //responsibility:
    //generate token
    //read token
    //verify token

    private final String SECRET= "veryveryveryveryverysecureandsecretkey";

    @Autowired
    private OwnerRepository ownerRepository;

    private Key getKey(){
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public String generateToken(String email){
        Owner owner= ownerRepository.findByEmail(email).orElseThrow(()-> new RuntimeException());
        return Jwts.builder()
                    .setSubject(email)
                    .claim("role", owner.getRole().name())
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis()+86400000))
                    .signWith(getKey(), SignatureAlgorithm.HS256)
                    .compact();
    }

    private Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractEmail(String token){
        return extractClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return extractClaims(token).get("role", String.class);
    }

    public boolean isTokenValid(String token) {
        try {
            extractClaims(token); // will throw if invalid
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    

}
