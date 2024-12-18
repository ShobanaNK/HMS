Flyway uses a specific file naming convention for migration scripts to identify and apply migrations in the correct order. Here's an overview of the naming structure:

---

### File Name Convention
The general format for Flyway migration script filenames is:

```
<Prefix><Version>__<Description>.sql
```

1. **Prefix** (`V` or `R`):
    - **`V`**: Indicates a **versioned migration** (most common).
    - **`R`**: Indicates a **repeatable migration**, which Flyway runs every time it detects changes in the script checksum.

2. **Version** (`<Version>`):
    - Only applicable to versioned migrations (`V` prefix).
    - Indicates the order of migrations. Versions can be numbers (e.g., `1`, `2`) or dot-separated sequences (e.g., `1.1`, `2.1`).
    - Flyway applies migrations in ascending version order.

3. **Separator** (`__`):
    - Two underscores (`__`) separate the version and description parts of the filename.

4. **Description** (`<Description>`):
    - A descriptive label for the migration.
    - Use only letters, numbers, and underscores (`_`); spaces or special characters are not allowed.

5. **Extension** (`.sql`):
    - All migration scripts must have the `.sql` extension.

---

### Examples
- Versioned migrations:
  ```
  V1__init_schema.sql          -- First migration
  V2__add_users_table.sql      -- Second migration
  V2.1__modify_users_table.sql -- Sub-version migration
  ```

- Repeatable migrations:
  ```
  R__refresh_views.sql         -- A script that updates a materialized view or stored procedure.
  ```

---

### Best Practices
- **Keep versions consistent:** Avoid mixing version styles like `1.0.1` and `1.01`.
- **Use meaningful descriptions:** The description part should clearly describe what the migration does.
    - Example: `V1__init_schema.sql` is better than `V1__a.sql`.
- **Order matters:** Flyway will process versioned migrations in numerical order based on the `<Version>` value.

---

### Troubleshooting Tips
- **Duplicate Versions:** Flyway will fail if it encounters duplicate versions.
- **Inconsistent Descriptions:** Modifying a migration’s filename after it has been applied will cause checksum mismatches.

---
