package com.meli.compare.infrastructure.adapters.out.persistence;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meli.compare.domain.model.ProductRecord;
import com.meli.compare.domain.repository.IProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Repository
public class JsonProductRepository implements IProductRepository {

    private final Map<String, ProductRecord> productDatabase = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;

    public JsonProductRepository(ObjectMapper objectMapper, ResourceLoader resourceLoader) {
        this.objectMapper = objectMapper;
        this.resourceLoader = resourceLoader;
    }

    /**
     * Carga el JSON al iniciar la aplicación.
     * Es eficiente porque solo ocurre una vez y se guarda en un Map (O(1) en búsquedas).
     */
    //todo aplicar singleton
    @PostConstruct
    public void loadInventory() {
        try {
            Resource resource = resourceLoader.getResource("classpath:inventory.json");
            try (InputStream inputStream = resource.getInputStream()) {

                // Leemos el JSON como una lista de nuestro modelo Product
                List<ProductRecord> products = objectMapper.readValue(
                        inputStream,
                        new TypeReference<List<ProductRecord>>() {}
                );

                // Llenamos el mapa para acceso rápido por ID
                products.forEach(p -> productDatabase.put(p.id(), p));

                log.info("Successfully loaded {} products into memory.", productDatabase.size());
            }
        } catch (IOException e) {
            log.error("Failed to load inventory.json: {}", e.getMessage());
            throw new RuntimeException("Critical error: Could not initialize product data.");
        }
    }

    /**
     * Retorna un Flux de productos basado en los IDs solicitados.
     */
    public Flux<ProductRecord> findByIds(List<String> ids) {
        return Flux.fromIterable(ids)
                .map(String::trim) // Limpieza básica de espacios
                .filter(productDatabase::containsKey)
                .map(productDatabase::get);
    }
}
