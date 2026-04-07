package org.dbtalk.dbtalkbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.dbtalk.dbtalkbackend.dto.*;
import org.dbtalk.dbtalkbackend.service.UserDatabaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/databases")
@RequiredArgsConstructor
public class UserDatabaseController {

    private final UserDatabaseService userDatabaseService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> registerDatabase(
            @Valid @RequestBody RegisterDatabaseDto dto
    ) {

        return userDatabaseService.registerDatabase(dto);
    }
}