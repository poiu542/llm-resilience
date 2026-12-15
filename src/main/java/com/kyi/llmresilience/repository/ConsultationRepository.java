package com.kyi.llmresilience.repository;

import com.kyi.llmresilience.domain.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConsultationRepository
        extends JpaRepository<Consultation, Long> {

    List<Consultation> findByUserId(String userId);
}