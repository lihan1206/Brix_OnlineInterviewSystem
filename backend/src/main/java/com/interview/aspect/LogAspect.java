package com.interview.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.annotation.Log;
import com.interview.entity.SystemLog;
import com.interview.repository.SystemLogRepository;
import com.interview.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
public class LogAspect {

    @Autowired
    private SystemLogRepository systemLogRepository;

    @Autowired
    private UserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Around("@annotation(com.interview.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = point.proceed();
        
        saveLog(point);
        
        return result;
    }

    private void saveLog(ProceedingJoinPoint point) {
        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            Method method = signature.getMethod();

            SystemLog sysLog = new SystemLog();
            Log logAnnotation = method.getAnnotation(Log.class);
            if (logAnnotation != null) {
                sysLog.setOperation(logAnnotation.value());
            }

            String className = point.getTarget().getClass().getName();
            String methodName = signature.getName();
            sysLog.setMethod(className + "." + methodName + "()");

            // Args
            Object[] args = point.getArgs();
            try {
                // Simple serialization, skip if fails
                 if (args.length > 0) {
                     // Filter out request/response objects to avoid circular ref or too much data
                     Object[] logArgs = new Object[args.length];
                     for(int i=0; i<args.length; i++) {
                         if (args[i] instanceof jakarta.servlet.ServletRequest || args[i] instanceof jakarta.servlet.ServletResponse) {
                             logArgs[i] = "ServletObject";
                         } else {
                             logArgs[i] = args[i];
                         }
                     }
                     sysLog.setParams(objectMapper.writeValueAsString(logArgs));
                 }
            } catch (Exception e) {
                sysLog.setParams("serialization failed");
            }

            // Request IP
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            sysLog.setIp(request.getRemoteAddr());

            // User
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
                sysLog.setUsername(authentication.getName());
                userRepository.findByUsername(authentication.getName()).ifPresent(u -> sysLog.setUserId(u.getId()));
            } else {
                sysLog.setUsername("Anonymous");
            }

            sysLog.setCreateTime(LocalDateTime.now());
            systemLogRepository.save(sysLog);
        } catch (Exception e) {
            e.printStackTrace(); // Don't block main logic if logging fails
        }
    }
}
