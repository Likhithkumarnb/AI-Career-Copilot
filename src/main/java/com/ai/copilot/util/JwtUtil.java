package com.ai.copilot.util;

import com.ai.copilot.exception.CustomException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.concurrent.TimeUnit;


@Slf4j
@Component
public class JwtUtil {

	private static final String SECRET_KEY = "aicareercopilotdesignedforcareerguaidence"; // minimum 256 bits (32 characters for HS256)
	private static final Key SIGNING_KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());


	public Long getUserId(String token) {
		Claims claims = getClaims(token);
		return claims.get("userid", Long.class);
	}

	//6. validate user name in token and database, expDate
	public boolean validateToken(String token,String username) {
		String tokenUserName = getUsername(token);
		return (username.equals(tokenUserName) && !isTokenExp(token));
	}

	//5. Validate Exp Date
	public boolean isTokenExp(String token) {
		Date expDate = getExpDate(token);
		return expDate.before(new Date(System.currentTimeMillis()));
	}

	//4. Read subject/username
	public String getUsername(String token) {
		return getClaims(token).getSubject();
	}

	//3. Read Exp Date
	public Date getExpDate(String token) {
		return getClaims(token).getExpiration();
	}

	//2. Read Claims
	public Claims getClaims(String token) {
		try{
			return Jwts.parser()
					.setSigningKey(SIGNING_KEY)
					.parseClaimsJws(token)
					.getBody();
		} catch (ExpiredJwtException e) {
			throw new CustomException("JWT token has expired");
		} catch (SignatureException e) {
			throw new SignatureException("JWT signature exception");
		}
	}

	//1. Generate Token
	public String generateToken(String subject, Long userid)
	{
		return Jwts.builder()
				.claim("userid",userid)
				.setSubject(subject)
				.setIssuer("copilot")
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + TimeUnit.MILLISECONDS.toMillis(259200000)))
				.signWith(SignatureAlgorithm.HS256, SIGNING_KEY)
				.compact();
	}
	//1. Refresh Token
	public String generateRefreshToken(String subject, Long userid)
	{
		return Jwts.builder()
				.claim("userid",userid)
				.setSubject(subject)
				.setIssuer("copilot")
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + TimeUnit.MILLISECONDS.toMillis(604800000)))
				.signWith(SignatureAlgorithm.HS256, SIGNING_KEY)
				.compact();
	}
}
