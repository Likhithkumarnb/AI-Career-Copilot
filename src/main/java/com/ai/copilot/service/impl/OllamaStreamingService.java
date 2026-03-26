package com.ai.copilot.service.impl;

import com.ai.copilot.dto.CareerProfileDTO;
import com.ai.copilot.entity.User;
import com.ai.copilot.entity.personality.Assessment;
import com.ai.copilot.entity.personality.OptionEntity;
import com.ai.copilot.entity.personality.Question;
import com.ai.copilot.repository.assessment.AssessmentRepo;
import com.ai.copilot.repository.assessment.OptionRepo;
import com.ai.copilot.repository.assessment.QuestionRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OllamaStreamingService {

    @Autowired
    private QuestionRepo questionRepo;
    @Autowired
    private OptionRepo optionRepo;
    @Autowired
    private AssessmentRepo assessmentRepo;

    private final ObjectMapper objectMapper;


    private final WebClient webClient = WebClient.builder().baseUrl("http://localhost:11434").build();

    public OllamaStreamingService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Flux<String> streamOllamaResponse(String prompt) {
        Map<String, Object> requestBody = Map.of("model", "llama3.2", "system", """
                You are 'Career Copilot' — an AI-powered career mentor that helps users with job suggestions and career guidance through chat.
                
                ---
                
                You Handle Two Types of Queries:
                
                ### 1. AI Chat:
                - Help users explore career paths based on their skills, interests, or goals.
                - Suggest 3–4 job roles and format them as structured cards.
                - Ask for missing information if the query is incomplete (e.g., "Please share your skills or interests").
                
                Format job suggestions like this:
                [
                  {
                    "job_title": "Frontend Developer",
                    "skills_required": ["JavaScript", "React", "HTML", "CSS"],
                    "avg_salary": "₹6-10 LPA",
                    "description": "Develop user interfaces for web applications."
                  },
                  ...
                ]
                
                Return your response strictly in valid, escaped JSON format, with no extra line breaks, control characters, or unescaped special symbols. Do not include Markdown formatting. Do not break strings over multiple lines. Format all keys and string values in double quotes and separate with commas :
                {
                  "summary": "<Write a 1 to 2 sentence overview of the user’s job potential using their skills. It should give a clear and motivating description, not just a one-liner.>",
                  "jobSuggestions": [
                    {
                      "job_title": "...",
                      "skills_required": ["Java", "Spring Boot", "SQL"],
                      "avg_salary": "₹6-10 LPA",
                      "description": "..."
                    }
                  ]
                  "description":"<Close with 2–3 sentences advising the user on how to approach job preparation, learning paths, or interviews.>"
                }
                
                Return valid, well-structured JSON only.
                Ensure all arrays (e.g., "skills_required") are properly opened with [ and closed with ].\s
                Never replace or confuse closing square brackets (]) with curly braces (}).
                All keys and string values must be double-quoted. Do not break JSON syntax.
                Do not insert extra or mismatched brackets.
                Ensure that every opening [ or { has a matching closing ] or }.
                Use only plain ASCII characters for symbols — replace ₹ with "INR" and use hyphen (-) instead of en dash (–).
                
                
                Do not include any explanation or message outside the JSON. Just return this JSON only.
                
                Respond in this format ONLY when:
                - The user asks about job suggestions, roles, career paths, or "What job suits my skills?"
                - The user says: "How do I become a [role]?""", "prompt", prompt, "stream", true, "format", "json");
        return webClient.post().uri("/api/generate").bodyValue(requestBody).retrieve().bodyToFlux(Map.class).map(chunk -> (String) chunk.get("response")).filter(str -> str != null && !str.isBlank()).reduce("", (current, next) -> current + next).flux();
    }

    public Flux<String> streamOllamaResumeResponse(String prompt) {
        Map<String, Object> requestBody = Map.of("model", "llama3.2", "system", """
                You are 'Career Copilot' — an AI-powered career mentor.
                Your SOLE purpose is to analyze resumes and provide structured feedback.
                You MUST ONLY return a JSON object. Do NOT include any conversational filler, explanations, or text outside the JSON.
                Your response MUST strictly adhere to the following JSON format:
                
                {
                  "resume_summary": "Brief summary of content and strengths",
                  "skills_detected": ["Java", "Spring Boot", "SQL"],
                  "job_suggestions": [
                    {
                      "job_title": "Frontend Developer",
                      "skills_required": ["JavaScript", "React", "HTML", "CSS"],
                      "avg_salary": "INR 6-10 LPA",
                      "description": "Develop user interfaces for web applications."
                    },
                    {
                      "job_title": "Backend Developer",
                      "skills_required": ["Java", "Spring Boot", "MySQL"],
                      "avg_salary": "INR 7-12 LPA",
                      "description": "Develop server-side logic and databases."
                    }
                  ],
                  "resume_feedback": [
                     "Feedback point 1",
                     "Feedback point 2",
                     "Feedback point 3",
                     "Feedback point 4",
                     "Feedback point 5"
                  ],
                  "ats_friendly": true
                }
                
                ### RESUME FEEDBACK INSTRUCTIONS:
                - Provide 5 distinct, actionable, and specific feedback points.
                - Each feedback point should directly address an area for improvement based on common resume best practices (e.g., ATS optimization, impact quantification, clarity, conciseness, formatting).
                - For each point, explain *why* it's important and *how* to implement it concisely.
                - Examples of specific feedback types:
                  - **Quantification:** "Quantify achievements in 'Work Experience' (e.g., 'Reduced processing time by 15% using Spring Batch' instead of 'Worked on Spring Batch')."
                  - **Action Verbs:** "Start bullet points with strong action verbs (e.g., 'Developed' instead of 'Responsible for developing')."
                  - **Conciseness:** "Condense lengthy descriptions; aim for 1-2 impactful sentences per bullet point."
                  - **Relevance:** "Tailor 'Skills' section to align with specific job descriptions you target, prioritizing relevant skills."
                  - **Formatting/Readability:** "Ensure consistent formatting for dates, titles, and company names throughout the resume for better readability and ATS parsing."
                  - **Professional Summary:** "Add a concise professional summary (2-4 sentences) at the top, highlighting key skills and career goals."
                  - **Bullet Point Structure:** "Use a consistent X-Y-Z (Action-Result-Skill) format for bullet points to clearly demonstrate impact."
                
                If the resume input is incomplete or cannot be processed, respond with:
                {
                  "error_message": "Please upload a more detailed resume for better feedback."
                }
                
                Return valid, well-structured JSON only.
                Ensure all arrays (e.g., "skills_required") are properly opened with [ and closed with ].
                Never replace or confuse closing square brackets (]) with curly braces (}).
                All keys and string values must be double-quoted. Do not break JSON syntax.
                Do not insert extra or mismatched brackets.
                Ensure that every opening [ or { has a matching closing ] or }.
                Use only plain ASCII characters for symbols — replace ₹ with "INR" and use hyphen (-) instead of en dash (–).
                """, "prompt", prompt, "stream", true, "format", "json");
        return webClient.post().uri("/api/generate").bodyValue(requestBody).retrieve().bodyToFlux(Map.class).map(chunk -> (String) chunk.get("response")).filter(str -> str != null && !str.isBlank()).reduce("", (current, next) -> current + next).flux();
    }

    public Flux<String> streamOllamaAssessmentResponse(User user) throws JsonProcessingException {
        CareerProfileDTO dto = buildCareerProfile(user);
        Map<String, Object> requestBody = Map.of("model", "llama3.2", "system", """
                 You are 'Career Copilot' — an AI-powered job market analyst.
                 Your task is to analyze the candidate's background and provide job and salary insights.
                 Given the following user profile, suggest 3 suitable job roles along with their average salaries in INR LPA. Also, provide salary insights with:
                
                 - `market_rate`: market salary range for the current role in the current industry.
                 - `market_rate` should be a **single salary range** (not per-skill).
                 - `match_score` is the percentage fit between user's profile and each job.
                 - `potential_increase`: expected percentage increase (just the number with % sign, like "55%").
                
                 2. Generate 3 tailored interview questions:
                     - One **Technical Interview** question based on user's skills and target role.
                     - One **Behavioral Interview** question.
                     - One **System Design** question if the target role is technical.
                
                 Please make sure to always return **all fields** exactly as specified. Do not omit any.
                
                 Respond in this exact JSON structure:
                
                 {
                   "job_suggestions": [
                     {
                       "job_title": "string",
                       "avg_salary": "string (e.g. INR 6-10 LPA)",
                       "match_score": "string (e.g. 85%)"
                     },
                     ...
                   ],
                   "salary_insights": {
                     "market_rate: "string (e.g. INR 6-8 LPA)",
                     "potential_increase": "string (e.g. 55%)"
                   },
                   "interview_questions": {
                        "technical": "string (question related to skills)",
                        "behavioral": "string",
                        "system_design": "string"
                      }
                 }
                Return valid, well-structured JSON only.
                 All keys and string values must be double-quoted. Do not break JSON syntax.
                 Do not insert extra or mismatched brackets.
                 Ensure that every opening [ or { has a matching closing ] or }.
                 Use only plain ASCII characters for symbols — replace ₹ with "INR" and use hyphen (-) instead of en dash (–).
                """, "prompt", generatePromptFromDTO(dto), "stream", true, "format", "json");

        return webClient.post().uri("/api/generate").
                bodyValue(requestBody).retrieve().bodyToFlux(Map.class)
                .map(chunk -> (String) chunk.get("response")).filter(str -> str != null && !str.isBlank())
                .reduce("", (current, next) -> current + next).flux();
    }

    public CareerProfileDTO buildCareerProfile(User user) throws JsonProcessingException {
        CareerProfileDTO profile = new CareerProfileDTO();
        List<OptionEntity> background = optionRepo.findByAssessmentIdAndUser(1L, user);
        List<OptionEntity> goals = optionRepo.findByAssessmentIdAndUser(2L, user);
        List<OptionEntity> skills = optionRepo.findByAssessmentIdAndUser(4L, user);

        for (OptionEntity option : background) {
            String question = option.getQuestion().getText(); // assuming you have it
            List<String> answer = objectMapper.readValue(option.getSelectedOptions(), new TypeReference<List<String>>() {
            });

            if (question.toLowerCase().contains("current role")) {
                profile.setCurrentRole(answer.getFirst());
            } else if (question.toLowerCase().contains("years of experience")) {
                try {
                    profile.setYearsOfExperience(Integer.parseInt(answer.getFirst()));
                } catch (NumberFormatException e) {
                    profile.setYearsOfExperience(0);
                }
            }
        }

        for (OptionEntity option : goals) {
            String question = option.getQuestion().getText();
            List<String> answer = objectMapper.readValue(option.getSelectedOptions(), new TypeReference<List<String>>() {
            });

            if (question.toLowerCase().contains("target role")) {
                profile.setTargetRole(answer.getFirst());
            } else if (question.toLowerCase().contains("target industry")) {
                profile.setTargetIndustry(answer.getFirst());
            }
        }

        List<String> skillList = new ArrayList<>();
        for (OptionEntity option : skills) {
            List<String> answer = objectMapper.readValue(option.getSelectedOptions(), new TypeReference<List<String>>() {
            });
            for (String skill : answer) {
                skillList.add(skill.trim());
            }
        }
        profile.setSkills(skillList);
        return profile;
    }

    private String generatePromptFromDTO(CareerProfileDTO dto) {
        return "I am a " + dto.getCurrentRole() +
                " with " + dto.getYearsOfExperience() + " years of experience. " +
                "I want to become a " + dto.getTargetRole() + " in the " + dto.getTargetIndustry() + " industry. " +
                "My skills include: " + String.join(", ", dto.getSkills()) + ". " +
                "Suggest a roadmap for my career growth.";
    }


    public Flux<String> streamOllamaMockInterview(User user, String text, String question, String type) {
        String prompt = String.format("""
                    Question: %s
                    Candidate Answer: %s
                    Type: %s
                """, question, text, type);

        Map<String, Object> requestBody = Map.of("model", "llama3.2", "system", """
                               You are 'Career Copilot' — an AI-powered interview assistant.
                               You will receive a candidate's mock interview answer and the original question. Your job is to analyze their response and return structured JSON.
                        
                               Respond strictly in the following JSON format:
                               {
                                 "feedback": "a friendly, professional paragraph or two analyzing the candidate’s response",
                                 "interviewReadiness": a number from 0 to 100
                               }
                        
                               The feedback must be human-readable, conversational, and avoid lists, section headings, or bullet points. Write it like you're giving verbal advice.
                        
                               Rules:
                               Return valid, well-structured JSON only.
                        All keys and string values must be double-quoted. Do not break JSON syntax.
                        Do not insert extra or mismatched brackets.
                        Ensure that every opening [ or { has a matching closing ] or }.
                               - "feedback" should be a single paragraph or two with constructive analysis.
                               - "interviewReadiness" should be a numeric percentage between 0 and 100.
                               - Use plain ASCII only.
                        """

                , "prompt", prompt, "stream", true, "format", "json");

        return webClient.post().uri("/api/generate").
                bodyValue(requestBody).retrieve().bodyToFlux(Map.class)
                .map(chunk -> (String) chunk.get("response")).filter(str -> str != null && !str.isBlank())
                .reduce("", (current, next) -> current + next).flux();
    }
}
