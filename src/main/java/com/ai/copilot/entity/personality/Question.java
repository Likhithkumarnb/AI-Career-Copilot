package com.ai.copilot.entity.personality;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
public class Question {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "assessment_id")
    private Assessment assessment;

    private String text;
    private String type;

    @OneToMany(mappedBy = "question" , cascade = CascadeType.ALL , orphanRemoval = true)
    private List<OptionEntity> optionList;
}
