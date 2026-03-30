package ru.otus.integration.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.otus.integration.domain.Insect;
import ru.otus.integration.domain.LifeStage;
import ru.otus.integration.domain.TransformationResult;

import java.time.LocalDateTime;

/**
 * Сервис трансформации насекомого в следующую стадию
 */
@Slf4j
@Service
public class TransformationService {

    public TransformationResult transform(Insect insect) {
        log.info("Начало трансформации насекомого: {} из стадии {}", 
                 insect.getId(), insect.getCurrentStage());
        
        LifeStage previousStage = insect.getCurrentStage();
        
        if (previousStage == LifeStage.BUTTERFLY) {
            log.warn("Насекомое {} уже достигло финальной стадии", insect.getId());
            return TransformationResult.builder()
                    .insect(insect)
                    .previousStage(previousStage)
                    .currentStage(previousStage)
                    .transformationTime(LocalDateTime.now())
                    .successful(false)
                    .message("Уже достигнута финальная стадия - Бабочка")
                    .build();
        }
        
        if (!insect.isHealthy()) {
            log.error("Невозможно трансформировать нездоровое насекомое: {}", insect.getId());
            return TransformationResult.builder()
                    .insect(insect)
                    .previousStage(previousStage)
                    .currentStage(previousStage)
                    .transformationTime(LocalDateTime.now())
                    .successful(false)
                    .message("Трансформация невозможна: насекомое нездорово")
                    .build();
        }
        
        // Выполняем трансформацию
        insect.evolveToNextStage();
        
        log.info("Трансформация завершена: {} -> {}", 
                 previousStage, insect.getCurrentStage());
        
        return TransformationResult.builder()
                .insect(insect)
                .previousStage(previousStage)
                .currentStage(insect.getCurrentStage())
                .transformationTime(LocalDateTime.now())
                .successful(true)
                .message(String.format("Успешная трансформация: %s -> %s", 
                        previousStage.getDescription(), 
                        insect.getCurrentStage().getDescription()))
                .build();
    }
}
