package com.interview.repository;

import com.interview.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByInterviewerId(Long interviewerId);
    List<Interview> findByCandidateId(Long candidateId);
    Optional<Interview> findByInviteCode(String inviteCode);

    boolean existsByQuestionsId(Long questionId);
    
    @org.springframework.data.jpa.repository.Query("SELECT count(i) FROM Interview i WHERE i.score >= :passScore")
    long countPassedInterviews(int passScore);

    @org.springframework.data.jpa.repository.Query("SELECT count(i) FROM Interview i WHERE i.status = 'COMPLETED'")
    long countCompletedInterviews();

    @org.springframework.data.jpa.repository.Query("SELECT i FROM Interview i WHERE i.status = 'COMPLETED'")
    List<Interview> findCompletedInterviews();
}
