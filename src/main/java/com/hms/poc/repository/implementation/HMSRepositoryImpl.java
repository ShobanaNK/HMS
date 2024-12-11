package com.hms.poc.repository.implementation;

import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.repository.HMSRepository;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 * Custom Persistence repository for customised operations such as softDelete...
 */
@Repository
public class HMSRepositoryImpl implements HMSRepository {

    private final JdbcTemplate jdbcTemplate;
    @Autowired
    DataSource dataSource;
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
            e.printStackTrace();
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
            e.printStackTrace();
        }
        return List.of((HMSEntity) null);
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
            e.printStackTrace();
        }
        return Optional.empty();
    }

    /**
     * Update the entity based on its non-null fields and return the updated entity.
     */
    public Optional<? extends HMSEntity> update(RowMapper<? extends HMSEntity> rowMapper,
                                                String tableName, HashMap<String, Object> updateColumns, Long id) {
        if (updateColumns == null || updateColumns.isEmpty() || id == null) {
            return Optional.empty(); // If no updatecolumns or ID is null, return empty Optional
        }
        try {
            // Build the SQL UPDATE query dynamically based on non-null fields
            StringBuilder sqlBuilder = new StringBuilder("UPDATE " + tableName + " SET ");
            // to Strore the param values
            Object[] params = new Object[updateColumns.size() + 1]; // +1 for ID
            int index = 0;

            // Build and append set clause. Also store the param values
            StringBuilder setClause = new StringBuilder();
            for (String col : updateColumns.keySet()) {
                if (setClause.length() > 0) setClause.append(", ");
                setClause.append(col).append(" = ?");
                params[index++] = updateColumns.get(col);
            }
            setClause.append(" ");
            sqlBuilder.append(setClause.toString());

            // Build and append Where clause. ALso store the param values
            sqlBuilder.append(" WHERE id = ?");
            params[index] = id;

            // Step 2: Execute the update query
            int rowsUpdated = jdbcTemplate.update(sqlBuilder.toString(), params);
            if (rowsUpdated > 0) {
                // Step 3: Retrieve and return the updated entity
                String selectSql = String.format("SELECT * FROM %s WHERE id = ?", tableName);
                return Optional.ofNullable(jdbcTemplate.queryForObject(selectSql, rowMapper, id));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty(); // Return empty if no rows were updated
    }

    /**
     * Insert the entity into the database and return the inserted entity.
     */
    public Optional<? extends HMSEntity> insert(RowMapper<? extends HMSEntity> rowMapper,
                                                String tableName, MapSqlParameterSource paramSource) {
        if (paramSource == null) {
            return Optional.empty(); // If the entity is null, return empty Optional
        }
        SimpleJdbcInsert simpleJdbcInsert;
        // insert using SimpleJdbcInsert
        simpleJdbcInsert = new SimpleJdbcInsert(dataSource)
                .withTableName(tableName)        // Specify the table name
                .usingColumns("name", "dob", "gender", "aadhar_id","deletedby", "deletedon")
                .usingGeneratedKeyColumns("id");
        try {

            // Insert data and get the generated key
                Long newId = simpleJdbcInsert.executeAndReturnKey(paramSource).longValue();

            if (newId > 0) {
                // Retrieve the inserted entity with the generated ID
                String selectSql = String.format("SELECT * FROM %s WHERE id = ?", tableName);
                HMSEntity insertedEntity = jdbcTemplate.queryForObject(selectSql, rowMapper, newId);

                // Return the inserted entity wrapped in Optional
                return Optional.ofNullable(insertedEntity);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }


    /*
    Builds the insert and update columns and values hashmap.
    Fields with null values will be updated in case of update.
    Fields from super class will not be considered.
     */
    protected MapSqlParameterSource buildInsertParams(HMSEntity entity, List<String> tableCols) {
        MapSqlParameterSource parameters = new MapSqlParameterSource();
        for (String col : tableCols) {
            try {

                // Get the field object from the class using reflection
                // Could be slower.
                Field field = entity.getClass().getDeclaredField(col);
                field.setAccessible(true);
                Object value = field.get(entity);
                parameters.addValue(col, value);

                System.out.println("Value of field '" + col + "': " + value);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Add the default columns
        parameters.addValue("deletedon", null);
        parameters.addValue("deletedby", null);
        return parameters;
    }

    /*
    Builds the insert and update columns and values hashmap.
    Fields with null values will be updated in case of update.
    Fields from super class will not be considered.
     */
    protected HashMap<String, Object> buildUpdateParams(HMSEntity entity, List<String> tableCols) {
        HashMap<String, Object> params = new HashMap<>();
        for (String col : tableCols) {
            try {

                // Get the field object from the class using reflection
                // Could be slower.
                Field field = entity.getClass().getDeclaredField(col);
                field.setAccessible(true);
                //Optional value = (Optional)field.get(patient); // FOR LATER
                Object value = field.get(entity);
                // skip empty fields for update.
                //if (value.isEmpty()) continue; // FOR LATER
                if (value == null) continue;
                params.put(col, value);

                System.out.println("Value of field '" + col + "': " + value);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return params;
    }
}

