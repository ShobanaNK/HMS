package com.hms.poc.repository.implementation;

import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.HMSRepository;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Custom Persistence repository for customised operations such as softDelete...
 */
@Repository
public class HMSRepositoryImpl implements HMSRepository {

    private final JdbcTemplate jdbcTemplate;

 //   private final String tablename = "null";

    @Autowired
    public HMSRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void softDelete(String tableName, Long id) {
        try {
            String sql = String.format(
                    "UPDATE %s SET deletedby = '%s', deletedon = '%s' WHERE id = ?",
                        tableName,
                        "Test",
                        "Today"
                    );
            int rowsUpdated = jdbcTemplate.update(sql, id);

            if (rowsUpdated == 0) {
                throw new OperationNotPermitted("Delete unsuccessful.");
            }
        } catch (Exception e) {
            throw new RuntimeException(String.format("Could delete entity with id %d from %s", id, tableName));
        }
    }

    // to get non-deleted patients
    public List<? extends HMSEntity> findAll(RowMapper<? extends HMSEntity> rowMapper,
                                             String tableName,
                                             boolean includeDeleted) {
        try {
            StringBuilder sql = new StringBuilder(String.format("SELECT * FROM %s", tableName));
            if (!includeDeleted) {
                sql.append(" WHERE DELETEDON IS NULL");
            }
            return jdbcTemplate.query(sql.toString(), rowMapper);
        } catch (Exception e) {
            throw new RuntimeException("Could not fetch entities from " + tableName);
        }
    }

    /**
     * Finds an entity by its ID from the specified table.
     *
     * @param rowMapper The RowMapper to map the result set to an entity.
     * @param tableName The name of the table.
     * @param id        The ID of the entity to find.
     * @return An Optional containing the entity if found, or an empty Optional if not.
     */
    public Optional<? extends HMSEntity> findById(RowMapper<? extends HMSEntity> rowMapper,
                                                  String tableName,
                                                  Long id) {
        String sql = String.format("SELECT * FROM %s WHERE id = ?", tableName);

        try {
            // Execute the query and map the result using the RowMapper
            HMSEntity entity = jdbcTemplate.queryForObject(sql, rowMapper, id);

            return Optional.ofNullable(entity);
        } catch (Exception e) {
            throw new RuntimeException(String.format("Could not find entity with id %d from table %s", id, tableName));
        }
    }

    /**
     * Update the entity based on its non-null fields and return the updated entity.
     */
    public Optional<? extends HMSEntity> update(RowMapper<? extends HMSEntity> rowMapper,
                                                String tableName, HMSEntity entity) {
        if (entity == null || entity.getId() == null) {
            return Optional.empty(); // If entity or ID is null, return empty Optional
        }

        // Step 1: Build the SQL UPDATE query dynamically based on non-null fields
        StringBuilder sqlBuilder = new StringBuilder("UPDATE " + tableName + " SET ");
        StringBuilder setClause = new StringBuilder();
        Object[] params = new Object[getNonNullFields(entity).size() + 1];  // +1 for ID parameter

        int index = 0;
        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);  // Allow access to private fields
            try {
                Object value = field.get(entity);
                if (value != null && !field.getName().equals("id")) { // Skip "id" field
                    if (setClause.length() > 0) setClause.append(", ");
                    setClause.append(field.getName()).append(" = ?");
                    params[index++] = value;
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        // Append the WHERE clause to filter by ID
        sqlBuilder.append(setClause);
        sqlBuilder.append(" WHERE id = ?");
        params[index] = entity.getId(); // Set the ID parameter for the WHERE clause

        // Step 2: Execute the update query
        int rowsUpdated = jdbcTemplate.update(sqlBuilder.toString(), params);
        if (rowsUpdated > 0) {
            // Step 3: Retrieve and return the updated entity
            String selectSql = String.format("SELECT * FROM %s WHERE id = ?", tableName);
            return Optional.ofNullable(jdbcTemplate.queryForObject(selectSql, rowMapper, entity.getId()));
        }

        return Optional.empty(); // Return empty if no rows were updated
    }

    /**
     * Insert the entity into the database and return the inserted entity.
     */
    public Optional<? extends HMSEntity> insert(RowMapper<? extends HMSEntity> rowMapper,
                                                String tableName, HMSEntity entity) {
        if (entity == null) {
            return Optional.empty(); // If the entity is null, return empty Optional
        }

        // Step 1: Build the SQL INSERT query dynamically based on non-null fields
        StringBuilder sqlBuilder = new StringBuilder("INSERT INTO " + tableName + " (");
        StringBuilder valuesClause = new StringBuilder(") VALUES (");
        Object[] params = new Object[getNonNullFields(entity).size()];
        int index = 0;

        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);  // Allow access to private fields
            try {
                Object value = field.get(entity);
                if (value != null && !field.getName().equals("id")) { // Skip the "id" field
                    if (sqlBuilder.length() > tableName.length() + 9) {
                        sqlBuilder.append(", ");
                        valuesClause.append(", ");
                    }

                    sqlBuilder.append(field.getName());
                    valuesClause.append("?");
                    params[index++] = value;
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        sqlBuilder.append(valuesClause).append(")");

        // Step 2: Execute the insert query
        SimpleJdbcInsert simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName(tableName)
                .usingGeneratedKeyColumns("id"); // Assuming "id" is the primary key

        // Insert the entity into the table
        MapSqlParameterSource paramSource = new MapSqlParameterSource();
        int paramIndex = 0;
        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object value = field.get(entity);
                if (value != null && !field.getName().equals("id")) {
                    paramSource.addValue(field.getName(), value);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // Insert data and get the generated key
        Number newId = simpleJdbcInsert.executeAndReturnKey(paramSource);

        // Step 3: Set the generated ID back in the entity
        if (newId != null) {
            entity.setId(newId.longValue());  // Assuming setId method exists in HMSEntity
        }

        // Step 4: Retrieve the inserted entity with the generated ID
        String selectSql = String.format("SELECT * FROM %s WHERE id = ?", tableName);;
        HMSEntity insertedEntity = jdbcTemplate.queryForObject(selectSql, rowMapper, entity.getId());

        // Return the inserted entity wrapped in Optional
        return Optional.ofNullable(insertedEntity);
    }


    /**
     * Helper method to get the fields that are non-null in the entity.
     */
    private java.util.List<Field> getNonNullFields(HMSEntity entity) {
        java.util.List<Field> nonNullFields = new java.util.ArrayList<>();
        for (Field field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);  // Allow access to private fields
            try {
                if (field.get(entity) != null) {
                    nonNullFields.add(field);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return nonNullFields;
    }
}

