package com.security.api.security;
import java.io.IOException;
import java.util.Collections;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.security.api.common.constants.SecurityPackageConstant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JWTAuthFilter extends OncePerRequestFilter {

	@Autowired
	private JWTUtil jwtService;
	@Autowired
	private UserDetailServiceImpl userDetailservice;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader(SecurityPackageConstant.AUTH_HEADER);

		if (authHeader == null || !authHeader.startsWith(SecurityPackageConstant.AUTH_HEADER_STARTWITH)) {
			filterChain.doFilter(request, response);
			return;
		}

		String token = authHeader.substring(7);
		String username;
		try {
			username = jwtService.extractUsername(token);
		} catch (ExpiredJwtException e) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType(SecurityPackageConstant.CONTENT_TYPE);
			response.getWriter().write(SecurityPackageConstant.GET_WRITER_STRING);
			return;
		} catch (MalformedJwtException | SignatureException | IllegalArgumentException e) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.setContentType(SecurityPackageConstant.CONTENT_TYPE);
			response.getWriter().write(SecurityPackageConstant.GET_WRITER_INVALID_TOKEN_STRING);
			return;
		}
//		String username = jwtService.extractUsername(token);

		if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			UserDetails userDetails = userDetailservice.loadUserByUsername(username);
			if (jwtService.validateToken(token)) {
				/*
				 * UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new
				 * UsernamePasswordAuthenticationToken( userDetails, null,
				 * userDetails.getAuthorities());
				 * 
				 * SecurityContextHolder.getContext().setAuthentication(
				 * usernamePasswordAuthenticationToken);
				 */

				String role = jwtService.extractRole(token);
				SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);

				UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
						userDetails, null, Collections.singletonList(authority));

				SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
			}
		}
		filterChain.doFilter(request, response);
	}
	
}
