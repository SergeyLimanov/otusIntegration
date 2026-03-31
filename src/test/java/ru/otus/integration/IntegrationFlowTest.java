package ru.otus.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.otus.integration.domain.Insect;
import ru.otus.integration.domain.LifeStage;
import ru.otus.integration.domain.TransformationResult;
import ru.otus.integration.gateway.MetamorphosisGateway;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для Integration Flow
 */
@SpringBootTest
class IntegrationFlowTest {

    @Autowired
    private MetamorphosisGateway metamorphosisGateway;

    @Test
    void testEggToCaterpillarTransformation() {
        // Given
        Insect insect = createInsect(LifeStage.EGG, 7);

        // When
        TransformationResult result = metamorphosisGateway.processMetamorphosis(insect);

        // Then
        assertTrue(result.isSuccessful());
        assertEquals(LifeStage.EGG, result.getPreviousStage());
        assertEquals(LifeStage.CATERPILLAR, result.getCurrentStage());
        assertEquals(LifeStage.CATERPILLAR, result.getInsect().getCurrentStage());
    }

    @Test
    void testCaterpillarToChrysalisTransformation() {
        // Given
        Insect insect = createInsect(LifeStage.CATERPILLAR, 14);

        // When
        TransformationResult result = metamorphosisGateway.processMetamorphosis(insect);

        // Then
        assertTrue(result.isSuccessful());
        assertEquals(LifeStage.CATERPILLAR, result.getPreviousStage());
        assertEquals(LifeStage.CHRYSALIS, result.getCurrentStage());
    }

    @Test
    void testChrysalisToButterflyTransformation() {
        // Given
        Insect insect = createInsect(LifeStage.CHRYSALIS, 10);

        // When
        TransformationResult result = metamorphosisGateway.processMetamorphosis(insect);

        // Then
        assertTrue(result.isSuccessful());
        assertEquals(LifeStage.CHRYSALIS, result.getPreviousStage());
        assertEquals(LifeStage.BUTTERFLY, result.getCurrentStage());
    }

    @Test
    void testButterflyCannotTransform() {
        // Given
        Insect insect = createInsect(LifeStage.BUTTERFLY, 0);

        // When
        TransformationResult result = metamorphosisGateway.processMetamorphosis(insect);

        // Then
        assertFalse(result.isSuccessful());
        assertEquals(LifeStage.BUTTERFLY, result.getPreviousStage());
        assertEquals(LifeStage.BUTTERFLY, result.getCurrentStage());
    }

    @Test
    void testNotReadyForTransformation() {
        // Given - насекомое с недостаточным количеством дней
        Insect insect = createInsect(LifeStage.EGG, 3);

        // When
        TransformationResult result = metamorphosisGateway.processMetamorphosis(insect);

        // Then
        // Subflow должен добавить необходимые дни, и трансформация должна пройти
        assertTrue(result.isSuccessful());
        assertEquals(LifeStage.CATERPILLAR, result.getCurrentStage());
    }

    @Test
    void testHealthCheckAndGrowth() {
        // Given
        Insect insect = createInsect(LifeStage.CATERPILLAR, 14);
        double initialSize = insect.getSize();

        // When
        TransformationResult result = metamorphosisGateway.processMetamorphosis(insect);

        // Then
        assertTrue(result.isSuccessful());
        // Размер должен измениться после роста и трансформации
        assertNotEquals(initialSize, result.getInsect().getSize());
    }

    private Insect createInsect(LifeStage stage, int days) {
        return Insect.builder()
                .id(UUID.randomUUID().toString().substring(0, 8))
                .species("Test Species")
                .currentStage(stage)
                .stageStartTime(LocalDateTime.now())
                .daysInCurrentStage(days)
                .size(getInitialSize(stage))
                .color(getInitialColor(stage))
                .healthy(true)
                .notes("Test insect")
                .build();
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
