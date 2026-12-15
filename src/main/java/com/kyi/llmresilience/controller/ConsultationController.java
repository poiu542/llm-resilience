package com.kyi.llmresilience.controller;

import com.kyi.llmresilience.domain.dto.ConsultationRequest;
import com.kyi.llmresilience.domain.dto.ConsultationResponse;
import com.kyi.llmresilience.service.ConsultationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consultations")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;

    // API 1: LLM 호출 요청
    @PostMapping
    public ResponseEntity<?> consult(
            @Valid @RequestBody ConsultationRequest request) {
        try {
            ConsultationResponse response = consultationService.consult(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if ("TOO_MANY_REQUESTS".equals(e.getMessage())) {
                return ResponseEntity
                        .status(HttpStatus.TOO_MANY_REQUESTS)
                        .body(Map.of(
                                "error", "TOO_MANY_REQUESTS",
                                "message", "요청이 너무 많습니다. 잠시 후 다시 시도해주세요.",
                                "retryAfter", 60
                        ));
            }
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "error", "SERVICE_UNAVAILABLE",
                            "message", "일시적인 오류가 발생했습니다."
                    ));
        }
    }

    // API 2: 상담 이력 조회
    @GetMapping("/{userId}")
    public ResponseEntity<List<ConsultationResponse>> getHistory(
            @PathVariable String userId) {
        List<ConsultationResponse> history = consultationService.getHistory(userId);
        return ResponseEntity.ok(history);
    }
}