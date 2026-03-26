package com.ai.copilot.entity.personality;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Entity
@Data
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String type;

    @OneToMany(mappedBy = "assessment" , cascade = CascadeType.ALL , orphanRemoval = true)
    private List<Question> questionList;

    @OneToMany(mappedBy = "assessment" , cascade = CascadeType.ALL , orphanRemoval = true)
    private List<OptionEntity> optionEntityList;

}
