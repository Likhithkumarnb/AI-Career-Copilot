package com.ai.copilot.entity;

import com.ai.copilot.entity.personality.OptionEntity;
import com.ai.copilot.entity.resume.ResumeUpload;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String profilePhoto;

    @NonNull
    @Email(message = "Provide a valid Email Id")
    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 60)
    private String password;

    private LocalDateTime registrationDate;

    @OneToMany(mappedBy = "user" , cascade = CascadeType.ALL , orphanRemoval = true)
    private List<ResumeUpload> resumeUploadList;
    @OneToMany(mappedBy = "user" , cascade = CascadeType.ALL , orphanRemoval = true)
    private List<OptionEntity> optionEntityList;


}
