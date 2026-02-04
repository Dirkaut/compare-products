package com.meli.compare.application.service;

import com.meli.compare.domain.model.ProductRecord;
import com.meli.compare.domain.service.ComparisonService;
import com.meli.compare.infrastructure.adapters.out.persistence.JsonProductRepository; // O la interfaz/clase que uses
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComparisonServiceTest {

    @Mock
    private JsonProductRepository repository;

    @Spy // Usamos Spy porque queremos el ObjectMapper real, no uno mockeado
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private ComparisonService service;

    @Test
    void shouldFilterFieldsCorrectly() {
        // GIVEN
        ProductRecord p1 = new ProductRecord("1", "Test Phone", "iphone",500.0, "20" , 50.0,"gris", Map.of("os", "Android"));
        List<String> ids = List.of("1");
        List<String> fieldsToKeep = List.of("name", "price"); // ¡Solo queremos nombre y precio!

        // Simulamos que el repositorio responde reactivamente
        when(repository.findByIds(ids)).thenReturn(Flux.just(p1));

        // WHEN
        var resultMono = service.compareProducts(ids, fieldsToKeep);

        // THEN
        StepVerifier.create(resultMono)
                .expectNextMatches(list -> {
                    // Verificamos la lista resultante
                    Map<String, Object> item = list.get(0);

                    // Debe tener 'name' y 'price'
                    boolean hasName = item.containsKey("name");
                    boolean hasPrice = item.containsKey("price");

                    // NO debe tener 'id' ni 'specifications' porque los filtramos
                    boolean hasId = item.containsKey("id");

                    return hasName && hasPrice && !hasId;
                })
                .verifyComplete();
    }
}
