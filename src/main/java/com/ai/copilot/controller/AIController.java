package com.ai.copilot.controller;

import com.ai.copilot.entity.User;
import com.ai.copilot.entity.aientity.ConversationUserMap;
import com.ai.copilot.repository.account.UserRepository;
import com.ai.copilot.repository.airepository.ConversationUserMapRepository;
import com.ai.copilot.service.impl.OllamaStreamingService;
import com.ai.copilot.service.impl.aichatservice.AIServiceImpl;
import com.ai.copilot.service.impl.aichatservice.MyService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@Slf4j
@RequestMapping("/ai")
public class AIController {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AIServiceImpl aiServiceImpl;
    @Autowired
    private MyService myService;
    @Autowired
    private ConversationUserMapRepository conversationUserMapRepository;

    private final OllamaStreamingService ollamaStreamingService;

    private final ObjectMapper objectMapper;

    public AIController(ChatClient chatClient, ChatMemory chatMemory, OllamaStreamingService ollamaStreamingService, ObjectMapper objectMapper) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
        this.ollamaStreamingService = ollamaStreamingService;
        this.objectMapper = objectMapper;
    }


    @PostMapping("/chat")
    public ResponseEntity<?> ask(@RequestBody Map<String, String> body) {
        String userInput = body.get("question");
        String conversationId;
        Long userId = myService.getUserIdFromAuthentication();

        Optional<User> optionalUser = userRepository.findById(userId);

        if (optionalUser.isPresent()) {
            Optional<ConversationUserMap> optionalConversationUserMap = conversationUserMapRepository.findByUserId(userId);
            if (optionalConversationUserMap.isPresent()) {
                ConversationUserMap conversationUserMap = optionalConversationUserMap.get();
                conversationId = conversationUserMap.getConversationId();
            } else {
                conversationId = UUID.randomUUID().toString();
                ConversationUserMap newMapping = new ConversationUserMap(userId, conversationId);
                conversationUserMapRepository.save(newMapping);
            }
        } else {
            conversationId = UUID.randomUUID().toString();
            ConversationUserMap newMapping = new ConversationUserMap(userId, conversationId);
            conversationUserMapRepository.save(newMapping);
        }

        if (userInput == null || userInput.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Question cannot be empty."));
        }

        try {
            String response = chatClient.prompt()
                    .user(userInput)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .call().content();

//            log.info(response);
//
//            String cleanedJson = response              // Replace en dash with hyphen
//                    .replace("₹", "INR")             // Replace Rupee with INR
//                    .replace("\uFFFD", "-");
//
//            log.info(cleanedJson);
//
//            JsonNode jsonNode = objectMapper.readTree(cleanedJson);

            return new ResponseEntity(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("An unexpected error occurred:", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "An error occurred while processing your request. Please try again later."));
        }
    }

    @PostMapping("/resumeUpload")
    public Flux<String> uploadResume(@RequestParam MultipartFile resume , @RequestParam String content){
        Long userId = myService.getUserIdFromAuthentication();
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isPresent()){
            try {
                String resumeText = (resume != null && !resume.isEmpty()) ? extractTextFromPDF(resume) : "";

                StringBuilder promptBuilder = new StringBuilder();
                if (!resumeText.isBlank()) {
                    promptBuilder.append("Here is the content of a resume:\n")
                            .append(resumeText.trim())
                            .append("\n\n");
                }

                if (content != null && !content.trim().isEmpty()) {
                    promptBuilder.append("User prompt:\n")
                            .append(content.trim())
                            .append("\n\n");
                }

                promptBuilder.append("""
                    Please analyze and return:
                    - Skills
                    - Job suggestions
                    - Resume feedback
                    - Is it ATS-friendly?
                    """);

                return ollamaStreamingService.streamOllamaResumeResponse(promptBuilder.toString());

            } catch (Exception e) {
                log.error("An unexpected error occurred:", e);
                return Flux.just("error", "An error occurred while processing your request. Please try again later.");
            }
        }
        return Flux.just("User not found.");
    }

    @GetMapping(value = "/stream", produces = "text/event-stream")
    public Flux<String> streamResponse(@RequestParam String prompt) {
        return ollamaStreamingService.streamOllamaResponse(prompt);
    }


    public String extractTextFromPDF(MultipartFile file) throws IOException {
        PDDocument document = null;
        try (InputStream is = file.getInputStream()) {
            byte[] pdfBytes = IOUtils.toByteArray(is);
            document = Loader.loadPDF(pdfBytes);
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String text = pdfStripper.getText(document);
            return text;
        } finally {
            if (document != null) {
                document.close();
            }
        }
    }

    @GetMapping(value = "/finalResult", produces = "text/event-stream")
    public Flux<String> assessmentResponse() throws JsonProcessingException {
        Long userId = myService.getUserIdFromAuthentication();
        Optional<User> optionalUser = userRepository.findById(userId);
        return ollamaStreamingService.streamOllamaAssessmentResponse(optionalUser.get());
    }

    @PostMapping(value = "/mockInterview", produces = "text/event-stream")
    public Flux<String> mockInterviewResponse(@RequestParam String text, @RequestParam String question , @RequestParam String type) {
        Long userId = myService.getUserIdFromAuthentication();
        Optional<User> optionalUser = userRepository.findById(userId);
        return ollamaStreamingService.streamOllamaMockInterview(optionalUser.get() , text , question , type);
    }

}
