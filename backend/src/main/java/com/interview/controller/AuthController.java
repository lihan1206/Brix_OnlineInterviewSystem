package com.interview.controller;

import com.interview.dto.JwtResponse;
import com.interview.dto.LoginRequest;
import com.interview.dto.RegisterRequest;
import com.interview.dto.MessageResponse;
import com.interview.entity.User;
import com.interview.repository.UserRepository;
import com.interview.security.JwtUtils;
import com.interview.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        System.out.println("Login attempt for: " + loginRequest.getUsername());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

            System.out.println("Authentication successful");
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);
            
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();    
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .collect(Collectors.toList());

            return ResponseEntity.ok(new JwtResponse(jwt, 
                                                     userDetails.getId(), 
                                                     userDetails.getUsername(), 
                                                     userDetails.getEmail(),
                                                     userDetails.getAvatar(),
                                                     roles));
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("登录失败：用户名或密码错误"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(new MessageResponse("登录失败：系统内部错误"));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest signUpRequest) {
        // Trim inputs
        if (signUpRequest.getUsername() != null) signUpRequest.setUsername(signUpRequest.getUsername().trim());
        if (signUpRequest.getEmail() != null) signUpRequest.setEmail(signUpRequest.getEmail().trim());

        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("错误：用户名已被占用！"));
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("错误：邮箱已被注册！"));
        }

        String phone = signUpRequest.getPhone();
        if (phone != null) {
            if (phone.trim().isEmpty()) {
                phone = null;
                signUpRequest.setPhone(null);
            } else {
                phone = phone.trim();
                signUpRequest.setPhone(phone);
            }
        }

        if (phone != null && userRepository.existsByPhone(phone)) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("错误：手机号已被使用！"));
        }

        // Create new user's account
        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPhone(signUpRequest.getPhone());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        
        String strRole = signUpRequest.getRole();
        if (strRole == null) {
            user.setRole(User.Role.CANDIDATE);
        } else {
            try {
                user.setRole(User.Role.valueOf(strRole.toUpperCase()));
            } catch (IllegalArgumentException e) {
                user.setRole(User.Role.CANDIDATE);
            }
        }

        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("用户注册成功！"));
    }
}
