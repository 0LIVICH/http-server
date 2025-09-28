package ru.netology;

import java.io.BufferedOutputStream;

/**
 * Функциональный интерфейс для обработки HTTP запросов
 */
@FunctionalInterface
public interface Handler {
    void handle(Request request, BufferedOutputStream responseStream);
}
