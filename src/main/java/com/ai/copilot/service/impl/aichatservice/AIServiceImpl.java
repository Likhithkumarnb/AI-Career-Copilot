package com.ai.copilot.service.impl.aichatservice;

import com.ai.copilot.entity.User;
import com.ai.copilot.entity.aientity.ConversationUserMap;
import com.ai.copilot.entity.resume.ResumeUpload;
import com.ai.copilot.repository.ResumeRepository;
import com.ai.copilot.repository.account.UserRepository;
import com.ai.copilot.repository.airepository.ConversationUserMapRepository;
import com.ai.copilot.util.FileNameGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


@Service
@Slf4j
public class AIServiceImpl {

    @Autowired
    private ConversationUserMapRepository conversationUserMapRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ResumeRepository resumeRepository;
    @Autowired
    private FileNameGenerator fileNameGenerator;

//    @Value("${s3.url}")
//    private String S3_URL;
//    @Value("${assets.resume}")
//    private String AI_CHAT_FOLDER_PATH;


    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    public AIServiceImpl(ChatClient chatClient, ChatMemory chatMemory) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
    }

    public ResponseEntity<?> aiResumeUpload(MultipartFile resume, String content, Long userId) {
        String conversationId;
        Optional<ConversationUserMap> optionalConversationUserMap = conversationUserMapRepository.findByUserId(userId);
        if (optionalConversationUserMap.isPresent()) {
            ConversationUserMap conversationUserMap = optionalConversationUserMap.get();
            conversationId = conversationUserMap.getConversationId();
        } else {
            conversationId = UUID.randomUUID().toString();
            ConversationUserMap newMapping = new ConversationUserMap(userId, conversationId);
            conversationUserMapRepository.save(newMapping);
        }

        if ((content == null || content.trim().isEmpty()) && (resume == null || resume.isEmpty())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Please provide a content or upload a resume."));
        }

        try {
            String resumeText = (resume != null && !resume.isEmpty()) ? extractTextFromPDF(resume) : "";

//            if (resume != null){
//                addResumeIntoFileEntity(resume,content,userId);
//            }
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


            String response = chatClient.prompt()
                    .user(promptBuilder.toString())
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .call().content();

            return ResponseEntity.ok(Map.of("response", response));
        } catch (Exception e) {
            log.error("An unexpected error occurred:", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "An error occurred while processing your request. Please try again later."));
        }
    }

//    private void addResumeIntoFileEntity(MultipartFile resume, String content, Long userId) throws IOException {
//        Optional<User> user = userRepository.findById(userId);
//        if (user.isPresent()){
//            String fidName = fileNameGenerator.generateUniqueFileName(resume.getOriginalFilename());
//            Path filePath = Paths.get(AI_CHAT_FOLDER_PATH,fidName);
//            Files.copy(resume.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
//            ResumeUpload resumeUpload = new ResumeUpload();
//            resumeUpload.setContent(content);
//            resumeUpload.setFilePath(filePath.toString());
//            resumeUpload.setFileType("pdf");
//            resumeUpload.setFileName(resume.getOriginalFilename());
//            resumeUpload.setUploadedAt(LocalDateTime.now());
//            String resumeUrl = generateUrl(fidName).toString();
//            resumeUpload.setFileUrl(resumeUrl);
//            resumeUpload.setUser(user.get());
//            resumeRepository.save(resumeUpload);
//        }
//    }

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

//    private URL generateUrl(String fileName) throws MalformedURLException {
//        String baseUrl = S3_URL;
//        String urlString = baseUrl + fileName;
//        return new URL(urlString);
//    }

}
