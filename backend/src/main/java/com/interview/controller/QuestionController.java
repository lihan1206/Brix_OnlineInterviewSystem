package com.interview.controller;

import com.interview.annotation.Log;
import com.interview.dto.MessageResponse;
import com.interview.entity.Question;
import com.interview.repository.InterviewAnswerRepository;
import com.interview.repository.InterviewRepository;
import com.interview.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    @Autowired
    QuestionRepository questionRepository;

    @Autowired
    InterviewRepository interviewRepository;

    @Autowired
    InterviewAnswerRepository interviewAnswerRepository;

    @GetMapping
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createQuestion(@RequestBody Question question) {
        return ResponseEntity.ok(questionRepository.save(question));
    }

    @GetMapping("/random")
    public List<Question> getRandomQuestions(
            @RequestParam(defaultValue = "5") int count,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty) {
        
        if (category != null && difficulty != null) {
            return questionRepository.findRandomQuestionsByCategoryAndDifficulty(category, difficulty, count);
        } else if (category != null) {
            return questionRepository.findRandomQuestionsByCategory(category, count);
        } else {
            return questionRepository.findRandomQuestions(count);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Log("更新题目")
    public ResponseEntity<?> updateQuestion(@PathVariable Long id, @RequestBody Question questionDetails) {
        Question question = questionRepository.findById(id).orElseThrow(() -> new RuntimeException("错误：找不到题目"));
        
        if (questionDetails.getContent() != null) question.setContent(questionDetails.getContent());
        if (questionDetails.getType() != null) question.setType(questionDetails.getType());
        if (questionDetails.getCategory() != null) question.setCategory(questionDetails.getCategory());
        if (questionDetails.getDifficulty() != null) question.setDifficulty(questionDetails.getDifficulty());
        if (questionDetails.getOptions() != null) question.setOptions(questionDetails.getOptions());
        if (questionDetails.getAnswer() != null) question.setAnswer(questionDetails.getAnswer());

        return ResponseEntity.ok(questionRepository.save(question));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteQuestion(@PathVariable Long id) {
        if (interviewRepository.existsByQuestionsId(id)) {
            return ResponseEntity.badRequest().body(new MessageResponse("删除失败：该题目已被面试引用"));
        }
        if (interviewAnswerRepository.existsByQuestionId(id)) {
            return ResponseEntity.badRequest().body(new MessageResponse("删除失败：该题目已有作答记录"));
        }
        questionRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("删除成功"));
    }
}
