package com.interview.config;

import com.interview.entity.Question;
import com.interview.entity.User;
import com.interview.repository.QuestionRepository;
import com.interview.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, QuestionRepository questionRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123456"));
                admin.setEmail("admin@example.com");
                admin.setRole(User.Role.ADMIN);
                userRepository.save(admin);
            } else {
                User admin = userRepository.findByUsername("admin").orElse(null);
                if (admin != null && admin.getRole() != User.Role.ADMIN) {
                    admin.setRole(User.Role.ADMIN);
                    userRepository.save(admin);
                }
            }
            if (!userRepository.existsByUsername("interviewer")) {
                User interviewer = new User();
                interviewer.setUsername("interviewer");
                interviewer.setPassword(passwordEncoder.encode("123456"));
                interviewer.setEmail("interviewer@example.com");
                interviewer.setRole(User.Role.INTERVIEWER);
                userRepository.save(interviewer);
            }
            if (!userRepository.existsByUsername("candidate")) {
                User candidate = new User();
                candidate.setUsername("candidate");
                candidate.setPassword(passwordEncoder.encode("123456"));
                candidate.setEmail("candidate@example.com");
                candidate.setRole(User.Role.CANDIDATE);
                userRepository.save(candidate);
            }

            // Init Questions
            if (questionRepository.count() == 0) {
                createQuestion(questionRepository, "What is Java?", Question.Type.QA, "Java", "EASY");
                createQuestion(questionRepository, "Explain Spring Boot.", Question.Type.QA, "Java", "MEDIUM");
                createQuestion(questionRepository, "What is Vue.js?", Question.Type.QA, "Frontend", "EASY");
                createQuestion(questionRepository, "Explain React Hooks.", Question.Type.QA, "Frontend", "MEDIUM");
                createQuestion(questionRepository, "Write a bubble sort.", Question.Type.CODING, "Algorithms", "EASY");
                createQuestion(questionRepository, "Explain QuickSort.", Question.Type.QA, "Algorithms", "MEDIUM");
            }
        };
    }

    private void createQuestion(QuestionRepository repo, String content, Question.Type type, String category, String difficulty) {
        Question q = new Question();
        q.setContent(content);
        q.setType(type);
        q.setCategory(category);
        q.setDifficulty(difficulty);
        repo.save(q);
    }
}
