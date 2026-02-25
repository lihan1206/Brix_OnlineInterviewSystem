package com.interview.controller;

import com.interview.annotation.Log;
import com.interview.dto.CreateInterviewRequest;
import com.interview.dto.MessageResponse;
import com.interview.entity.Interview;
import com.interview.entity.Question;
import com.interview.entity.User;
import com.interview.repository.InterviewRepository;
import com.interview.repository.QuestionRepository;
import com.interview.repository.UserRepository;
import com.interview.repository.InterviewAnswerRepository;
import com.interview.entity.InterviewAnswer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    @Autowired
    InterviewRepository interviewRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    QuestionRepository questionRepository;

    @Autowired
    InterviewAnswerRepository interviewAnswerRepository;

    @GetMapping
    public List<Interview> getAllInterviews() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("错误：用户不存在"));
        
        if (user.getRole() == User.Role.ADMIN) {
            return interviewRepository.findAll();
        } else if (user.getRole() == User.Role.INTERVIEWER) {
            return interviewRepository.findByInterviewerId(user.getId());
        } else {
            return interviewRepository.findByCandidateId(user.getId());
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('INTERVIEWER') or hasRole('ADMIN')")
    @Log("创建面试")
    public ResponseEntity<?> createInterview(@RequestBody CreateInterviewRequest request) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("错误：用户不存在"));
        
        Interview interview = new Interview();
        interview.setTitle(request.getTitle());
        interview.setDescription(request.getDescription());
        interview.setStartTime(request.getStartTime());
        interview.setEndTime(request.getEndTime());
        
        if (request.getType() != null) {
            try {
                interview.setType(Interview.Type.valueOf(request.getType()));
            } catch (IllegalArgumentException e) {
                interview.setType(Interview.Type.QA);
            }
        } else {
            interview.setType(Interview.Type.QA);
        }

        if (request.getCandidateId() != null) {
            User candidate = userRepository.findById(request.getCandidateId())
                .orElseThrow(() -> new RuntimeException("错误：找不到候选人"));
            interview.setCandidate(candidate);
        }

        interview.setInterviewer(currentUser);
        interview.setStatus(Interview.Status.SCHEDULED);
        
        if (interview.getStartTime() == null) {
            interview.setStartTime(LocalDateTime.now().plusDays(1));
        }
        
        interview.generateInviteCode();
        
        // Handle auto pick questions
        if (request.isAutoPick()) {
            int count = request.getPickCount() != null ? request.getPickCount() : 5;
            List<Question> questions;
            
            if (request.getPickCategory() != null && !request.getPickCategory().isEmpty()) {
                if (request.getPickDifficulty() != null && !request.getPickDifficulty().isEmpty()) {
                    questions = questionRepository.findRandomQuestionsByCategoryAndDifficulty(
                        request.getPickCategory(), request.getPickDifficulty(), count);
                } else {
                    questions = questionRepository.findRandomQuestionsByCategory(
                        request.getPickCategory(), count);
                }
            } else {
                questions = questionRepository.findRandomQuestions(count);
            }
            if (questions == null || questions.isEmpty()) {
                questions = questionRepository.findRandomQuestions(count);
            }
            interview.setQuestions(questions);
        } else if (request.getQuestionIds() != null && !request.getQuestionIds().isEmpty()) {
            List<Question> questions = questionRepository.findAllById(request.getQuestionIds());
            interview.setQuestions(questions);
        }
        
        Interview saved = interviewRepository.save(interview);
        return ResponseEntity.ok(saved);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INTERVIEWER') or hasRole('CANDIDATE')")
    public ResponseEntity<?> getInterview(@PathVariable Long id) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("错误：面试不存在"));
        
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("错误：用户不存在"));

        if (currentUser.getRole() == User.Role.CANDIDATE) {
            if (!interview.getCandidate().getId().equals(currentUser.getId())) {
                 return ResponseEntity.status(403).body(new MessageResponse("错误：无权访问"));
            }
        }
        
        return ResponseEntity.ok(interview);
    }
    
    @GetMapping("/invite/{code}")
    public ResponseEntity<?> getInterviewByInviteCode(@PathVariable String code) {
        return ResponseEntity.ok(interviewRepository.findByInviteCode(code).orElseThrow(() -> new RuntimeException("邀请码无效")));
    }
    
    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('INTERVIEWER') or hasRole('CANDIDATE')")
    @Log("开始面试")
    public ResponseEntity<?> startInterview(@PathVariable Long id) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("错误：面试不存在"));
        // If candidate, verify ownership
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("错误：用户不存在"));
        
        if (currentUser.getRole() == User.Role.CANDIDATE && !interview.getCandidate().getId().equals(currentUser.getId())) {
             return ResponseEntity.status(403).body(new MessageResponse("错误：无权访问"));
        }
        
        interview.setStatus(Interview.Status.ONGOING);
        return ResponseEntity.ok(interviewRepository.save(interview));
    }
    
    @PostMapping("/{id}/end")
    @PreAuthorize("hasRole('INTERVIEWER')")
    @Log("结束面试")
    public ResponseEntity<?> endInterview(@PathVariable Long id) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("错误：面试不存在"));
        interview.setStatus(Interview.Status.COMPLETED);
        return ResponseEntity.ok(interviewRepository.save(interview));
    }

    @PutMapping("/{id}/feedback")
    @PreAuthorize("hasRole('INTERVIEWER') or hasRole('ADMIN')")
    @Log("更新面试反馈")
    public ResponseEntity<?> updateFeedback(@PathVariable Long id, @RequestBody Interview update) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("错误：面试不存在"));
        
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("错误：用户不存在"));
        
        // Allow Admin or the assigned Interviewer
        /*
        if (currentUser.getRole() != User.Role.ADMIN && !interview.getInterviewer().getUsername().equals(currentUser.getUsername())) {
             return ResponseEntity.status(403).body(new MessageResponse("错误：无权访问"));
        }
        */

        if (update.getScore() != null) interview.setScore(update.getScore());
        if (update.getFeedback() != null) interview.setFeedback(update.getFeedback());
        // Also allow updating records
        if (update.getVideoRecordingUrl() != null) interview.setVideoRecordingUrl(update.getVideoRecordingUrl());
        if (update.getChatLog() != null) interview.setChatLog(update.getChatLog());
        
        return ResponseEntity.ok(interviewRepository.save(interview));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('INTERVIEWER') or hasRole('ADMIN')")
    @Log("更新面试信息")
    public ResponseEntity<?> updateInterview(@PathVariable Long id, @RequestBody Interview interviewDetails) {
        Interview interview = interviewRepository.findById(id).orElseThrow(() -> new RuntimeException("错误：找不到面试"));
        
        if (interviewDetails.getTitle() != null) interview.setTitle(interviewDetails.getTitle());
        if (interviewDetails.getDescription() != null) interview.setDescription(interviewDetails.getDescription());
        if (interviewDetails.getStartTime() != null) interview.setStartTime(interviewDetails.getStartTime());
        if (interviewDetails.getEndTime() != null) interview.setEndTime(interviewDetails.getEndTime());
        if (interviewDetails.getType() != null) interview.setType(interviewDetails.getType());
        if (interviewDetails.getCandidate() != null) interview.setCandidate(interviewDetails.getCandidate());
        if (interviewDetails.getQuestions() != null) interview.setQuestions(interviewDetails.getQuestions());

        return ResponseEntity.ok(interviewRepository.save(interview));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('INTERVIEWER') or hasRole('ADMIN')")
    @Log("删除面试")
    public ResponseEntity<?> deleteInterview(@PathVariable Long id) {
        interviewRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("面试删除成功"));
    }

