package com.energy.user.security;

import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
	 @Value("${jwt.secret}")
	    private String secret;
	    
	    @Value("${jwt.expiration}")
	    private long expiration;
	    
	    private SecretKey getSigningKey() {
	        return Keys.hmacShaKeyFor(secret.getBytes()); // HS256 nécessite au moins 32 caractères
	    }

<<<<<<< HEAD
	    public String generateToken(String email, String role, Long userId, String nomComplet, Long zoneId, String zoneName, String siteName) {
	        return Jwts.builder()
	                .setSubject(email)
	                .claim("role",       role)
	                .claim("userId",     userId)
	                .claim("nomComplet", nomComplet)
	                .claim("zoneId",     zoneId)
	                .claim("zoneName",   zoneName)
	                .claim("siteName",   siteName)
=======
	    public String generateToken(String email, String role, Long zoneId, String siteName) {
	      
	        return Jwts.builder()
	                .setSubject(email)
	                .claim("role", role)
	                .claim("zoneId", zoneId)
	                .claim("siteName", siteName)
>>>>>>> origin/main
	                .setIssuedAt(new Date())
	                .setExpiration(new Date(System.currentTimeMillis() + expiration))
	                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
	                .compact();
	    }
	    public Long extractZoneId(String token) {
	        return extractClaim(token, claims -> {
	            Object val = claims.get("zoneId");
	            if (val == null) return null;
	            return ((Number) val).longValue();
	        });
	    }
	    public String extractSiteName(String token) {
	        return extractClaim(token, claims -> claims.get("siteName", String.class));
	    }

	    public String extractEmail(String token) {
	        return extractClaim(token, Claims::getSubject);
	    }

	    public String extractRole(String token) {
	        return extractClaim(token, claims -> claims.get("role", String.class));
	    }

	    public Date extractExpiration(String token) {
	        return extractClaim(token, Claims::getExpiration);
	    }

	    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
	        final Claims claims = extractAllClaims(token);
	        return claimsResolver.apply(claims);
	    }

	    private Claims extractAllClaims(String token) {
	        // utilise setSigningKey directement — compatible avec toutes les versions 0.11.x
	        return (Claims) Jwts.parserBuilder()
	                .setSigningKey(getSigningKey())
	                .build()
	                .parseClaimsJws(token) 	    
	                .getBody();
	    }

	    private Boolean isTokenExpired(String token) {
	        return extractExpiration(token).before(new Date());
	    }

	    public Boolean validateToken(String token) {
	        try {
	            return !isTokenExpired(token);
	        } catch (Exception e) {
	            return false;
	        }
	    }

	    public Boolean validateToken(String token, String email) {
	        final String extractedEmail = extractEmail(token);
	        return (extractedEmail.equals(email) && !isTokenExpired(token));
	    }

	    public String getEmailFromToken(String token) {
	        return extractEmail(token);
	    }

	    public String getRoleFromToken(String token) {
	        return extractRole(token);
	    }
	    public Long   getZoneIdFromToken(String token)    
	    { return extractZoneId(token);   }
	    public String getSiteNameFromToken(String token)  
	    { return extractSiteName(token); }
	}


