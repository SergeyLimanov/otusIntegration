package ru.otus.integration.domain;

import lombok.*;

/**
 * Доменная модель автора
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Author {
    private Long id;
    private String name;
}
