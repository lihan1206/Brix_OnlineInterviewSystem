package com.interview.controller;

import com.interview.annotation.Log;
import com.interview.entity.SystemConfig;
import com.interview.repository.SystemConfigRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/configs")
public class SystemConfigController {

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    @PostConstruct
    public void init() {
        if (systemConfigRepository.count() == 0) {
            createConfig("interview.duration", "60", "默认面试时长(分钟)");
            createConfig("interview.pass_score", "60", "面试通过分数线");
            createConfig("interview.max_questions", "10", "单场面试最大题目数");
        }
    }

    private void createConfig(String key, String value, String desc) {
        SystemConfig config = new SystemConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setDescription(desc);
        systemConfigRepository.save(config);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SystemConfig>> getAllConfigs() {
        return ResponseEntity.ok(systemConfigRepository.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Log("新增系统配置")
    public ResponseEntity<?> createConfig(@RequestBody SystemConfig config) {
        if (systemConfigRepository.findByConfigKey(config.getConfigKey()).isPresent()) {
            return ResponseEntity.badRequest().body("配置项已存在");
        }
        return ResponseEntity.ok(systemConfigRepository.save(config));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Log("更新系统配置")
    public ResponseEntity<?> updateConfig(@PathVariable Long id, @RequestBody SystemConfig configDetails) {
        return systemConfigRepository.findById(id).map(config -> {
            config.setConfigValue(configDetails.getConfigValue());
            // config.setDescription(configDetails.getDescription()); // Optional update
            return ResponseEntity.ok(systemConfigRepository.save(config));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Log("删除系统配置")
    public ResponseEntity<?> deleteConfig(@PathVariable Long id) {
        return systemConfigRepository.findById(id).map(config -> {
            systemConfigRepository.delete(config);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
