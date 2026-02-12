package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.entity.ExtractionJobEntity;
import com.healthapp.adapter.outbound.persistence.mapper.ExtractionJobEntityMapper;
import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * JPA adapter implementing the domain ExtractionJobRepository port
 * This is the anti-corruption layer between domain and JPA infrastructure
 */
@Repository
public class JpaExtractionJobRepositoryAdapter implements ExtractionJobRepository {

    private final SpringDataExtractionJobRepository jpaRepository;

    public JpaExtractionJobRepositoryAdapter(SpringDataExtractionJobRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ExtractionJob save(ExtractionJob job) {
        ExtractionJobEntity entity = ExtractionJobEntityMapper.toEntity(job);
        ExtractionJobEntity savedEntity = jpaRepository.save(entity);
        return ExtractionJobEntityMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<ExtractionJob> findById(Long id) {
        return jpaRepository.findById(id)
                .map(ExtractionJobEntityMapper::toDomain);
    }

    @Override
    public List<ExtractionJob> findAll() {
        return jpaRepository.findAll().stream()
                .map(ExtractionJobEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExtractionJob> findBySource(String source) {
        Page<ExtractionJobEntity> page = jpaRepository.findBySource(source, PageRequest.of(0, Integer.MAX_VALUE));
        return page.getContent().stream()
                .map(ExtractionJobEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExtractionJob> findBySource(String source, int page, int size) {
        Page<ExtractionJobEntity> pageResult = jpaRepository.findBySource(source, PageRequest.of(page, size));
        return pageResult.getContent().stream()
                .map(ExtractionJobEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExtractionJob> findByStatus(ExtractionStatus status) {
        Page<ExtractionJobEntity> page = jpaRepository.findByStatus(status, PageRequest.of(0, Integer.MAX_VALUE));
        return page.getContent().stream()
                .map(ExtractionJobEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExtractionJob> findByStatus(ExtractionStatus status, int page, int size) {
        Page<ExtractionJobEntity> pageResult = jpaRepository.findByStatus(status, PageRequest.of(page, size));
        return pageResult.getContent().stream()
                .map(ExtractionJobEntityMapper::toDomain)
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
