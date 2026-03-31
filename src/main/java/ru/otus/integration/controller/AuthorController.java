package ru.otus.integration.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.otus.integration.dto.AuthorDto;
import ru.otus.integration.service.AuthorService;

import java.util.List;

/**
 * REST контроллер для работы с авторами из Южной Америки
 */
@Slf4j
@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    /**
     * Получить авторов из Южной Америки по имени
     *
     * @param name имя автора (опционально, если не указано - вернутся все авторы)
     * @return список авторов
     */
    @GetMapping("/south-america")
    public ResponseEntity<List<AuthorDto>> getSouthAmericanAuthors(
            @RequestParam(required = false) String name) {
        
        log.info("REST запрос: получение авторов Южной Америки, имя: {}", name);

        List<AuthorDto> authors = authorService.findSouthAmericanAuthorsByName(name);

        log.info("Возвращено авторов: {}", authors.size());
        return ResponseEntity.ok(authors);
    }
}
