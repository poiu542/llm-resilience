package com.kyi.llmresilience.service;

import com.kyi.llmresilience.domain.Consultation;
import com.kyi.llmresilience.domain.dto.ConsultationRequest;
import com.kyi.llmresilience.domain.dto.ConsultationResponse;
import com.kyi.llmresilience.repository.ConsultationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;

    @Mock
    private LlmApiService llmApiService;

    @Mock
    private RedisService redisService;

    @InjectMocks
    private ConsultationService consultationService;

    @Test
    @DisplayName("정상 요청 시 LLM 응답을 반환한다")
    void consult_success() throws Exception {
        // given
        ConsultationRequest request = new ConsultationRequest("user1", "테스트 메시지");

        when(redisService.checkAndCount(anyString())).thenReturn(false);
        when(llmApiService.call(anyString()))
                .thenReturn(CompletableFuture.completedFuture("LLM 응답입니다"));
        when(consultationRepository.save(any()))
                .thenReturn(Consultation.builder()
                        .userId("user1")
                        .message("테스트")
                        .response("LLM 응답입니다")
                        .latency(100)
                        .retryCount(0)
                        .status("SUCCESS")
                        .build());

        // when
        ConsultationResponse response = consultationService.consult(request);

        // then
        assertThat(response.getResponse()).isEqualTo("LLM 응답입니다");
        verify(consultationRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("급증 감지 시 TOO_MANY_REQUESTS 예외 발생")
    void consult_surgeDetected_throwsException() {
        // given
        ConsultationRequest request = new ConsultationRequest("user1", "테스트 메시지");
        when(redisService.checkAndCount(anyString())).thenReturn(true);

        // when & then
        assertThatThrownBy(() -> consultationService.consult(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("TOO_MANY_REQUESTS");

        verify(llmApiService, never()).call(anyString());
    }
}