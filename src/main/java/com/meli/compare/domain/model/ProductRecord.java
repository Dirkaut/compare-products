package com.meli.compare.domain.model;

import java.util.Map;

public record ProductRecord(
        String id,
        String name,
        String description,
        Double price,
        String size,
        Double weight,
        String color,
        Map<String, Object> specifications
) {
}

