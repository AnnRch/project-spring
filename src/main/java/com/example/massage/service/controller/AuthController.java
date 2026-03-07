package com.example.massage.service.controller;

import com.example.massage.service.repo.UserRepository;
import com.example.massage.service.security.AuthRequest;
import com.example.massage.service.security.service.JWTService;
import com.example.massage.service.service.impl.CustomDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/login")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomDetailService customDetailService;

    @PostMapping
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest){
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUserName(), authRequest.getPassword())
            );
        } catch (AuthenticationException e) {
            System.out.println("Authentication failed: " + e.getMessage());
            throw e;
        }

         UserDetails userDetails = customDetailService.loadUserByUsername(authRequest.getUserName());

         String token = jwtService.generateToken(userDetails);

         return ResponseEntity.ok(Map.of("token", token));
    }

    @GetMapping
    public String getInfo(){
        return "some info";
    }
}
