package com.interview.repository;

import com.interview.entity.Record;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecordRepository extends JpaRepository<Record, Long> {
    List<Record> findByInterviewId(Long interviewId);
}
