package org.dbtalk.dbtalkbackend.controller;

import org.dbtalk.dbtalkbackend.ai.AiService;
import org.dbtalk.dbtalkbackend.dto.ApiResponse;
import org.dbtalk.dbtalkbackend.service.QueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {
    private final QueryService queryService;
private final AiService aiService;
@Autowired
    public ChatController(QueryService queryService, AiService aiService) {
    this.queryService = queryService;
    this.aiService = aiService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> chat(@RequestBody Map<String, String> req) {

        String message = req.get("message");

        String sql = aiService.generateSql(message);

        List<Map<String, Object>> result = queryService.executeSelect(sql);

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Query executed successfully")
                        .data(Map.of(
                                "sql", sql,
                                "result", result
                        ))
                        .status(HttpStatus.OK)
                        .statusCode(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}