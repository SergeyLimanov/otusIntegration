package ru.otus.integration.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.otus.integration.domain.Author;
import ru.otus.integration.dto.AuthorDto;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с авторами из Южной Америки
 */
@Slf4j
@Service
public class AuthorService {

    // Имитация базы данных авторов из Южной Америки
    private final List<Author> southAmericanAuthors = new ArrayList<>();

    public AuthorService() {
        // Инициализация тестовых данных
        southAmericanAuthors.add(Author.builder().id(1L).name("Gabriel García Márquez").build());
        southAmericanAuthors.add(Author.builder().id(2L).name("Jorge Luis Borges").build());
        southAmericanAuthors.add(Author.builder().id(3L).name("Paulo Neruda").build());
        southAmericanAuthors.add(Author.builder().id(4L).name("Isabel Allende").build());
        southAmericanAuthors.add(Author.builder().id(5L).name("Mario Vargas Llosa").build());
        southAmericanAuthors.add(Author.builder().id(6L).name("Julio Cortázar").build());
        southAmericanAuthors.add(Author.builder().id(7L).name("Paulo Coelho").build());
        southAmericanAuthors.add(Author.builder().id(8L).name("Paulo Paulito").build());
    }

    /**
     * Поиск авторов из Южной Америки по имени
     *
     * @param name имя автора (может быть null или пустым - вернутся все авторы)
     * @return список авторов в формате DTO
     */
    public List<AuthorDto> findSouthAmericanAuthorsByName(String name) {
        log.info("Поиск авторов по имени: {}", name);
        
        return southAmericanAuthors.stream()
                .filter(author -> name == null || name.trim().isEmpty() || 
                        author.getName().toLowerCase().contains(name.toLowerCase()))
                .map(author -> new AuthorDto(author.getId(), author.getName()))
                .collect(Collectors.toList());
    }
}
