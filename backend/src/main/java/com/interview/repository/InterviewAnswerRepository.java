package com.interview.repository;

import com.interview.entity.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InterviewAnswerRepository extends JpaRepository<InterviewAnswer, Long> {
    List<InterviewAnswer> findByInterviewId(Long interviewId);
    Optional<InterviewAnswer> findByInterviewIdAndQuestionId(Long interviewId, Long questionId);
    boolean existsByQuestionId(Long questionId);
}
