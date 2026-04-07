package org.dbtalk.dbtalkbackend.service;

import lombok.RequiredArgsConstructor;
import org.dbtalk.dbtalkbackend.dto.*;
import org.dbtalk.dbtalkbackend.entity.*;
import org.dbtalk.dbtalkbackend.repository.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserDatabaseService {

    private final UserDatabaseRepository userDatabaseRepository;
    private final UserRepository userRepository;
    private final SchemaService schemaService;

    public ResponseEntity<ApiResponse<?>> registerDatabase(RegisterDatabaseDto dto) {

        // ✅ 1. Test Connection FIRST
        if (!testConnection(dto)) {
            throw new ApiException("Database connection failed. Check credentials.", HttpStatus.BAD_REQUEST);
        }

        // ✅ 2. Get User (replace with auth later)
        User user = userRepository.findById(1L)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        // ✅ 3. Save DB
        UserDatabase db = new UserDatabase();
        db.setUser(user);
        db.setDbName(dto.getDbName());
        db.setDbType(dto.getDbType());
        db.setHost(dto.getHost());
        db.setPort(dto.getPort());
        db.setUsername(dto.getUsername());
        db.setPassword(dto.getPassword());
        db.setStatus("ACTIVE");

        userDatabaseRepository.save(db);
        schemaService.extractAndStoreSchema(db.getId());
        // ✅ 4. Response
        ApiResponse<?> response = ApiResponse.builder()
                .success(true)
                .message("Database registered successfully")
                .data(db.getId())
                .status(HttpStatus.CREATED)
                .statusCode(201)
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 🔥 Connection Test Method
    private boolean testConnection(RegisterDatabaseDto dto) {
        try {
            String url = "jdbc:mysql://" + dto.getHost() + ":" + dto.getPort() + "/" + dto.getDbName();

            try (Connection conn = DriverManager.getConnection(
                    url,
                    dto.getUsername(),
                    dto.getPassword()
            )) {
                return conn != null && !conn.isClosed();
            }

        } catch (Exception e) {
            return false;
        }
    }
}