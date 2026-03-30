package ru.otus.integration.gateway;

import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.MessagingGateway;
import ru.otus.integration.domain.Insect;
import ru.otus.integration.domain.TransformationResult;

/**
 * Messaging Gateway для запуска процесса метаморфоза
 */
@MessagingGateway
public interface MetamorphosisGateway {

    /**
     * Запускает полный цикл обработки насекомого через Integration Flow
     * 
     * @param insect насекомое для обработки
     * @return результат трансформации
     */
    @Gateway(requestChannel = "metamorphosisFlow.input")
    TransformationResult processMetamorphosis(Insect insect);
}
