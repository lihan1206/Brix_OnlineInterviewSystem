package com.interview.controller;

import com.interview.entity.SystemLog;
import com.interview.repository.SystemLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
@PreAuthorize("hasRole('ADMIN')")
public class SystemLogController {

    @Autowired
    private SystemLogRepository systemLogRepository;

    @GetMapping
    public ResponseEntity<List<SystemLog>> getLogs() {
        return ResponseEntity.ok(systemLogRepository.findAllByOrderByCreateTimeDesc());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<SystemLog>> getRecentLogs() {
        return ResponseEntity.ok(systemLogRepository.findTop10ByOrderByCreateTimeDesc());
    }
    
    // Kept for compatibility if needed, but updated to use createTime
    @PostMapping
    public SystemLog createLog(@RequestBody SystemLog log) {
        log.setCreateTime(LocalDateTime.now());
        return systemLogRepository.save(log);
    }
}
