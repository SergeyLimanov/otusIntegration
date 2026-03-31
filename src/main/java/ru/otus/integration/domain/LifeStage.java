package ru.otus.integration.domain;

/**
 * Стадии жизненного цикла бабочки
 */
public enum LifeStage {
    EGG("Яйцо"),
    CATERPILLAR("Гусеница"),
    CHRYSALIS("Куколка"),
    BUTTERFLY("Бабочка");

    private final String description;

    LifeStage(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
