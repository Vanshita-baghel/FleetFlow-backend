package com.example.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.entity.Owner;
import com.example.repository.OwnerRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler{

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        OAuth2User oauthUser= (OAuth2User)authentication.getPrincipal();
        String email= oauthUser.getAttribute("email");

        String token= jwtUtil.generateToken(email);

        System.out.println(token);

        String name= oauthUser.getAttribute("name");
        Owner owner= ownerRepository.findByEmail(email).orElse(null);

        if(owner==null){
            //means owner doesnt exists
            //go to setup-profile for companyName, phoneNUmber
            System.out.println("user doesnt exists");
            owner= new Owner();
            owner.setEmail(email);
            owner.setName(name);
            owner.setProfileComplete(false);

            ownerRepository.save(owner);

            response.sendRedirect("http://localhost:5173/setup-profile?token="+token);

        }
        else{
            //means owner exists in database
            System.out.println("user exists in the system");
            if(owner.isProfileComplete()){
                response.sendRedirect("http://localhost:5173/oauth-success?token="+token);
            }
            else{
                response.sendRedirect("http://localhost:5173/setup-profile?token="+token);
            }
        }
    }
    
}
