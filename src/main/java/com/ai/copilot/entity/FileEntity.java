package com.ai.copilot.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Data
public class FileEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fileUrl;
    private String fid;
    private String fileName;
    private String filePath;


    @ManyToOne
    @JoinColumn(name = "user_Id")
    private User user;
}
