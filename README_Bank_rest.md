# Система Управления Банковскими Картами

## О проекте

Это backend-приложение на Java (Spring Boot) для управления банковскими картами в рамках тестового задания Effective Mobile.  
Функционал включает:

- Создание, просмотр и управление банковскими картами
- Переводы между своими картами
- Аутентификация и авторизация с использованием JWT
- Роли пользователей: ADMIN и USER
- Безопасность данных, включая маскирование номеров карт
- Работа с базой данных PostgreSQL с миграциями через Liquibase

## Как запустить проект

### Требования

- Java 17+
- Gradle
- Docker и Docker Compose

### Шаги

- клонировать репозиторий https://github.com/LenKoval/effective_mobile_test
- перейти в директорию `cd effective_mobile-test`
- запустить контейнеры через Docker Compose `docker-compose up --build`
- убедиться что запущены PostgreSQL база данных (порт 5432) и приложение Spring Boot (порт 8080)
- открыть в браузере Swagger UI для работы с API http://localhost:8080/swagger-ui.html
- для остановки и удаления контейнеров выполнить `docker-compose down`

### Технологии
Язык программирования: Java 17
Фреймворк: Spring Boot
Безопасность: Spring Security, JWT
База данных: PostgreSQL
Миграции БД: Liquibase
Тестирование: JUnit 5, Mockito
Контейнеризация: Docker, Docker Compose
Документация: OpenAPI (Swagger)
Сборщик: Gradle
