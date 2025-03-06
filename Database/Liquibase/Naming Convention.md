# Filename Template:
```<MajorVersion>_<MinorVersion>_<ChangeDescription>.yaml```

- MajorVersion: Indicates the major schema version (e.g., V1, V2).
- MinorVersion: Represents incremental updates or patches within the major version (e.g., 0, 1, 2).
- ChangeDescription: Provides a brief, descriptive identifier for the change/feature
- Use consistent indentation (2 spaces recommended) in YAML to avoid YAML parsing errors.
# Sample master changelog in YAML
```
databaseChangeLog:
- include:
  file: "V1_0_initialize_core_schema.yaml"
- include:
  file: "V1_1_hospital_feature.yaml"
- include:
  file: "V2_1_patient_feature.yaml"

```

# Sample Changelog file in YAML

```
databaseChangeLog:
  - changeSet:
      id: "2-1-001"
      author: "shobanank"
      changes:
        - createTable:
            tableName: "patient"
            columns:
              - column:
                  name: "id"
                  type: "uuid"
                  constraints:
                    primaryKey: true
                    nullable: false
              - column:
                  name: "name"
                  type: "varchar(255)"
                  constraints:
                    nullable: false
              - column:
                  name: "dob"
                  type: "date"
              - column:
                  name: "created_at"
                  type: "timestamp"
                  defaultValueComputed: "CURRENT_TIMESTAMP"

  - changeSet:
      id: "2-1-002"
      author: "shobanank"
      changes:
        - addForeignKeyConstraint:
            baseTableName: "patient"
            baseColumnNames: "id"
            referencedTableName: "hospital"
            referencedColumnNames: "id"
            constraintName: "fk_patient_hospital"

```