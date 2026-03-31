package ru.otus.integration.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.otus.integration.domain.Insect;

import java.util.Random;

/**
 * Сервис проверки здоровья насекомого
 */
@Slf4j
@Service
public class HealthCheckService {

    private final Random random = new Random();

    public Insect checkHealth(Insect insect) {
        log.info("Проверка здоровья насекомого: {} на стадии {}", 
                 insect.getId(), insect.getCurrentStage());
        
        // Симуляция проверки здоровья (90% шанс быть здоровым)
        boolean isHealthy = random.nextInt(100) < 90;
        insect.setHealthy(isHealthy);
        
        if (!isHealthy) {
            log.warn("Обнаружены проблемы со здоровьем у насекомого: {}", insect.getId());
            insect.setNotes("Требуется дополнительный уход");
        } else {
            log.info("Насекомое {} здорово", insect.getId());
        }
        
        return insect;
    }
}
