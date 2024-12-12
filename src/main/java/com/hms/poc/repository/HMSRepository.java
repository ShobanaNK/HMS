package com.hms.poc.repository;

import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.model.entity.Patient;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public interface HMSRepository {
    void softDelete(String tableName, Long id);

    Optional<? extends HMSEntity> update(RowMapper<? extends HMSEntity> rowMapper,
                                         String tableName, HMSEntity entity);

    Optional<? extends HMSEntity> insert(RowMapper<? extends HMSEntity> rowMapper,
                                         String tableName, HMSEntity entity);

    List<? extends HMSEntity> findAll(RowMapper<? extends HMSEntity> rowMapper,
                                       String tableName,
                                       boolean includeDeleted);

    Optional<? extends HMSEntity> findById(RowMapper<? extends HMSEntity> rowMapper,
                                String tableName, Long id);


}
