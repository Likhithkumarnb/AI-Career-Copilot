package com.ai.copilot.filter;


import com.ai.copilot.entity.CustomUserDetails;
import com.ai.copilot.service.impl.UserServiceImpl;
import com.ai.copilot.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class SecurityFilter extends OncePerRequestFilter {
	@Autowired
	private JwtUtil util;

	@Lazy
	@Autowired
	private UserServiceImpl userDetailsService;
	
	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain)
			throws ServletException, IOException
	{
		//1. read token from Auth head
		try {
			String token = request.getHeader("Authorization");

			if(token!=null) {
				//do validation
				String username = util.getUsername(token);

				//username should not be empty, conext-auth must be empty
				if(username!=null &&
						SecurityContextHolder.getContext()
								.getAuthentication() ==null )
				{
					CustomUserDetails usr = null;
					boolean isEmail=username.contains("@");
					if(isEmail) {
						usr = (CustomUserDetails) userDetailsService.loadUserByUsername(username);
					}
					//validate token
					boolean isValid = util.validateToken(token, usr.getUsername());
					if(isValid) {
						UsernamePasswordAuthenticationToken authToken =
								new UsernamePasswordAuthenticationToken(
										usr, usr.getPassword());

						authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
						//final object stored in SecurityContext with SurveyUser Details(un,pwd)
						SecurityContextHolder.getContext().setAuthentication(authToken);
					}
				}
			}
			filterChain.doFilter(request, response);
		}
		catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("JWT String argument cannot be null or empty");
		}
    }
}