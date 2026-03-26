package com.ai.copilot.entity.resume;

import com.ai.copilot.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
public class ResumeUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String fileType;

    private String filePath;

    private String fileUrl;

    private String content;

    private LocalDateTime uploadedAt;

    @ManyToOne
    @JoinColumn(name = "user_Id")
    private User user;
}
