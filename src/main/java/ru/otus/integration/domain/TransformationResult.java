package ru.otus.integration.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Результат трансформации насекомого
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransformationResult {
    
    private Insect insect;
    private LifeStage previousStage;
    private LifeStage currentStage;
    private LocalDateTime transformationTime;
    private boolean successful;
    private String message;
}
