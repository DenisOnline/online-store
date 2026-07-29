package ru.pet.project.shulzhenko.online.store.order.service.utils;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskStatus;

/**
 * Утилитный класс для конвертации статуса задачи в строку и обратно
 */
@Converter(autoApply = true)
public class RetryableTaskStatusConverter implements AttributeConverter<RetryableTaskStatus, String> {

    @Override
    public String convertToDatabaseColumn(RetryableTaskStatus status) {
        if (status == null) {
            return null;
        }
        return status.getValue();
    }

    @Override
    public RetryableTaskStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return RetryableTaskStatus.fromValue(dbData);
    }
}
