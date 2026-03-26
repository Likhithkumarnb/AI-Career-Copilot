package com.ai.copilot.controller;


import com.ai.copilot.dto.AIResponseDto;
import com.ai.copilot.dto.OptionDto;
import com.ai.copilot.entity.User;
import com.ai.copilot.repository.account.UserRepository;
import com.ai.copilot.service.UserService;
import com.ai.copilot.service.impl.aichatservice.MyService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("/professional")
@RestController
@Slf4j
public class DashboardController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private MyService myService;

    @PostMapping("/response")
    public ResponseEntity<?> addProfessionalResponse(@RequestBody List<OptionDto> optionDto) throws JsonProcessingException {
        Long userId = myService.getUserIdFromAuthentication();
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isPresent()){
            return userService.addResponse(optionDto , optionalUser.get());
        }
        return new ResponseEntity<>(new AIResponseDto("User not found."), HttpStatus.OK);
    }

    @GetMapping("/getAssessment")
    public ResponseEntity<?> getProfessional() {
        Long userId = myService.getUserIdFromAuthentication();
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isPresent()){
            return userService.getProfessionalId(optionalUser.get());
        }
        return new ResponseEntity<>(new AIResponseDto("User not found."), HttpStatus.OK);
    }
}
