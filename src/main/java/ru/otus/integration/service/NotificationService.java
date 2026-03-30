package ru.otus.integration.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.otus.integration.domain.TransformationResult;

/**
 * Сервис уведомлений о результатах трансформации
 */
@Slf4j
@Service
public class NotificationService {

    public void notifyTransformationComplete(TransformationResult result) {
        if (result.isSuccessful()) {
            log.info("✓ УВЕДОМЛЕНИЕ: Трансформация успешна!");
            log.info("  Насекомое ID: {}", result.getInsect().getId());
            log.info("  Вид: {}", result.getInsect().getSpecies());
            log.info("  Стадия: {} -> {}", 
                     result.getPreviousStage().getDescription(), 
                     result.getCurrentStage().getDescription());
            log.info("  Размер: {} мм", result.getInsect().getSize());
            log.info("  Цвет: {}", result.getInsect().getColor());
            log.info("  Время: {}", result.getTransformationTime());
        } else {
            log.error("✗ УВЕДОМЛЕНИЕ: Трансформация не удалась!");
            log.error("  Насекомое ID: {}", result.getInsect().getId());
            log.error("  Причина: {}", result.getMessage());
        }
    }

    public void notifyHealthIssue(TransformationResult result) {
        log.warn("⚠ УВЕДОМЛЕНИЕ: Обнаружены проблемы со здоровьем!");
        log.warn("  Насекомое ID: {}", result.getInsect().getId());
        log.warn("  Стадия: {}", result.getInsect().getCurrentStage().getDescription());
        log.warn("  Примечания: {}", result.getInsect().getNotes());
    }
}
