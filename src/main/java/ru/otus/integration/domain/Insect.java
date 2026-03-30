package ru.otus.integration.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Доменная сущность - насекомое в процессе метаморфоза
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Insect {
    
    private String id;
    private String species; // Вид бабочки
    private LifeStage currentStage;
    private LocalDateTime stageStartTime;
    private int daysInCurrentStage;
    private double size; // Размер в мм
    private String color;
    private boolean healthy;
    private String notes;

    public void evolveToNextStage() {
        switch (currentStage) {
            case EGG -> {
                currentStage = LifeStage.CATERPILLAR;
                size = 5.0;
                color = "Зеленый";
            }
            case CATERPILLAR -> {
                currentStage = LifeStage.CHRYSALIS;
                size = 20.0;
                color = "Коричневый";
            }
            case CHRYSALIS -> {
                currentStage = LifeStage.BUTTERFLY;
                size = 50.0;
                color = "Разноцветный";
            }
            case BUTTERFLY -> {
                // Уже финальная стадия
            }
        }
        stageStartTime = LocalDateTime.now();
        daysInCurrentStage = 0;
    }
}
