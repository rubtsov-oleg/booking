# Hotel Booking System

Микросервисная система бронирования отелей, построенная на Spring Boot 3.5.x и Spring Cloud.

## Архитектура

Система состоит из 4 микросервисов:

1. **Discovery Service** (порт 8761) - Eureka Server для регистрации сервисов
2. **Gateway Service** (порт 8080) - API Gateway с маршрутизацией и аутентификацией
3. **Hotel Service** (порт 8082) - Управление отелями и номерами
4. **Booking Service** (порт 8081) - Бронирования и аутентификация пользователей

## Технологии

- Java 17+
- Spring Boot 3.5.x
- Spring Cloud (Gateway, Eureka)
- Spring Security + JWT
- Spring Data JPA + H2 (in-memory)
- Lombok, MapStruct
- Swagger/OpenAPI

## Запуск системы

### 1. Запуск Discovery Service
```bash
cd discovery-service
mvn spring-boot:run
```

### 2. Запуск Hotel Service
```bash
cd hotel-service
mvn spring-boot:run
```

### 3. Запуск Booking Service
```bash
cd booking-service
mvn spring-boot:run
```

### 4. Запуск Gateway Service
```bash
cd gateway-service
mvn spring-boot:run
```

## API Endpoints

### Аутентификация (через Gateway: http://localhost:8080)

- `POST /user/register` - Регистрация пользователя
- `POST /user/auth` - Авторизация пользователя
- `POST /refresh-token` - Обновление токена

### Управление пользователями (ADMIN)

- `POST /user` - Создание пользователя
- `PATCH /user?userId={id}` - Обновление пользователя
- `DELETE /user?userId={id}` - Удаление пользователя

### Бронирования (USER)

- `POST /booking` - Создание бронирования
- `GET /bookings` - История бронирований пользователя
- `GET /booking/{id}` - Получение бронирования по ID
- `DELETE /booking/{id}` - Отмена бронирования

### Отели и номера (USER/ADMIN)

- `GET /api/hotels` - Список отелей
- `GET /api/rooms?startDate={date}&endDate={date}` - Доступные номера
- `GET /api/rooms/recommend?startDate={date}&endDate={date}` - Рекомендуемые номера

### Административные операции (ADMIN)

- `POST /api/hotels` - Создание отеля
- `POST /api/rooms?hotelId={id}` - Создание номера
- `PUT /api/hotels/{id}` - Обновление отеля
- `PUT /api/rooms/{id}` - Обновление номера
- `DELETE /api/hotels/{id}` - Удаление отеля
- `DELETE /api/rooms/{id}` - Удаление номера

## Swagger UI

- Hotel Service: http://localhost:8082/swagger-ui.html
- Booking Service: http://localhost:8081/swagger-ui.html

## Базы данных (H2 Console)

- Hotel Service: http://localhost:8082/h2-console
- Booking Service: http://localhost:8081/h2-console

## Особенности реализации

### Двухшаговая согласованность
При создании бронирования:
1. Booking Service создает бронирование в статусе PENDING
2. Вызывается Hotel Service для подтверждения доступности номера
3. При успехе - статус CONFIRMED, при ошибке - CANCELLED с компенсацией

### Идемпотентность
Все операции используют `requestId` для предотвращения дублирования при повторах.

### Безопасность
- JWT токены с сроком действия 1 час
- Роли: USER (личные операции), ADMIN (управление системой)
- Каждый сервис проверяет JWT самостоятельно

### Равномерная загрузка номеров
Система ведет статистику `times_booked` для каждого номера и предлагает наименее загруженные номера при автоподборе.

## Расширенные возможности

### Пагинация и фильтры бронирований
- `GET /bookings?page=0&size=20&status=CONFIRMED` - получение бронирований с пагинацией и фильтрацией по статусу

### Фильтры и сортировка номеров (ADMIN)
- `GET /api/rooms/all?hotelId={id}&available=true&sortBy=timesBooked&sortOrder=DESC` - получение всех номеров с фильтрами и сортировкой
- `GET /api/rooms/statistics?hotelId={id}` - статистика загруженности номеров

### Защита от race conditions
- Оптимистичная блокировка через `@Version` в Room entity
- Обработка `OptimisticLockingFailureException` с возвратом 409

## Тестирование

### Запуск тестов
```bash
# Все тесты
mvn test

# Только Booking Service
cd booking-service && mvn test

# Только Hotel Service
cd hotel-service && mvn test
```

### Тестовые данные
После запуска сервисов доступны:
- **Admin**: username=`admin`, password=`password`


