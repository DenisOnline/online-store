package ru.pet.project.shulzhenko.online.store.common.core.util;

import lombok.Getter;

/**
 * Кастомный Claims для указывается тип токена access или refresh
 */
@Getter
public enum CustomClaims {

    /**
     * Тип токена access или refresh
     */
    TYPE("type");

    private final String message;

    CustomClaims(String message) { this.message = message; }

}