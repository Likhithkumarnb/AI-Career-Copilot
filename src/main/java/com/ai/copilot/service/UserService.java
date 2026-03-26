package com.ai.copilot.service;

import com.ai.copilot.dto.LoginDto;
import com.ai.copilot.dto.OptionDto;
import com.ai.copilot.dto.SignUpDto;
import com.ai.copilot.entity.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface UserService {

    ResponseEntity<?> loginWithEmail(LoginDto loginDto);

    ResponseEntity<?> signinWithEmail(String email, String password, String name) throws IOException;

    ResponseEntity<?> addResponse(List<OptionDto> optionDto, User user) throws JsonProcessingException;

    ResponseEntity<?> getProfessionalId(User user);
}

