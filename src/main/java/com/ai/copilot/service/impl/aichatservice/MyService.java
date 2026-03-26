package com.ai.copilot.service.impl.aichatservice;

import com.ai.copilot.entity.CustomUserDetails;
import com.ai.copilot.exception.UserIdNotFoundException;
import com.ai.copilot.repository.account.PublicUrlMappingRepository;
import com.ai.copilot.repository.account.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class MyService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PublicUrlMappingRepository publicUrlMappingRepository;
    public Long getUserIdFromAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null ){
            throw  new UserIdNotFoundException("user not authenticated");}
          if(  !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            throw new UserIdNotFoundException("user does not exist in context"); // or throw an exception, depending on your requirements
        }
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userDetails.getUserId();
    }
    public CustomUserDetails getUserFromAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            throw new UserIdNotFoundException("user does not exist in context");
        }
        return (CustomUserDetails) authentication.getPrincipal();
    }
}
