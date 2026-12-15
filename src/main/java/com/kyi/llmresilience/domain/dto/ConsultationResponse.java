package com.kyi.llmresilience.domain.dto;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class ConsultationResponse {

    private Long consultationId;
    private String response;
    private Integer latency;
    private Integer retryCount;
    private LocalDateTime createdAt;
}