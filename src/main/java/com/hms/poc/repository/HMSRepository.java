package com.hms.poc.repository;

import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.model.entity.Patient;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface HMSRepository {
    void softDelete(String tableName, Long id);

    Optional<? extends HMSEntity> update(RowMapper<? extends HMSEntity> rowMapper,
                                         String tableName, HashMap<String, Object> updateValues, Long id);

    Optional<? extends HMSEntity> insert(RowMapper<? extends HMSEntity> rowMapper,
                                         String tableName, MapSqlParameterSource paramSource);

    List<? extends HMSEntity> findAll(RowMapper<? extends HMSEntity> rowMapper,
                                       String tableName,
                                       boolean includeDeleted);

    Optional<? extends HMSEntity> findById(RowMapper<? extends HMSEntity> rowMapper,
                                String tableName, Long id);


}
