package org.dbtalk.dbtalkbackend.auth.controller;

import lombok.RequiredArgsConstructor;
import org.dbtalk.dbtalkbackend.auth.jwt.JwtUtil;
import org.dbtalk.dbtalkbackend.dto.ApiException;
import org.dbtalk.dbtalkbackend.dto.ApiResponse;
import org.dbtalk.dbtalkbackend.dto.LoginCred;
import org.dbtalk.dbtalkbackend.entity.Otp;
import org.dbtalk.dbtalkbackend.entity.User;
import org.dbtalk.dbtalkbackend.repository.OtpRepository;
import org.dbtalk.dbtalkbackend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OtpRepository otpRepository;

    // ✅ Signup
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> signup(@RequestBody User user) {

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());

        userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.builder()
                        .success(true)
                        .message("User registered")
                        .data(null)
                        .status(HttpStatus.CREATED)
                        .statusCode(201)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    // ✅ Login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginCred req) {

        String identifier = req.getIdentifier();
        String secret = req.getSecret();

        if (identifier.contains("@")) {

            User user = userRepository.findByEmail(identifier)
                    .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

            if (!passwordEncoder.matches(secret, user.getPassword())) {
                throw new ApiException("Invalid password", HttpStatus.UNAUTHORIZED);
            }

            String token = jwtUtil.generateToken(user.getEmail());

            return ResponseEntity.ok(
                    ApiResponse.builder()
                            .success(true)
                            .message("Login successful")
                            .data(token)
                            .status(HttpStatus.OK)
                            .statusCode(200)
                            .timestamp(LocalDateTime.now())
                            .build()
            );

        } else {

            if (secret == null || secret.isEmpty()) {

                String otp = String.valueOf((int)(Math.random() * 9000) + 1000);

                Otp otpEntity = otpRepository.findTopByMobileOrderByExpiryTimeDesc(identifier)
                        .orElse(new Otp());

                otpEntity.setMobile(identifier);
                otpEntity.setOtp(otp);
                otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));

                otpRepository.save(otpEntity);

                System.out.println("OTP: " + otp);

                return ResponseEntity.ok(
                        ApiResponse.builder()
                                .success(true)
                                .message("OTP sent")
                                .data(null)
                                .status(HttpStatus.OK)
                                .statusCode(200)
                                .timestamp(LocalDateTime.now())
                                .build()
                );
            }

            Otp otp = otpRepository.findTopByMobileOrderByExpiryTimeDesc(identifier)
                    .orElseThrow(() -> new ApiException("OTP not found", HttpStatus.NOT_FOUND));

            if (!otp.getOtp().equals(secret)) {
                throw new ApiException("Invalid OTP", HttpStatus.BAD_REQUEST);
            }

            if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
                throw new ApiException("OTP expired", HttpStatus.BAD_REQUEST);
            }

            User user = userRepository.findByMobile(identifier)
                    .orElseGet(() -> {
                        User newUser = User.builder()
                                .mobile(identifier)
                                .name("User")
                                .createdAt(LocalDateTime.now())
                                .build();
                        return userRepository.save(newUser);
                    });

            String token = jwtUtil.generateToken(user.getMobile());

            otpRepository.delete(otp);

            return ResponseEntity.ok(
                    ApiResponse.builder()
                            .success(true)
                            .message("Login successful")
                            .data(token)
                            .status(HttpStatus.OK)
                            .statusCode(200)
                            .timestamp(LocalDateTime.now())
                            .build()
            );
        }
    }

    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<?>> sendOtp(@RequestParam String mobile) {

        if (mobile == null || mobile.length() < 10) {
            throw new ApiException("Invalid mobile number", HttpStatus.BAD_REQUEST);
        }

        String otp = String.valueOf((int)(Math.random() * 9000) + 1000);

        Otp otpEntity = otpRepository.findTopByMobileOrderByExpiryTimeDesc(mobile)
                .orElse(new Otp());

        otpEntity.setMobile(mobile);
        otpEntity.setOtp(otp);
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(otpEntity);

        System.out.println("OTP: " + otp); // replace with SMS later

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("OTP sent successfully")
                        .data(null)
                        .status(HttpStatus.OK)
                        .statusCode(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<?>> verifyOtp(@RequestBody LoginCred req) {

        String mobile = req.getIdentifier();
        String otpInput = req.getSecret();

        if (mobile == null || mobile.isEmpty()) {
            throw new ApiException("Mobile is required", HttpStatus.BAD_REQUEST);
        }

        if (otpInput == null || otpInput.isEmpty()) {
            throw new ApiException("OTP is required", HttpStatus.BAD_REQUEST);
        }

        Otp otp = otpRepository.findTopByMobileOrderByExpiryTimeDesc(mobile)
                .orElseThrow(() -> new ApiException("OTP not found", HttpStatus.NOT_FOUND));

        if (!otp.getOtp().equals(otpInput)) {
            throw new ApiException("Invalid OTP", HttpStatus.BAD_REQUEST);
        }

        if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new ApiException("OTP expired", HttpStatus.BAD_REQUEST);
        }

        // delete OTP after success
        otpRepository.delete(otp);

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("OTP verified successfully")
                        .data(null)
                        .status(HttpStatus.OK)
                        .statusCode(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}