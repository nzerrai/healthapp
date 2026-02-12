package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.mapper.FoodNutrientEntityMapper;
import com.healthapp.domain.model.FoodNutrient;
import com.healthapp.domain.port.outbound.FoodNutrientRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter implementation of FoodNutrientRepository port.
 * This is an ADAPTER layer component that implements domain port.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 *
 * NOTE: This adapter handles FoodNutrient entities independently.
 * Food-FoodNutrient relationships are managed through FoodRepository.
 */
@Component
public class JpaFoodNutrientRepositoryAdapter implements FoodNutrientRepository {

    private final SpringDataFoodNutrientRepository springDataRepository;
    private final FoodNutrientEntityMapper mapper;

    public JpaFoodNutrientRepositoryAdapter(
            SpringDataFoodNutrientRepository springDataRepository,
            FoodNutrientEntityMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public FoodNutrient save(FoodNutrient foodNutrient) {
        // Note: FoodEntity must already exist in DB
        // This is typically called through FoodRepository which manages the full graph
        throw new UnsupportedOperationException(
            "Direct save of FoodNutrient not supported. " +
            "Use FoodRepository.save() which cascades nutrients."
        );
    }

    @Override
    @Transactional
    public List<FoodNutrient> saveAll(List<FoodNutrient> foodNutrients) {
        // Note: FoodEntity must already exist in DB
        // This is typically called through FoodRepository which manages the full graph
        throw new UnsupportedOperationException(
            "Direct saveAll of FoodNutrient not supported. " +
            "Use FoodRepository.save() which cascades nutrients."
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FoodNutrient> findById(Long id) {
        return springDataRepository.findById(id)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FoodNutrient> findByFoodId(Long foodId) {
        return mapper.toDomainList(springDataRepository.findByFoodId(foodId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FoodNutrient> findAll() {
        return mapper.toDomainList(springDataRepository.findAll());
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        springDataRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByFoodId(Long foodId) {
        springDataRepository.deleteByFoodId(foodId);
    }
}
