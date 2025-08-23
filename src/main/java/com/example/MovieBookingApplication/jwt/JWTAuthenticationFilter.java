package com.example.MovieBookingApplication.jwt;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.MovieBookingApplication.Entity.User;
import com.example.MovieBookingApplication.Repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private JwtService jwtService;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		
		final String authHeader = request.getHeader("Authorization");
		final String jwtToken;
		final String username;
		
		if(authHeader == null || !authHeader.startsWith("Bearer")) {
			filterChain.doFilter(request,response);
			return;
		}
		//Extract the jwt token from the header
		
		jwtToken = authHeader.substring(7);
		username = jwtService.extractUsername(jwtToken);
		
		//check if we have a username and no authentication exist yet
		if(username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			
			User userdetails = userRepository.findByUsername(username)
					.orElseThrow(()->new RuntimeException("User not found"));
			System.out.println("user is found");
			// validate the token
			if(jwtService.isTokenValid(jwtToken,userdetails)) {
				//create the authentication with the user role
				System.out.println("now in the if condition istokenvalid");
				List<SimpleGrantedAuthority> authorities = userdetails.getRole().stream()
						.map(SimpleGrantedAuthority::new)
						.collect(Collectors.toList());
				// UsernamePasswordAuthenticationToken authToken = 
				// 		new UsernamePasswordAuthenticationToken(username, authorities);
				System.out.println("3");
				UsernamePasswordAuthenticationToken authToken =
    				new UsernamePasswordAuthenticationToken(
        				username, // principal (can be your UserDetails object)
        		null,     // credentials (we don’t need password here)
        				authorities // granted authorities (roles)
   					);
				System.out.println("4");
				//set authentication details 
				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				System.out.println("5");
				// update the security context with authentication 
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}System.out.println("6");
		} 
		filterChain.doFilter(request, response);
	}
	
}
