package com.meli.compare.infrastructure.adapters.in.web;

import com.meli.compare.application.port.in.IGetProductComparisonUseCase;
import com.meli.compare.domain.service.ComparisonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final IGetProductComparisonUseCase comparisonService;

    public ProductController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @GetMapping("/compare")
    public Mono<ResponseEntity<List<Map<String, Object>>>> compare(
            @RequestParam List<String> ids,
            @RequestParam(required = false) List<String> fields
    ) {
        return comparisonService.compareProducts(ids, fields)
                .map(ResponseEntity::ok) // Envuelve en 200 OK
                .defaultIfEmpty(ResponseEntity.notFound().build()); // Si no hay datos
    }
}
