package com.ai.copilot.entity.account;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;

@Entity
@Table(name = "public_url_mapping")
@Getter
@Setter
public class PublicUrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(unique = true, nullable = false)
    private String uniqueCode;

    @Column(nullable = false, updatable = false)
    private Timestamp createdAt;
}