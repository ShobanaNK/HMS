# Database initialisation using Flyway

Db Initialisation:

- Install flyway from https://flywaydb.org/download
- After installation, update the windows PATH variable to include flyway directory.
- Navigate to Database/flyway and run below command to execute db setup.
```
flyway -configFiles="flyway.toml" -environment="local" -X migrate
```
- to check status of migration run
```
flyway -configFiles="flyway.toml" -environment="local" -X info
```
- Note flyway.toml contains the db configurations.
- All DDLs/DMLs to be placed in versioned file under ./sql directory.
- Do not edit already ran sql file. Could result in error/unexpected results if you do so.
- Follow file naming conventions.
