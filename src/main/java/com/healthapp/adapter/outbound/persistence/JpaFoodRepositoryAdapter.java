package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.entity.FoodEntity;
import com.healthapp.adapter.outbound.persistence.mapper.FoodEntityMapper;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * JPA adapter implementing the domain FoodRepository port
 * This is the anti-corruption layer between domain and JPA infrastructure
 */
@Repository
public class JpaFoodRepositoryAdapter implements FoodRepository {

    private final SpringDataFoodRepository jpaRepository;
    private final FoodEntityMapper mapper;

    public JpaFoodRepositoryAdapter(SpringDataFoodRepository jpaRepository, FoodEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Food save(Food food) {
        FoodEntity entity = mapper.toEntity(food);
        FoodEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Food> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Food> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Food> findBySource(String source) {
        Page<FoodEntity> page = jpaRepository.findBySource(source, PageRequest.of(0, Integer.MAX_VALUE));
        return page.getContent().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Food> findBySource(String source, int page, int size) {
        Page<FoodEntity> pageResult = jpaRepository.findBySource(source, PageRequest.of(page, size));
        return pageResult.getContent().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }
}
