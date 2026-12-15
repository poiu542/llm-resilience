package com.kyi.llmresilience.service;

import com.kyi.llmresilience.domain.Consultation;
import com.kyi.llmresilience.domain.dto.ConsultationRequest;
import com.kyi.llmresilience.domain.dto.ConsultationResponse;
import com.kyi.llmresilience.repository.ConsultationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final LlmApiService llmApiService;
    private final RedisService redisService;

    public ConsultationResponse consult(ConsultationRequest request) {

        // 급증 감지 확인
        boolean isSurge = redisService.checkAndCount(request.getUserId());
        if (isSurge) {
            throw new RuntimeException("TOO_MANY_REQUESTS");
        }

        long startTime = System.currentTimeMillis();

        // CompletableFuture로 비동기 호출
        CompletableFuture<String> future = llmApiService.call(request.getMessage());

        // 결과 기다림 (.get())
        String llmResponse;
        try {
            llmResponse = future.get();
        } catch (Exception e) {
            throw new RuntimeException("LLM API 호출 실패", e);
        }

        long latency = System.currentTimeMillis() - startTime;

        Consultation consultation = Consultation.builder()
                .userId(request.getUserId())
                .message(request.getMessage())
                .response(llmResponse)
                .latency((int) latency)
                .retryCount(0)
                .status("SUCCESS")
                .build();

        Consultation saved = consultationRepository.save(consultation);

        return ConsultationResponse.builder()
                .consultationId(saved.getId())
                .response(saved.getResponse())
                .latency(saved.getLatency())
                .retryCount(saved.getRetryCount())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    public List<ConsultationResponse> getHistory(String userId) {
        return consultationRepository.findByUserId(userId)
                .stream()
                .map(c -> ConsultationResponse.builder()
                        .consultationId(c.getId())
                        .response(c.getResponse())
                        .latency(c.getLatency())
                        .retryCount(c.getRetryCount())
                        .createdAt(c.getCreatedAt())
                        .build())
                .toList();
    }
}