/*
    @PutMapping("/{id}/feedback")
    @PreAuthorize("hasRole('INTERVIEWER') or hasRole('ADMIN')")
    @Log("提交面试反馈")
    public ResponseEntity<?> updateFeedback(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("错误：面试不存在"));
        
        if (payload.containsKey("score")) {
            Object scoreObj = payload.get("score");
            Integer score = null;
            if (scoreObj instanceof Integer) {
                score = (Integer) scoreObj;
            } else if (scoreObj instanceof String) {
                try {
                    score = Integer.parseInt((String) scoreObj);
                } catch (NumberFormatException e) {
                     return ResponseEntity.badRequest().body(new MessageResponse("错误：分数格式不正确"));
                }
            }

            if (score != null) {
                if (score < 0 || score > 100) {
                     return ResponseEntity.badRequest().body(new MessageResponse("错误：分数必须在0-100之间"));
                }
                interview.setScore(score);
            }
        }
        
        if (payload.containsKey("feedback")) {
            String feedback = (String) payload.get("feedback");
            if (feedback == null || feedback.trim().isEmpty()) {
                 return ResponseEntity.badRequest().body(new MessageResponse("错误：反馈内容不能为空"));
            }
            interview.setFeedback(feedback);
        }
        
        return ResponseEntity.ok(interviewRepository.save(interview));
    }
*/

    @GetMapping("/{id}/answers")
    @PreAuthorize("hasRole('INTERVIEWER') or hasRole('ADMIN') or hasRole('CANDIDATE')")
    public ResponseEntity<?> getInterviewAnswers(@PathVariable Long id) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("错误：用户不存在"));

        if (currentUser.getRole() == User.Role.CANDIDATE) {
            Interview interview = interviewRepository.findById(id).orElse(null);
            if (interview != null && !interview.getCandidate().getId().equals(currentUser.getId())) {
                return ResponseEntity.status(403).body(new MessageResponse("错误：无权访问"));
            }
        }
        return ResponseEntity.ok(interviewAnswerRepository.findByInterviewId(id));
    }

    @PostMapping("/{id}/answers")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> submitAnswer(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("错误：面试不存在"));
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("错误：用户不存在"));
        
        if (!interview.getCandidate().getId().equals(currentUser.getId())) {
             return ResponseEntity.status(403).body(new MessageResponse("错误：无权访问"));
        }

        if (interview.getStatus() == Interview.Status.COMPLETED) {
            return ResponseEntity.badRequest().body(new MessageResponse("错误：面试已结束，无法提交答案"));
        }
        
        if (interview.getEndTime() != null && interview.getEndTime().isBefore(LocalDateTime.now())) {
             return ResponseEntity.badRequest().body(new MessageResponse("错误：面试时间已截止"));
        }

        Long questionId = Long.valueOf(payload.get("questionId").toString());
        String content = (String) payload.get("content");

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("错误：题目不存在"));
        
        InterviewAnswer answer = interviewAnswerRepository.findByInterviewIdAndQuestionId(id, questionId)
            .orElse(new InterviewAnswer());
        
        answer.setInterview(interview);
        answer.setQuestion(question);
        answer.setContent(content);
        
        interviewAnswerRepository.save(answer);
        return ResponseEntity.ok(new MessageResponse("答案已保存"));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Log("提交试卷")
    public ResponseEntity<?> submitInterview(@PathVariable Long id) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("错误：面试不存在"));
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("错误：用户不存在"));
        
        if (!interview.getCandidate().getId().equals(currentUser.getId())) {
             return ResponseEntity.status(403).body(new MessageResponse("错误：无权访问"));
        }
        
        if (interview.getStatus() == Interview.Status.COMPLETED) {
            return ResponseEntity.badRequest().body(new MessageResponse("错误：面试已结束"));
        }
        
        interview.setStatus(Interview.Status.COMPLETED);
        interviewRepository.save(interview);
        return ResponseEntity.ok(new MessageResponse("试卷已提交"));
    }
}
