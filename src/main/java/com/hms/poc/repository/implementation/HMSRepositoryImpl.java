package com.hms.poc.repository.implementation;

import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.repository.HMSRepository;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Custom Persistence repository for customised operations such as softDelete...
 */
@Repository
public class HMSRepositoryImpl implements HMSRepository {

    private final JdbcTemplate jdbcTemplate;
 //   private final String tablename = "null";

    public HMSRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void softDelete(HMSEntity entity) {
        String sql = String.format(
                "UPDATE %s SET deletedby = '%s', deletedon = '%s' WHERE id = ?",
                    entity.getTablename(),
                    "Test",
                    "Today"
                );
        int rowsUpdated = jdbcTemplate.update(sql, entity.getId());

        if (rowsUpdated == 0) {
            throw new OperationNotPermitted(String.format("%s not found or already deleted", entity.getEntityname()));
        }
    }

    // TO BE REMOVED
    private List<HMSEntity> findAllActive() {
        /*String sql = "SELECT * FROM my_entity WHERE is_deleted = false";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            HMSEntity entity = new HMSEntity();

            entity.setId(rs.getLong("id"));
           /* entity.setName(rs.getString("name"));
            entity.setDeleted(rs.getBoolean("is_deleted"));
            return entity;
        });*/
        return List.of(null);
    }
}
