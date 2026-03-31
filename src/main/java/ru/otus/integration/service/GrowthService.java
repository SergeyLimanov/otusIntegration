package ru.otus.integration.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.otus.integration.domain.Insect;
import ru.otus.integration.domain.LifeStage;

/**
 * Сервис роста и развития насекомого
 */
@Slf4j
@Service
public class GrowthService {

    public Insect processGrowth(Insect insect) {
        log.info("Обработка роста насекомого: {} на стадии {}", 
                 insect.getId(), insect.getCurrentStage());
        
        // Увеличиваем дни в текущей стадии
        insect.setDaysInCurrentStage(insect.getDaysInCurrentStage() + 1);
        
        // Увеличиваем размер в зависимости от стадии
        double growthRate = switch (insect.getCurrentStage()) {
            case EGG -> 0.1;
            case CATERPILLAR -> 2.0;
            case CHRYSALIS -> 0.5;
            case BUTTERFLY -> 0.0;
        };
        
        insect.setSize(insect.getSize() + growthRate);
        log.info("Насекомое {} выросло до {} мм", insect.getId(), insect.getSize());
        
        return insect;
    }

    public boolean isReadyForTransformation(Insect insect) {
        int requiredDays = switch (insect.getCurrentStage()) {
            case EGG -> 7;
            case CATERPILLAR -> 14;
            case CHRYSALIS -> 10;
            case BUTTERFLY -> Integer.MAX_VALUE; // Уже финальная стадия
        };
        
        boolean ready = insect.getDaysInCurrentStage() >= requiredDays;
        log.info("Насекомое {} готово к трансформации: {}", insect.getId(), ready);
        return ready;
    }
}
