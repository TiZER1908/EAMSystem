package ru.tizer1908.vkr.monitoring_service.security;

import io.jsonwebtoken.Claims;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import ru.tizer1908.vkr.monitoring_service.dto.UserDto;
import ru.tizer1908.vkr.monitoring_service.model.User;

@Service
public class JwtService {
	
	@Value("${jwt.secret}")
	private String secret;
	
	@Value("${jwt.expiration}")
	private long expiration;
	
	public String generateToken(UserDetails userDetails, UserDto user) {
		String role = userDetails.getAuthorities().iterator().next().getAuthority();
		return Jwts.builder()
				.subject(userDetails.getUsername())
				.claim("id", user.getId())
				.claim("role", role)
				.claim("lastName", user.getLastName())
	            .claim("firstName", user.getFirstName())
	            .claim("middleName", user.getMiddleName())
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(getSigningKey())
				.compact();
	}
	
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}
	
	public String extractRole(String token) {
	    return extractClaim(token, claims -> claims.get("role", String.class));
	}
	
	public boolean isTokenValid(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
	}
	
	private boolean isTokenExpired(String token) {
	    return extractExpiration(token).before(new Date());
	}
	
	public Date extractExpiration(String token) {
	    return extractClaim(token, Claims::getExpiration);
	}
	
	private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
	
	private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = Jwts.parser()
				.verifyWith((SecretKey) getSigningKey())
				.build().parseSignedClaims(token)
				.getPayload();
		return claimsResolver.apply(claims);
	}
}
