package ru.pet.project.shulzhenko.online.store.common.core.util;

/**
 * Хранение названий топиков и групп в Kafka
 */
public final class KafkaTopicAndGroup {
    public static final String NOTIFICATION_TOPIC = "notification-topic";
    public static final String ORDER_TOPIC = "order-topic";
    public static final String INVENTORY_TOPIC = "inventory-topic";
    public static final String NOTIFICATION_GROUP = "notification-service-group";
    public static final String ORDER_GROUP = "order-service-group";
    public static final String INVENTORY_GROUP = "inventory-service-group";
}