# Short URL Service

Сервис сокращения ссылок, реализованный на Spring Boot.

Позволяет:

* создавать короткие ссылки для длинных URL;
* выполнять редирект по короткой ссылке;
* создавать пользовательские alias;
* задавать время жизни ссылки (TTL);
* хранить данные в PostgreSQL.

## Стек технологий

* Java 21
* Spring Boot 4
* Spring Data JPA
* PostgreSQL
* Liquibase
* Docker / Docker Compose
* Maven
* JUnit 5
* Testcontainers
* Lombok

---

## Функциональность

### Создание короткой ссылки

Создает короткую ссылку для переданного URL.

Пример:

```http
POST /api/v1/urls
```

Request:

```json
{
  "url": "https://google.com"
}
```

Response:

```json
{
  "originalUrl": "https://google.com",
  "shortCode": "ab12cd"
}
```

---

### Получение оригинального URL

```http
GET /{shortCode}
```

Пример:

```http
GET /ab12cd
```

Выполняется HTTP Redirect на оригинальную ссылку.

---

### Пользовательские ссылки (Alias)

Можно создать читаемый alias вместо автоматически сгенерированного short code.

Пример:

```json
{
  "url": "https://google.com",
  "alias": "google"
}
```

После создания ссылка будет доступна по:

```text
http://localhost:8080/google
```

---

### TTL (Time To Live)

При создании пользовательской ссылки можно указать дату истечения срока действия.

Пример:

```json
{
  "url": "https://google.com",
  "alias": "google",
  "expiresAt": "2026-12-31T23:59:59"
}
```

После истечения срока ссылка становится недоступной.

---

## Запуск через Docker

### Клонирование проекта

```bash
git clone https://github.com/RomanZhelnovachev/short-url.git
cd short-url
```

### Настройка переменных окружения

Создать файл `.env`

```env
DB_NAME=short_url
DB_USER=postgres
DB_PASSWORD=postgres
```

### Запуск

```bash
docker-compose up --build
```

Приложение будет доступно по адресу:

```text
http://localhost:8080
```

---

## Локальный запуск

### PostgreSQL

Создать базу данных:

```sql
CREATE DATABASE short_url;
```

### Настройка application.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/short_url
    username: postgres
    password: postgres
```

### Запуск

```bash
mvn spring-boot:run
```

---

## Тестирование

Запуск всех тестов:

```bash
mvn test
```

В проекте используются:

* Unit Tests
* Integration Tests
* Testcontainers PostgreSQL

---

## Архитектура

Основные сущности:

### Url

Хранит:

* оригинальный URL;
* short code;
* дату создания.

### UserLink

Хранит:

* владельца ссылки;
* alias;
* срок действия;
* связь с Url.

---

## Миграции

Для управления схемой базы данных используется Liquibase.

Миграции находятся в:

```text
src/main/resources/db/migration
```

---

## Автор

Roman Zhelnovachev

GitHub:

https://github.com/RomanZhelnovachev
