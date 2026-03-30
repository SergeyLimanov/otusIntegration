package ru.otus.integration.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.MessageChannels;
import org.springframework.messaging.MessageChannel;
import ru.otus.integration.domain.Insect;
import ru.otus.integration.domain.LifeStage;
import ru.otus.integration.domain.TransformationResult;
import ru.otus.integration.service.GrowthService;
import ru.otus.integration.service.HealthCheckService;
import ru.otus.integration.service.NotificationService;
import ru.otus.integration.service.TransformationService;

import java.time.LocalDateTime;

/**
 * Конфигурация Spring Integration Flow
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class IntegrationConfig {

    private final HealthCheckService healthCheckService;
    private final GrowthService growthService;
    private final TransformationService transformationService;
    private final NotificationService notificationService;

    /**
     * Основной канал для обработки метаморфоза
     */
    @Bean
    public MessageChannel metamorphosisChannel() {
        return MessageChannels.direct("metamorphosisChannel").getObject();
    }

    /**
     * Канал для здоровых насекомых
     */
    @Bean
    public MessageChannel healthyChannel() {
        return MessageChannels.direct("healthyChannel").getObject();
    }

    /**
     * Канал для нездоровых насекомых
     */
    @Bean
    public MessageChannel unhealthyChannel() {
        return MessageChannels.direct("unhealthyChannel").getObject();
    }

    /**
     * Канал для готовых к трансформации насекомых
     */
    @Bean
    public MessageChannel readyForTransformationChannel() {
        return MessageChannels.direct("readyForTransformationChannel").getObject();
    }

    /**
     * Канал для насекомых, которым нужно больше времени
     */
    @Bean
    public MessageChannel needMoreTimeChannel() {
        return MessageChannels.direct("needMoreTimeChannel").getObject();
    }

    /**
     * Главный Integration Flow для процесса метаморфоза
     * 
     * Процесс:
     * 1. Проверка здоровья
     * 2. Routing: здоровые -> дальше, нездоровые -> subflow лечения
     * 3. Обработка роста
     * 4. Проверка готовности к трансформации
     * 5. Routing: готовые -> трансформация, не готовые -> subflow ожидания
     * 6. Трансформация
     * 7. Уведомление о результате
     */
    @Bean
    public IntegrationFlow metamorphosisFlow() {
        return IntegrationFlow.from("metamorphosisChannel")
                // Шаг 1: Проверка здоровья
                .handle(Insect.class, (payload, headers) -> {
                    log.info("=== Начало обработки насекомого: {} ===", payload.getId());
                    return healthCheckService.checkHealth(payload);
                })
                // Шаг 2: Routing по состоянию здоровья
                .<Insect, Boolean>route(
                        Insect::isHealthy,
                        mapping -> mapping
                                .subFlowMapping(true, sf -> sf
                                        .channel("healthyChannel")
                                )
                                .subFlowMapping(false, sf -> sf
                                        .channel("unhealthyChannel")
                                        // Subflow для нездоровых насекомых
                                        .handle((payload, headers) -> {
                                            log.warn("Насекомое {} направлено на лечение", 
                                                    ((Insect) payload).getId());
                                            return treatmentSubflow((Insect) payload);
                                        })
                                )
                )
                // Шаг 3: Обработка роста
                .handle(Insect.class, (payload, headers) -> {
                    return growthService.processGrowth(payload);
                })
                // Шаг 4: Routing по готовности к трансформации
                .<Insect, Boolean>route(
                        insect -> growthService.isReadyForTransformation(insect),
                        mapping -> mapping
                                .subFlowMapping(true, sf -> sf
                                        .channel("readyForTransformationChannel")
                                )
                                .subFlowMapping(false, sf -> sf
                                        .channel("needMoreTimeChannel")
                                        // Subflow для насекомых, которым нужно больше времени
                                        .handle((payload, headers) -> {
                                            return waitingSubflow((Insect) payload);
                                        })
                                )
                )
                // Шаг 5: Трансформация
                .handle(Insect.class, (payload, headers) -> {
                    return transformationService.transform(payload);
                })
                // Шаг 6: Routing результата для уведомлений
                .<TransformationResult, Boolean>route(
                        TransformationResult::isSuccessful,
                        mapping -> mapping
                                .subFlowMapping(true, sf -> sf
                                        .handle((payload, headers) -> {
                                            notificationService.notifyTransformationComplete(
                                                    (TransformationResult) payload);
                                            return payload;
                                        })
                                )
                                .subFlowMapping(false, sf -> sf
                                        .handle((payload, headers) -> {
                                            notificationService.notifyHealthIssue(
                                                    (TransformationResult) payload);
                                            return payload;
                                        })
                                )
                )
                .get();
    }

    /**
     * Subflow для лечения нездоровых насекомых
     */
    private Insect treatmentSubflow(Insect insect) {
        log.info(">>> Subflow: Лечение насекомого {}", insect.getId());
        
        // Симуляция лечения
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // После лечения насекомое становится здоровым
        insect.setHealthy(true);
        insect.setNotes("Прошло курс лечения");
        
        log.info(">>> Subflow: Лечение завершено для {}", insect.getId());
        return insect;
    }

    /**
     * Subflow для насекомых, которым нужно больше времени для роста
     */
    private Insect waitingSubflow(Insect insect) {
        log.info(">>> Subflow: Насекомое {} нуждается в дополнительном времени", 
                insect.getId());
        
        // Добавляем дни для достижения готовности
        int daysNeeded = switch (insect.getCurrentStage()) {
            case EGG -> 7;
            case CATERPILLAR -> 14;
            case CHRYSALIS -> 10;
            case BUTTERFLY -> 0;
        };
        
        insect.setDaysInCurrentStage(daysNeeded);
        
        log.info(">>> Subflow: Насекомое {} теперь готово к трансформации", insect.getId());
        return insect;
    }

    /**
     * Дополнительный Flow для массовой обработки
     */
    @Bean
    public IntegrationFlow batchMetamorphosisFlow() {
        return IntegrationFlow.from("batchMetamorphosisChannel")
                .<Iterable<Insect>>split()
                .channel("metamorphosisChannel")
                .get();
    }
}
