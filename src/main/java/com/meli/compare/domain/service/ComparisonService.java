package com.meli.compare.domain.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meli.compare.application.port.in.IGetProductComparisonUseCase;
import com.meli.compare.domain.model.ProductRecord;
import com.meli.compare.domain.repository.IProductRepository;
import com.meli.compare.infrastructure.adapters.out.persistence.JsonProductRepository;
import java.util.LinkedHashMap;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ComparisonService implements IGetProductComparisonUseCase {

    private final IProductRepository repository;
    private final ObjectMapper mapper; // Jackson para convertir Objeto -> Map


    /**
     * Compara productos y filtra campos dinámicamente.
     * @param ids Lista de IDs a comparar.
     * @param fieldsToKeep Lista de campos a mostrar (si es null o vacío, muestra todo).
     * @return Un Mono con la lista de mapas resultantes.
     */
    public Mono<List<Map<String, Object>>> compareProducts(List<String> ids, List<String> fieldsToKeep) {

        return repository.findByIds(ids)
                .map(product -> filterFields(product, fieldsToKeep)) // Transformación asíncrona por ítem
                .collectList(); // Recolecta todo el flujo en una sola lista final
    }

    private Map<String, Object> filterFields(ProductRecord product, List<String> fieldsToKeep) {
        // 1. Convertimos el Record completo a un Map (usando Jackson)
        Map<String, Object> fullProductMap = mapper.convertValue(product, new TypeReference<>() {});

        // 2. Si no hay lista de campos o está vacía, devolvemos todo (comportamiento por defecto)
        if (fieldsToKeep == null || fieldsToKeep.isEmpty()) {
            return fullProductMap;
        }

        // 3. Obtenemos las especificaciones directamente del record para evitar el cast inseguro
        Map<String, Object> specsMap = product.specifications();

        // 4. Usamos Streams para un enfoque funcional, manteniendo el orden de los campos solicitados.
        return fieldsToKeep.stream()
                .collect(LinkedHashMap::new, (map, field) -> {
                    // A. ¿El campo está en la raíz? (Ej: "name", "price", "id")
                    if (fullProductMap.containsKey(field)) {
                        map.put(field, fullProductMap.get(field));
                    }
                    // B. ¿El campo está dentro de specifications? (Ej: "ram", "processor")
                    else if (specsMap != null && specsMap.containsKey(field)) {
                        // Lo "subimos" al nivel principal
                        map.put(field, specsMap.get(field));
                    }
                }, LinkedHashMap::putAll);
    }
}
