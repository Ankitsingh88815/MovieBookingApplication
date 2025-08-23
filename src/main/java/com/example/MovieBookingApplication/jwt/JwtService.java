package com.example.MovieBookingApplication.jwt;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cglib.core.internal.Function;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;


@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String securityKey;
	
	@Value("${jwt.expiration}")
	private Long jwtexpiration;
	
	public String extractUsername(String jwtToken) {
		
		return extractClaim(jwtToken, Claims::getSubject);
	}
	
	public <T> T extractClaim(String jwtToken, Function<Claims, T> claimResolver) {
		final Claims claims = extractAllClaims(jwtToken);
		return claimResolver.apply(claims);
	}
	
	public Claims extractAllClaims(String jwtToken) {
		try {
    return Jwts.parser()
            .verifyWith(getSignInKey())
            .build()
            .parseSignedClaims(jwtToken)
            .getPayload();
		} catch (JwtException ex) {
    		throw new RuntimeException("Invalid JWT Token: " + ex.getMessage());
}

		// return Jwts
		// 		.parser()
		// 		.verifyWith(getSignInKey())
		// 		.build()
		// 		.parseSignedClaims(jwtToken)
		// 		.getPayload();
	}
	
	public SecretKey getSignInKey() {
		return Keys.hmacShaKeyFor(securityKey.getBytes());
	}
	
	public String generateToken(UserDetails userDetails) {
		return generateToken(new HashMap<>(), userDetails);
	}
	
	public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails ) {
		return Jwts
				.builder()
				.claims(extraClaims)
				.subject(userDetails.getUsername())
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + jwtexpiration*1000))
				.signWith(getSignInKey())
				.compact();
	}
	
	public boolean isTokenValid(String jwtToken, UserDetails userDetails) {
		final String username = extractUsername(jwtToken);
		return (userDetails.getUsername().equals(username) && !isTokenExpired(jwtToken));
		
	}
	
	public boolean isTokenExpired(String jwtToken) {
		return extractExpiration(jwtToken).before(new Date());
	}
	
	public Date extractExpiration(String jwtToken) {
		return  extractClaim(jwtToken, Claims::getExpiration);
	}
	
	
	
	
}
