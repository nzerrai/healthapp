package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.mapper.FoodPhytochemicalEntityMapper;
import com.healthapp.domain.model.FoodPhytochemical;
import com.healthapp.domain.port.outbound.FoodPhytochemicalRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter implementation of FoodPhytochemicalRepository port.
 * This is an ADAPTER layer component that implements domain port.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@Component
public class JpaFoodPhytochemicalRepositoryAdapter implements FoodPhytochemicalRepository {

    private final SpringDataFoodPhytochemicalRepository springDataRepository;
    private final FoodPhytochemicalEntityMapper mapper;

    public JpaFoodPhytochemicalRepositoryAdapter(
            SpringDataFoodPhytochemicalRepository springDataRepository,
            FoodPhytochemicalEntityMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public FoodPhytochemical save(FoodPhytochemical foodPhytochemical) {
        var entity = mapper.toEntity(foodPhytochemical);
        var savedEntity = springDataRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional
    public List<FoodPhytochemical> saveAll(List<FoodPhytochemical> foodPhytochemicals) {
        var entities = mapper.toEntityList(foodPhytochemicals);
        var savedEntities = springDataRepository.saveAll(entities);
        return mapper.toDomainList(savedEntities.stream().toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FoodPhytochemical> findById(Long id) {
        return springDataRepository.findById(id)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FoodPhytochemical> findByFoodId(Long foodId) {
        return mapper.toDomainList(springDataRepository.findByFoodId(foodId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FoodPhytochemical> findAll() {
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
