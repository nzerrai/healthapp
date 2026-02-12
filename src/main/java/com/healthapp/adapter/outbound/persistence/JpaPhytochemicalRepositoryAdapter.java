package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.mapper.PhytochemicalEntityMapper;
import com.healthapp.domain.model.Phytochemical;
import com.healthapp.domain.port.outbound.PhytochemicalRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter implementation of PhytochemicalRepository port.
 * This is an ADAPTER layer component that implements domain port.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@Component
public class JpaPhytochemicalRepositoryAdapter implements PhytochemicalRepository {

    private final SpringDataPhytochemicalRepository springDataRepository;
    private final PhytochemicalEntityMapper mapper;

    public JpaPhytochemicalRepositoryAdapter(
            SpringDataPhytochemicalRepository springDataRepository,
            PhytochemicalEntityMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Phytochemical save(Phytochemical phytochemical) {
        var entity = mapper.toEntity(phytochemical);
        var savedEntity = springDataRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Phytochemical> findById(Long id) {
        return springDataRepository.findById(id)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Phytochemical> findByCode(String code) {
        return springDataRepository.findByCode(code)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Phytochemical> findByName(String name) {
        return springDataRepository.findByName(name)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Phytochemical> findAll() {
        return mapper.toDomainList(springDataRepository.findAll());
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        springDataRepository.deleteById(id);
    }
}
