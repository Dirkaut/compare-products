package com.meli.compare.infrastructure.persistence;

import com.meli.compare.domain.model.ProductRecord;
import com.meli.compare.infrastructure.adapters.out.persistence.JsonProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class JsonProductRepositoryTest {

    @InjectMocks
    private JsonProductRepository repository;

    @BeforeEach
    void setUp() {
        // Simulamos que el archivo ya se leyó y el mapa tiene datos
        Map<String, ProductRecord> mockDb = new ConcurrentHashMap<>();
        mockDb.put("1", new ProductRecord("1", "Phone A", "iphone",100.0, "20" , 50.0,"gris" , Map.of()));
        mockDb.put("2", new ProductRecord("2", "Phone B", "iphone",100.0, "20" , 50.0,"gris" , Map.of()));

        // Inyectamos el mapa en el repositorio privado usando Reflection de Spring
        ReflectionTestUtils.setField(repository, "productDatabase", mockDb);
    }

    @Test
    void shouldFindProducts_WhenIdsExist() {
        // GIVEN
        List<String> idsToFind = List.of("1", "2");

        // WHEN
        Flux<ProductRecord> resultFlux = repository.findByIds(idsToFind);

        // THEN (Aquí ocurre la magia de StepVerifier)
        StepVerifier.create(resultFlux)
                .expectNextMatches(p -> p.id().equals("1")) // Espera el primer elemento
                .expectNextMatches(p -> p.id().equals("2")) // Espera el segundo elemento
                .expectComplete()                           // Espera que el flujo termine con éxito
                .verify();                                  // ¡Ejecuta el test!
    }

    @Test
    void shouldIgnore_WhenIdDoesNotExist() {
        // GIVEN: Pedimos el ID "1" (existe) y el "99" (no existe)
        List<String> idsToFind = List.of("1", "99");

        // WHEN
        Flux<ProductRecord> resultFlux = repository.findByIds(idsToFind);

        // THEN
        StepVerifier.create(resultFlux)
                .expectNextMatches(p -> p.id().equals("1")) // Encuentra el 1
                // No esperamos nada para el 99, simplemente pasa al siguiente evento
                .expectComplete()
                .verify();
    }
}

