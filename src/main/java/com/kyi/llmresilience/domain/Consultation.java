package com.kyi.llmresilience.domain;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultations")
@Getter
@NoArgsConstructor
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String userId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(columnDefinition = "TEXT")
    private String response;

    @Column
    private Integer latency;

    @Column
    private Integer retryCount = 0;

    @Column(length = 20)
    private String status = "SUCCESS";

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Builder
    public Consultation(String userId, String message, String response,
                        Integer latency, Integer retryCount, String status) {
        this.userId = userId;
        this.message = message;
        this.response = response;
        this.latency = latency;
        this.retryCount = retryCount;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }
}