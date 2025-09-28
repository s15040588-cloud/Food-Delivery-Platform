// docker/postgres/init.sql
-- Инициализационный скрипт для PostgreSQL
-- Создание расширений (если нужны)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Создание дополнительных ролей (если нужны)
-- CREATE ROLE read_only;
-- CREATE ROLE read_write;

-- Комментарий к базе данных
COMMENT ON DATABASE orderdb IS 'Основная база данных для сервиса заказов';