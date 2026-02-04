package com.meli.compare.domain.repository;

import com.meli.compare.domain.model.ProductRecord;
import reactor.core.publisher.Flux;

import java.util.List;

public interface IProductRepository {
    Flux<ProductRecord> findByIds(List<String> ids);
}
