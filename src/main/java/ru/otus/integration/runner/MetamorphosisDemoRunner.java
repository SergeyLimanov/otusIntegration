package ru.otus.integration.runner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.otus.integration.domain.Insect;
import ru.otus.integration.domain.LifeStage;
import ru.otus.integration.domain.TransformationResult;
import ru.otus.integration.gateway.MetamorphosisGateway;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Демонстрационный Runner для запуска процесса метаморфоза
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MetamorphosisDemoRunner implements CommandLineRunner {

    private final MetamorphosisGateway metamorphosisGateway;

    @Override
    public void run(String... args) throws Exception {
        log.info("\n\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║   ДЕМОНСТРАЦИЯ SPRING INTEGRATION: МЕТАМОРФОЗ БАБОЧКИ     ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        log.info("\n");

        // Демонстрация 1: Превращение яйца в гусеницу
        demonstrateTransformation("Монарх", LifeStage.EGG, 7);

        log.info("\n" + "=".repeat(60) + "\n");

        // Демонстрация 2: Превращение гусеницы в куколку
        demonstrateTransformation("Махаон", LifeStage.CATERPILLAR, 14);

        log.info("\n" + "=".repeat(60) + "\n");

        // Демонстрация 3: Превращение куколки в бабочку
        demonstrateTransformation("Павлиний глаз", LifeStage.CHRYSALIS, 10);

        log.info("\n" + "=".repeat(60) + "\n");

        // Демонстрация 4: Попытка трансформации уже взрослой бабочки
        demonstrateTransformation("Адмирал", LifeStage.BUTTERFLY, 0);

        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║              ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА                        ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        log.info("\n");
    }

    private void demonstrateTransformation(String species, LifeStage startStage, int days) {
        log.info("🦋 Демонстрация: {} на стадии {}", species, startStage.getDescription());
        log.info("");

        Insect insect = Insect.builder()
                .id(UUID.randomUUID().toString().substring(0, 8))
                .species(species)
                .currentStage(startStage)
                .stageStartTime(LocalDateTime.now())
                .daysInCurrentStage(days)
                .size(getInitialSize(startStage))
                .color(getInitialColor(startStage))
                .healthy(true)
                .notes("Начальное состояние")
                .build();

        log.info("Входные данные:");
        log.info("  ID: {}", insect.getId());
        log.info("  Вид: {}", insect.getSpecies());
        log.info("  Стадия: {}", insect.getCurrentStage().getDescription());
        log.info("  Дней в стадии: {}", insect.getDaysInCurrentStage());
        log.info("  Размер: {} мм", insect.getSize());
        log.info("  Цвет: {}", insect.getColor());
        log.info("");

        // Запускаем обработку через Integration Flow
        TransformationResult result = metamorphosisGateway.processMetamorphosis(insect);

        log.info("");
        log.info("Результат обработки:");
        log.info("  Успешно: {}", result.isSuccessful());
        log.info("  Сообщение: {}", result.getMessage());
        if (result.isSuccessful()) {
            log.info("  Новая стадия: {}", result.getCurrentStage().getDescription());
            log.info("  Новый размер: {} мм", result.getInsect().getSize());
            log.info("  Новый цвет: {}", result.getInsect().getColor());
        }
    }

    private double getInitialSize(LifeStage stage) {
        return switch (stage) {
            case EGG -> 1.0;
            case CATERPILLAR -> 5.0;
            case CHRYSALIS -> 20.0;
            case BUTTERFLY -> 50.0;
        };
    }

    private String getInitialColor(LifeStage stage) {
        return switch (stage) {
            case EGG -> "Белый";
            case CATERPILLAR -> "Зеленый";
            case CHRYSALIS -> "Коричневый";
            case BUTTERFLY -> "Разноцветный";
        };
    }
}
