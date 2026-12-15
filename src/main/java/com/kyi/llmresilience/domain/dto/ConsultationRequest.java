package com.kyi.llmresilience.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationRequest {

    @NotBlank(message = "userId는 필수입니다")
    private String userId;

    @NotBlank(message = "message는 필수입니다")
    @Size(min = 1, max = 500, message = "message는 1~500자 이내여야 합니다")
    private String message;
}