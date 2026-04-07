package org.dbtalk.dbtalkbackend.dto;

import lombok.*;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    private HttpStatus status;
    private int statusCode;

    private LocalDateTime timestamp;
}