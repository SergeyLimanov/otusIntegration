package ru.otus.integration.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.MessageChannels;
import org.springframework.integration.kafka.dsl.Kafka;
import org.springframework.integration.kafka.inbound.KafkaMessageDrivenChannelAdapter;
import org.springframework.integration.kafka.outbound.KafkaProducerMessageHandler;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import ru.otus.integration.dto.AuthorRequest;
import ru.otus.integration.dto.AuthorResponse;
import ru.otus.integration.service.AuthorService;

import java.util.HashMap;
import java.util.Map;

/**
 * Конфигурация Spring Integration для работы с Kafka
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class KafkaIntegrationConfig {

    private final AuthorService authorService;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${kafka.topics.author-request}")
    private String authorRequestTopic;

    @Value("${kafka.topics.author-response}")
    private String authorResponseTopic;

    @Value("${spring.kafka.consumer.group-id}")
    private String consumerGroupId;

    /**
     * Конфигурация Consumer Factory для AuthorRequest
     */
    @Bean
    public ConsumerFactory<String, AuthorRequest> authorRequestConsumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        JsonDeserializer<AuthorRequest> deserializer = new JsonDeserializer<>(AuthorRequest.class);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        return new DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                deserializer
        );
    }

    /**
     * Конфигурация Producer Factory для AuthorResponse
     */
    @Bean
    public ProducerFactory<String, AuthorResponse> authorResponseProducerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        return new DefaultKafkaProducerFactory<>(props);
    }

    /**
     * Kafka Template для отправки AuthorResponse
     */
    @Bean
    public KafkaTemplate<String, AuthorResponse> authorResponseKafkaTemplate() {
        return new KafkaTemplate<>(authorResponseProducerFactory());
    }

    /**
     * Канал для получения запросов из Kafka
     */
    @Bean
    public MessageChannel authorRequestChannel() {
        return MessageChannels.direct("authorRequestChannel").getObject();
    }

    /**
     * Listener Container для получения запросов из Kafka
     */
    @Bean
    public KafkaMessageListenerContainer<String, AuthorRequest> authorRequestListenerContainer() {
        ContainerProperties containerProps = new ContainerProperties(authorRequestTopic);
        return new KafkaMessageListenerContainer<>(
                authorRequestConsumerFactory(),
                containerProps
        );
    }

    /**
     * Message Driven Channel Adapter для входящих сообщений
     */
    @Bean
    public KafkaMessageDrivenChannelAdapter<String, AuthorRequest> kafkaMessageDrivenChannelAdapter() {
        KafkaMessageDrivenChannelAdapter<String, AuthorRequest> adapter =
                new KafkaMessageDrivenChannelAdapter<>(authorRequestListenerContainer());
        adapter.setOutputChannelName("authorRequestChannel");
        return adapter;
    }

    /**
     * Message Handler для отправки ответов в Kafka
     */
    @Bean
    public MessageHandler kafkaMessageHandler() {
        KafkaProducerMessageHandler<String, AuthorResponse> handler =
                new KafkaProducerMessageHandler<>(authorResponseKafkaTemplate());
        handler.setTopicExpression(
                new org.springframework.expression.spel.standard.SpelExpressionParser()
                        .parseExpression("'" + authorResponseTopic + "'")
        );
        handler.setMessageKeyExpression(
                new org.springframework.expression.spel.standard.SpelExpressionParser()
                        .parseExpression("payload.requestId")
        );
        return handler;
    }

    /**
     * Integration Flow для обработки запросов авторов
     *
     * Процесс:
     * 1. Получение запроса из Kafka топика author-request-topic
     * 2. Логирование запроса
     * 3. Обработка запроса через AuthorService
     * 4. Формирование ответа
     * 5. Отправка ответа в Kafka топик author-response-topic
     */
    @Bean
    public IntegrationFlow authorRequestFlow() {
        return IntegrationFlow
                .from(kafkaMessageDrivenChannelAdapter())
                // Шаг 1: Логирование входящего запроса
                .handle(AuthorRequest.class, (payload, headers) -> {
                    log.info("=== Получен запрос из Kafka ===");
                    log.info("Request ID: {}", payload.getRequestId());
                    log.info("Author Name: {}", payload.getName());
                    return payload;
                })
                // Шаг 2: Обработка запроса
                .handle(AuthorRequest.class, (payload, headers) -> {
                    try {
                        log.info("Обработка запроса для поиска авторов...");
                        var authors = authorService.findSouthAmericanAuthorsByName(payload.getName());
                        log.info("Найдено авторов: {}", authors.size());
                        return AuthorResponse.success(payload.getRequestId(), authors);
                    } catch (Exception e) {
                        log.error("Ошибка при обработке запроса: {}", e.getMessage(), e);
                        return AuthorResponse.error(payload.getRequestId(), e.getMessage());
                    }
                })
                // Шаг 3: Логирование ответа
                .handle(AuthorResponse.class, (payload, headers) -> {
                    log.info("=== Отправка ответа в Kafka ===");
                    log.info("Request ID: {}", payload.getRequestId());
                    log.info("Success: {}", payload.isSuccess());
                    if (payload.isSuccess()) {
                        log.info("Authors count: {}", payload.getAuthors().size());
                    } else {
                        log.error("Error: {}", payload.getErrorMessage());
                    }
                    return payload;
                })
                // Шаг 4: Отправка в Kafka
                .handle(kafkaMessageHandler())
                .get();
    }
}
