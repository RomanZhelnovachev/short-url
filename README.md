# Short URL Service

Сервис сокращения ссылок, реализованный на Spring Boot.

## Возможности

* создание коротких ссылок для длинных URL;
* публичный редирект по короткой ссылке;
* создание пользовательских alias;
* настройка времени жизни ссылки (TTL);
* хранение данных в PostgreSQL;
* автоматические миграции через Liquibase.

---

## Стек технологий

* Java 21
* Spring Boot
* Spring Data JPA
* PostgreSQL
* Liquibase
* Docker / Docker Compose
* Maven
* JUnit 5
* Testcontainers
* Lombok

---

## API

### Создание короткой ссылки

Создает короткую ссылку для указанного URL.

```http
POST /api/links
X-User-Id: 1
```

Request:

```json
{
  "originalUrl": "https://google.com"
}
```

Response:

```json
{
  "originalUrl": "https://google.com",
  "shortCode": "AbCd123"
}
```

---

### Создание пользовательского alias

При создании ссылки можно указать читаемый alias.

```http
POST /api/links
X-User-Id: 1
```

Request:

```json
{
  "originalUrl": "https://google.com",
  "alias": "google"
}
```

Response:

```json
{
  "originalUrl": "https://google.com",
  "shortCode": "AbCd123",
  "alias": "google"
}
```

---

### TTL (Time To Live)

Для пользовательской ссылки можно задать время жизни в миллисекундах.

Пример:

```http
POST /api/links
X-User-Id: 1
```

Request:

```json
{
  "originalUrl": "https://google.com",
  "alias": "google",
  "ttlMillis": 86400000
}
```

В данном примере ссылка будет активна в течение 24 часов.

После истечения срока действия ссылка становится недоступной.

При обращении к истекшей ссылке сервис возвращает:

```http
410 Gone
```

---

### Публичный редирект по короткой ссылке

Публичный редирект не требует передачи заголовка `X-User-Id`.

```http
GET /r/{shortCode}
```

Пример:

```http
GET /r/AbCd123
```

Ответ:

```http
302 Found
Location: https://google.com
```

---

### Редирект по пользовательскому alias

Для разрешения пользовательского alias требуется идентификатор владельца.

```http
GET /api/links/{alias}
X-User-Id: 1
```

Пример:

```http
GET /api/links/google
X-User-Id: 1
```

Ответ:

```http
302 Found
Location: https://google.com
```

---

### Добавление alias к существующей ссылке

```http
PUT /api/links
X-User-Id: 1
```

Request:

```json
{
  "originalUrl": "https://google.com",
  "alias": "google"
}
```

Response:

```json
{
  "originalUrl": "https://google.com",
  "shortCode": "AbCd123",
  "alias": "google"
}
```

---

## Особенности alias

Alias являются пользовательскими.

Это означает, что одинаковые alias могут существовать у разных пользователей:

```text
User 1 -> google
User 2 -> google
```

Поэтому для разрешения alias используется комбинация:

```text
ownerId + alias
```

Для публичных ссылок используется только `shortCode`.

---

## Запуск через Docker

### Клонирование проекта

```bash
git clone https://github.com/RomanZhelnovachev/short-url.git
cd short-url
```

### Настройка переменных окружения

Создать файл `.env`:

```env
DB_NAME=short_url_db
DB_USER=postgres
DB_PASSWORD=postgres
```

### Запуск

```bash
docker-compose up --build
```

После запуска приложение будет доступно по адресу:

```text
http://localhost:8080
```

---

## Локальный запуск

### Создание базы данных

```sql
CREATE DATABASE short_url_db;
```

### Настройка application.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/short_url_db
    username: postgres
    password: postgres
```

### Запуск приложения

```bash
mvn spring-boot:run
```

---

## Тестирование

Запуск всех тестов:

```bash
mvn test
```

Используются:

* Unit Tests
* Integration Tests
* Testcontainers PostgreSQL

---

## Архитектура

### Url

Содержит:

* оригинальный URL;
* shortCode;
* дату создания.

### UserLink

Содержит:

* владельца ссылки;
* пользовательский alias;
* срок действия ссылки;
* связь с Url.

---

## База данных и миграции

Для управления схемой базы данных используется Liquibase.

Файлы миграций находятся в каталоге:

```text
src/main/resources/db/changelog
```

---

## Автор

Roman Zhelnovachev

GitHub:

https://github.com/RomanZhelnovachev
