package com.hms.poc.repository;

import com.hms.poc.model.entity.HMSEntity;

import java.util.List;

public interface HMSRepository {
    void softDelete(HMSEntity entity);

    // TO BE REMOVED
    /* Not required. As implementing findAllActive will require mapping each fields from
    resultset to specific entity. Could be better handled using JPA. Instead the deleted entries
     can be filtered in front end using the flag if it works. */
    private List<HMSEntity> findAllActive() {
        return List.of(null);
    };
}
