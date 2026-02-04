package com.meli.compare.infrastructure.adapters.in.web;

import com.meli.compare.application.port.in.IGetProductComparisonUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductHandler {

    private final IGetProductComparisonUseCase useCase;

    public Mono<ServerResponse> compare(ServerRequest request) {
        List<String> ids = request.queryParam("ids")
                .map(s -> Arrays.asList(s.split(",")))
                .orElse(Collections.emptyList());
        List<String> validIds = request.queryParam("fields")
                .map(s -> Arrays.asList(s.split(",")))
                .orElse(Collections.emptyList());
        // ... llamada al useCase y retorno de ServerResponse.ok()
        return useCase.compareProducts(ids,validIds)
                .flatMap(result -> ServerResponse.ok().bodyValue(result));
    }
}