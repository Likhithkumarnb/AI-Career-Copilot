package com.ai.copilot.controller;

import com.ai.copilot.dto.AIResponseDto;
import com.ai.copilot.dto.LoginDto;
import com.ai.copilot.dto.SignUpDto;
import com.ai.copilot.entity.User;
import com.ai.copilot.repository.account.UserRepository;
import com.ai.copilot.service.UserService;
import com.ai.copilot.service.impl.aichatservice.MyService;
import com.ai.copilot.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@RestController
@Slf4j
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private JwtUtil util;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;

    @GetMapping("/jwttoken")
    public ResponseEntity<?> generateToken(@RequestParam Long userId){
        Optional<User> user = userRepository.findById(userId);
        String token = util.generateToken(user.get().getEmail(),userId);
        return new ResponseEntity<>(new AIResponseDto(token), HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginToAccount(@RequestBody LoginDto loginDto){
        return userService.loginWithEmail(loginDto);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signUpToAccount( @RequestParam("email") String email,
                                              @RequestParam("password") String password,
                                              @RequestParam("name") String name) throws IOException {
        return userService.signinWithEmail(email,password,name);
    }
}
