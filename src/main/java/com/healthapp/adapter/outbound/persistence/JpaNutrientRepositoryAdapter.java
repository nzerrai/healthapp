package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.mapper.NutrientEntityMapper;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter implementation of NutrientRepository port.
 * This is an ADAPTER layer component that implements domain port.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@Component
public class JpaNutrientRepositoryAdapter implements NutrientRepository {

    private final SpringDataNutrientRepository springDataRepository;
    private final NutrientEntityMapper mapper;

    public JpaNutrientRepositoryAdapter(
            SpringDataNutrientRepository springDataRepository,
            NutrientEntityMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Nutrient save(Nutrient nutrient) {
        var entity = mapper.toEntity(nutrient);
        var savedEntity = springDataRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Nutrient> findById(Long id) {
        return springDataRepository.findById(id)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Nutrient> findByName(String name) {
        return springDataRepository.findByName(name)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Nutrient> findByInfoodsCode(String infoodsCode) {
        return springDataRepository.findByInfoodsCode(infoodsCode)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Nutrient> findAll() {
        return mapper.toDomainList(springDataRepository.findAll());
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        springDataRepository.deleteById(id);
    }
}
