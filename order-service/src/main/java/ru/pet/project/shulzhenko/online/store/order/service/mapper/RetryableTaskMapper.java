package ru.pet.project.shulzhenko.online.store.order.service.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskStatus;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", imports = {UUID.class, Instant.class, RetryableTaskStatus.class})
public interface RetryableTaskMapper {

    ObjectMapper MAPPER = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "payload", source = "payload", qualifiedByName = "convertObjectToJson")
    @Mapping(target = "retryTime", expression = "java(Instant.now())")
    @Mapping(target = "status", expression = "java(RetryableTaskStatus.IN_PROGRESS)")
    <T> RetryableTask toRetryableTask(Object payload, RetryableTaskType type);

    @Named("convertObjectToJson")
    default String convertObjectToJson(Object payload) {
        try {
            return MAPPER.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting payload to JSON", e);
        }
    }

    @Named("convertJsonToOrder")
    default <T> T convertJsonToPayload(String json, Class<T> clazz) {
        try {
            return MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert JSON", e);
        }
    }

    @Named("convertJsonToList")
    default <T> List<T> convertJsonToList(String json, Class<T> clazz) {
        try {
            JavaType type = MAPPER.getTypeFactory().constructCollectionType(List.class, clazz);
            return MAPPER.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert JSON list", e);
        }
    }
}