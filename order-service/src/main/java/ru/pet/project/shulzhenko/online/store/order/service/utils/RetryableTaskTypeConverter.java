package ru.pet.project.shulzhenko.online.store.order.service.utils;

import jakarta.persistence.AttributeConverter;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;

public class RetryableTaskTypeConverter implements AttributeConverter<RetryableTaskType, String> {

    @Override
    public String convertToDatabaseColumn(RetryableTaskType status) {
        if (status == null) {
            return null;
        }
        return status.getValue();
    }

    @Override
    public RetryableTaskType convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return RetryableTaskType.fromValue(dbData);
    }
}