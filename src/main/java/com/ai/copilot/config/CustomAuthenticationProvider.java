package com.ai.copilot.config;

import com.ai.copilot.entity.CustomUserDetails;
import com.ai.copilot.entity.UserAuthenticationPrincipal;
import com.ai.copilot.service.impl.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CustomAuthenticationProvider implements AuthenticationProvider {

    @Lazy
    @Autowired
    private UserServiceImpl userDetailsService;

    @Lazy
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        UserAuthenticationPrincipal principal = (UserAuthenticationPrincipal) authentication.getPrincipal();
        String email = principal.getEmail();
        String password = authentication.getCredentials().toString();

        // Perform authentication based on email or mobile number
        CustomUserDetails userDetails = null;
        if (!email.isEmpty()) {
            userDetails = userDetailsService.loadUserByUsername(email);
        }
        log.info("cap :{}",userDetails.getUserId() );
        checkPassword(userDetails,password);
        return authentication;
    }

    private void checkPassword(CustomUserDetails user, String rawPassword) {
        if(passwordEncoder.matches(rawPassword, user.getPassword())) {
            new UsernamePasswordAuthenticationToken(user,
                    user.getPassword());
        }
        else {
            throw new BadCredentialsException("otp value is incorrect");
        }
    }
    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}