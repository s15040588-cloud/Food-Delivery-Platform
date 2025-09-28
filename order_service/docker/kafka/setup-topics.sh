// docker/kafka/setup-topics.sh
#!/bin/bash

# Скрипт для настройки топиков Kafka
# Ожидание доступности Kafka
echo "Waiting for Kafka to become available..."
cub kafka-ready -b kafka:9092 1 20

# Создание топиков
echo "Creating Kafka topics..."

# Основной топик для заказов
kafka-topics --create --if-not-exists \
  --bootstrap-server kafka:9092 \
  --topic orders \
  --partitions 3 \
  --replication-factor 1 \
  --config retention.ms=604800000 \  # 7 дней
  --config cleanup.policy=delete

# Дополнительные топики (если нужны)
kafka-topics --create --if-not-exists \
  --bootstrap-server kafka:9092 \
  --topic orders-dlq \
  --partitions 1 \
  --replication-factor 1

kafka-topics --create --if-not-exists \
  --bootstrap-server kafka:9092 \
  --topic payments \
  --partitions 3 \
  --replication-factor 1

# Просмотр созданных топиков
echo "Listing topics:"
kafka-topics --list --bootstrap-server kafka:9092

echo "Kafka topics setup completed successfully"