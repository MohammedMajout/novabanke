package com.novabank.novabank.parametre.dto;

import com.novabank.novabank.parametre.entity.AppParameter;

import java.time.LocalDateTime;

public record ParameterResponse (
        String key,
        String value,
        String description,
        LocalDateTime updatedAt,
        String updatedBy
){
    public static ParameterResponse from(AppParameter p){
    LocalDateTime lastChange = p.getUpdatedAt() != null ? p.getUpdatedAt() : p.getCreatedAt();
    String lastAuthor = p.getUpdatedBy() != null ? p.getUpdatedBy() : p.getCreatedBy();
        return new ParameterResponse(p.getKey(), p.getValue(), p.getDescription(), lastChange, lastAuthor);
    }

}
