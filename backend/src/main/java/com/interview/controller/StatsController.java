package com.interview.controller;

import com.interview.entity.Interview;
import com.interview.entity.User;
import com.interview.repository.InterviewRepository;
import com.interview.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    InterviewRepository interviewRepository;

    @Autowired
    UserRepository userRepository;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        List<Interview> allInterviews = interviewRepository.findAll();
        
        long totalInterviews = allInterviews.size();
        List<Interview> completedList = allInterviews.stream()
                .filter(i -> i.getStatus() == Interview.Status.COMPLETED)
                .collect(Collectors.toList());
        long completedInterviews = completedList.size();
        long passedInterviews = completedList.stream()
                .filter(i -> i.getScore() != null && i.getScore() >= 60)
                .count();
        long totalUsers = userRepository.count();
        
        double passRate = completedInterviews > 0 ? (double) passedInterviews / completedInterviews * 100 : 0;
        
        // Calculate average duration
        double avgDurationMinutes = 0;
        if (completedInterviews > 0) {
            long totalSeconds = 0;
            int count = 0;
            for (Interview i : completedList) {
                if (i.getStartTime() != null && i.getEndTime() != null) {
                    totalSeconds += Duration.between(i.getStartTime(), i.getEndTime()).getSeconds();
                    count++;
                }
            }
            if (count > 0) {
                avgDurationMinutes = (double) totalSeconds / count / 60;
            }
        }

        stats.put("totalInterviews", totalInterviews);
        stats.put("completedInterviews", completedInterviews);
        stats.put("passRate", String.format("%.1f", passRate));
        stats.put("totalUsers", totalUsers);
        stats.put("avgDuration", String.format("%.1f", avgDurationMinutes));

        // Charts Data
        // 1. Type Distribution
        Map<String, Long> typeDist = allInterviews.stream()
                .filter(i -> i.getType() != null)
                .collect(Collectors.groupingBy(i -> i.getType().toString(), Collectors.counting()));
        stats.put("typeDistribution", typeDist);

        // 2. Status Distribution
        Map<String, Long> statusDist = allInterviews.stream()
                .filter(i -> i.getStatus() != null)
                .collect(Collectors.groupingBy(i -> i.getStatus().toString(), Collectors.counting()));
        stats.put("statusDistribution", statusDist);

        // 3. Interview Trend (Last 7 Days)
        Map<String, Long> trend = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            long count = allInterviews.stream()
                .filter(in -> in.getStartTime() != null && in.getStartTime().toLocalDate().equals(date))
                .count();
            trend.put(date.toString(), count);
        }
        stats.put("interviewTrend", trend);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('INTERVIEWER', 'CANDIDATE', 'ADMIN')")
    public ResponseEntity<?> getMyStats() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        
        List<Interview> myInterviews;
        if (user.getRole() == User.Role.INTERVIEWER) {
            myInterviews = interviewRepository.findByInterviewerId(user.getId());
        } else if (user.getRole() == User.Role.CANDIDATE) {
            myInterviews = interviewRepository.findByCandidateId(user.getId());
        } else {
             myInterviews = new ArrayList<>();
        }
        
        LocalDate today = LocalDate.now();
        long todayCount = myInterviews.stream()
            .filter(i -> i.getStartTime() != null && i.getStartTime().toLocalDate().equals(today))
            .count();
            
        long pendingCount = myInterviews.stream()
            .filter(i -> i.getStatus() == Interview.Status.SCHEDULED || i.getStatus() == Interview.Status.ONGOING)
            .count();
            
        Map<String, Object> stats = new HashMap<>();
        stats.put("todayInterviews", todayCount);
        stats.put("pendingInterviews", pendingCount);
        stats.put("systemMessages", 0); // Placeholder
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/candidates")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getCandidateStats() {
        List<Interview> allInterviews = interviewRepository.findAll();
        
        // Group by Candidate
        Map<Long, List<Interview>> byCandidate = allInterviews.stream()
            .filter(i -> i.getCandidate() != null)
            .collect(Collectors.groupingBy(i -> i.getCandidate().getId()));
            
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Map.Entry<Long, List<Interview>> entry : byCandidate.entrySet()) {
            List<Interview> list = entry.getValue();
            if (list.isEmpty()) continue;
            
            var candidate = list.get(0).getCandidate();
            Map<String, Object> map = new HashMap<>();
            map.put("id", candidate.getId());
            map.put("username", candidate.getUsername());
            map.put("email", candidate.getEmail());
            map.put("totalInterviews", list.size());
            
            // Stats
            long completed = list.stream().filter(i -> i.getStatus() == Interview.Status.COMPLETED).count();
            double avgScore = list.stream()
                .filter(i -> i.getScore() != null)
                .mapToInt(Interview::getScore)
                .average()
                .orElse(0.0);
                
            long passed = list.stream()
                .filter(i -> i.getScore() != null && i.getScore() >= 60)
                .count();
                
            double passRate = completed > 0 ? (double) passed / completed * 100 : 0;
            
            // Latest feedback
            String feedback = list.stream()
                .filter(i -> i.getFeedback() != null)
                .sorted(Comparator.comparing(Interview::getId).reversed())
                .map(Interview::getFeedback)
                .findFirst()
                .orElse("-");

            map.put("completedInterviews", completed);
            map.put("avgScore", String.format("%.1f", avgScore)); // keep as string for display
            map.put("avgScoreNum", avgScore); // for sorting/charting
            map.put("passRate", String.format("%.1f", passRate));
            map.put("latestFeedback", feedback);
            
            result.add(map);
        }
        
        return ResponseEntity.ok(result);
    }
}
