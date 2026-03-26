package com.ai.copilot.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class LoginDto {
    @NonNull
    @Email(message = "Provide a valid Email Id")
    @Column(nullable = false)
    private String email;
    private String password;
}
