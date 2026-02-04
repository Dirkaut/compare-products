package com.meli.compare.application.port.in;

import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public interface IGetProductComparisonUseCase {
    /**
     * Caso de uso: Comparar productos y filtrar sus atributos.
     * * @param ids Lista de IDs de los productos a comparar.
     * @param fieldsToKeep Lista de campos que el usuario quiere ver (puede ser nulo).
     * @return Una lista de mapas con la data ya procesada y filtrada.
     */
    Mono<List<Map<String, Object>>> compareProducts(List<String> ids, List<String> fieldsToKeep);
}
