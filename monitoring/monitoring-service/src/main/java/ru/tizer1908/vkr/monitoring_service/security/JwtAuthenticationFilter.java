package ru.tizer1908.vkr.monitoring_service.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
    	final String authHeader = request.getHeader("Authorization");
    	if( authHeader == null || !authHeader.startsWith("Bearer ")) {
    		filterChain.doFilter(request, response); 
    		return;
    	}
    	final String jwt = authHeader.substring(7);
    	String username = null;
    	String role = null;
    	try {
    		username = jwtService.extractUsername(jwt);
    		role = jwtService.extractRole(jwt);
    	}catch (Exception e) {
    		System.out.println("Ошибка валидации JWT: " + e.getMessage()); 
    	}
    	if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
    		UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                    username,
                    "",
                    List.of(new SimpleGrantedAuthority(role))
            );
    		if (jwtService.isTokenValid(jwt, userDetails)) {
    			UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
    					userDetails, 
    					null, 
    					userDetails.getAuthorities()
    			);
    			authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
    			SecurityContextHolder.getContext().setAuthentication(authToken);		
    		}
    	}
    	filterChain.doFilter(request, response);
    }
}
