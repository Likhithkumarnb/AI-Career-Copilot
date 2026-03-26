package com.ai.copilot.service.impl;

import com.ai.copilot.dto.*;
import com.ai.copilot.entity.CustomUserDetails;
import com.ai.copilot.entity.User;
import com.ai.copilot.entity.personality.Assessment;
import com.ai.copilot.entity.personality.OptionEntity;
import com.ai.copilot.entity.personality.Question;
import com.ai.copilot.repository.FileEntityRepository;
import com.ai.copilot.repository.account.UserRepository;
import com.ai.copilot.repository.assessment.AssessmentRepo;
import com.ai.copilot.repository.assessment.OptionRepo;
import com.ai.copilot.repository.assessment.QuestionRepo;
import com.ai.copilot.service.UserService;
import com.ai.copilot.util.FileNameGenerator;
import com.ai.copilot.util.JwtUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class UserServiceImpl implements UserService, UserDetailsService{

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private FileNameGenerator fileNameGenerator;
//    @Value("${s3.url}")
//    private String S3_URL;
//    @Value("${assets.profile}")
//    private String AI_PROFILE_FOLDER_PATH;
    @Autowired
    private FileEntityRepository fileEntityRepository;
    @Autowired
    private QuestionRepo questionRepo;
    @Autowired
    private OptionRepo optionRepo;
    @Autowired
    private AssessmentRepo assessmentRepo;

    private final ObjectMapper objectMapper;

    public UserServiceImpl(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<User> userOptional = Optional.ofNullable(userRepository.findByEmail(username));

        if(userOptional.isEmpty()) {
            throw new UsernameNotFoundException("No User Found");
        }
        User user = userOptional.get();
        return new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPassword()
        );
    }

    @Override
    public ResponseEntity<?> loginWithEmail(LoginDto loginDto){
        User user = userRepository.findByEmail(loginDto.getEmail());
        if (user != null){
            if (user.getPassword().equals(loginDto.getPassword())){
                String token = jwtUtil.generateToken(user.getEmail(),user.getId());
                UserDetailsDto userDetailsDto = new UserDetailsDto();
                userDetailsDto.setName(user.getName());
                userDetailsDto.setProfile(user.getProfilePhoto());
                return new ResponseEntity<>(new LoginResponse("success",token,userDetailsDto), HttpStatus.OK);
            }
            return new ResponseEntity<>(new AIResponseDto("Wrong password"),HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(new AIResponseDto("Email not found"),HttpStatus.NOT_FOUND);
    }

    @Override
    public ResponseEntity<?> signinWithEmail(String email, String password, String name){
        User user = userRepository.findByEmail(email);
        if (user == null){
            User newUser = new User();
            newUser.setName(name);
            newUser.setEmail(email);
            newUser.setPassword(password);
            newUser.setRegistrationDate(LocalDateTime.now());
            User existUser = userRepository.save(newUser);

            if (existUser != null){
                UserDetailsDto userDetailsDto = new UserDetailsDto();
                userDetailsDto.setName(existUser.getName());
                userDetailsDto.setProfile(existUser.getProfilePhoto());
                String token = jwtUtil.generateToken(existUser.getEmail(),existUser.getId());
                return new ResponseEntity<>(new LoginResponse("success",token,userDetailsDto), HttpStatus.OK);
            }
            return new ResponseEntity<>(new AIResponseDto("Failed to add data"), HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(new AIResponseDto("Email already found"),HttpStatus.NOT_FOUND);
    }

//    private String addProfileFileEntity(MultipartFile profile,String email) throws IOException {
//        User user = userRepository.findByEmail(email);
//        if (user != null){
//            String fidName = fileNameGenerator.generateUniqueFileName(profile.getOriginalFilename());
//            Path filePath = Paths.get(AI_PROFILE_FOLDER_PATH,fidName);
//            Files.copy(profile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
//            FileEntity fileEntity = new FileEntity();
//            fileEntity.setFileName(profile.getOriginalFilename());
//            fileEntity.setFilePath(filePath.toString());
//            fileEntity.setUser(user);
//            String profileUrl = generateUrl(fidName).toString();
//            fileEntity.setFileUrl(profileUrl);
//            fileEntity.setFid(fidName);
//            FileEntity file = fileEntityRepository.save(fileEntity);
//            if (file != null){
//                return file.getFileUrl();
//            }
//        }
//        return null;
//    }
//
//    private URL generateUrl(String fileName) throws MalformedURLException {
//        String baseUrl = S3_URL;
//        String urlString = baseUrl + fileName;
//        return new URL(urlString);
//    }


    @Override
    public ResponseEntity<?> addResponse(List<OptionDto> optionDtoList, User user) throws JsonProcessingException {
        for (OptionDto optionDto : optionDtoList) {
            Optional<Question> question = questionRepo.findById(optionDto.getQuestionId());
            Optional<Assessment> assessment = assessmentRepo.findById(optionDto.getAssessmentId());
            if (question.isPresent() && assessment.isPresent()){
                Optional<OptionEntity> existing = optionRepo.findByUserAndQuestionAndAssessment(user, question.get(), assessment.get());
                existing.ifPresent(optionEntity -> optionRepo.deleteById(optionEntity.getId()));
                OptionEntity option = new OptionEntity();
                option.setSelectedOptions(objectMapper.writeValueAsString(optionDto.getResponse()));
                option.setQuestion(question.get());
                option.setUser(user);
                option.setAssessment(assessment.get());
                optionRepo.save(option);
            }
        }
        return new ResponseEntity<>(new AIResponseDto("success"),HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> getProfessionalId(User user){
        List<Assessment> assessmentList = assessmentRepo.findAll();
        List<AssessmentDto> assessmentDtoList = new ArrayList<>();
        if (!assessmentList.isEmpty()){
            for (Assessment assessment : assessmentList) {
                List<Question> questionList = questionRepo.findByAssessment(assessment);
                if (!questionList.isEmpty()) {
                    for (Question question : questionList) {
                        AssessmentDto assessmentDto = new AssessmentDto();
                        assessmentDto.setQuestionId(question.getId());
                        assessmentDto.setAssessmentId(question.getAssessment().getId());
                        assessmentDtoList.add(assessmentDto);
                    }
                }
            }
            if (assessmentDtoList.isEmpty()){
                return new ResponseEntity<>(new AIResponseDto("No questions found"),HttpStatus.OK);
            }
            return new ResponseEntity<>(assessmentDtoList,HttpStatus.OK);
        }
        return new ResponseEntity<>(new AIResponseDto("No assessment found"),HttpStatus.OK);
    }

}