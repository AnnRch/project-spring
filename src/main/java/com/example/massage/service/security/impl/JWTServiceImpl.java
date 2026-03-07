package com.example.massage.service.security.impl;


import com.example.massage.service.model.User;
import com.example.massage.service.security.service.JWTService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.function.Function;

@Service
public class JWTServiceImpl implements JWTService {

    private String secretKey = "";

    Map<String, Object> claims = new HashMap<>();

    public JWTServiceImpl(){
        try{
            KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
            SecretKey secret = keyGen.generateKey();
            secretKey = Base64.getEncoder().encodeToString(secret.getEncoded());
            System.out.println("secretKey = " + secretKey);
        }catch (NoSuchAlgorithmException e){
            throw  new RuntimeException(e);
        }
    }

    public JWTServiceImpl(String secretKey){
        this.secretKey = secretKey;
    }

    @Override
    public String generateToken(User user) {

        System.out.println("from generate token :" + user.getName());
        claims.put("roles",user.getRole());

        String token = Jwts.builder()
                .claims(claims)
                .subject(user.getName())
                        .issuedAt(new Date(System.currentTimeMillis()))
                                .expiration(new Date(System.currentTimeMillis() + 60 * 60 * 300))
                                        .signWith(generateKey())
                                                .compact();

//
        System.out.println("token = " + token);
        return token;
    }

    @Override
    public String generateToken(UserDetails userDetails) {

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        claims.put("roles", roles);
        claims.put("sub",userDetails.getUsername());

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 60 * 60 * 300))
                .signWith(generateKey())
                .compact();
    }

    @Override
    public String extractUserName(String token) {

        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsTFunction) {
        final Claims claims = extractAllClaims(token);
        return claimsTFunction.apply(claims);
    }

    private Claims extractAllClaims(String token){

        return Jwts.parser()
                .verifyWith(generateKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();


    }

    private boolean isTokenExpired(String token){

        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token){

        return extractClaim(token, Claims::getExpiration);
    }

    @Override
    public boolean validateToken(String token, UserDetails userDetails) {
        final String userName = extractUserName(token);
        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private SecretKey generateKey(){
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }
}
