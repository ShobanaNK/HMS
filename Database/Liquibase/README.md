
# Liquibase usage

# Setup

- Download Liquibase from [Liquibase Downloads](https://www.liquibase.org/download) (if not using docker)
- Add Liquibase to your system path. (if not using docker)
- Define the properties file for each environment.
- define a master changelog file containing the every release changelogs
- under the changelog folder, create versioned changelog files in YAML for every release and link it in master changelog
- Follow the file naming convention as in Naming Convention.md
- Refer the following link for [Change Types - Liquibase Documentation](https://docs.liquibase.com/change-types/home.html#:~:text=A%20Change%20Type%20is%20a,a%20Changeset%20in%20your%20Changelog.)
- Note: Liquibase executes changesets in the order they appear in the changelog file.
- Note: Use include in a master changelog in the required order to define the order in which child changelogs should be applied.

## Commands

```
docker pull liquibase/liquibase
```

- Apply Migrations:
```
$env:DB_PASS = "db_password"
docker run --rm `
    -v "$(pwd)/master-changelog.yaml:/liquibase/master-changelog.yaml" `
    -v "$(pwd)/changelogs:/liquibase/changelogs" `
    -v "$(pwd)/liquibase-local.properties:/liquibase.properties" `
    liquibase/liquibase `
    --defaultsFile=/liquibase.properties `
    --password=$env:DB_PASS `
    update

```

- Refer https://docs.liquibase.com/parameters/home.html for the parameters can be used with liquibase commands.
- Changes execution status is captured in public.databasechangelog table.
- TO check the history of the ran changesets
```
 docker run --rm `
    -v "$(pwd)/master-changelog.yaml:/liquibase/master-changelog.yaml" `
     -v "$(pwd)/changelogs:/liquibase/changelogs" `
     -v "$(pwd)/liquibase-local.properties:/liquibase.properties" `
     liquibase/liquibase `
     --defaultsFile=/liquibase.properties `
     --password=$env:DB_PASS `
     history
```
- View Pending Changes (modify command accordingly if using docker):
  ```liquibase status --verbose```

  - Rollback Last Change:
    ```
    docker run --rm `
      -v "$(pwd)/master-changelog.yaml:/liquibase/master-changelog.yaml" `
       -v "$(pwd)/changelogs:/liquibase/changelogs" `
       -v "$(pwd)/liquibase-local.properties:/liquibase.properties" `
       liquibase/liquibase `
       --defaultsFile=/liquibase.properties `
       --password=$env:DB_PASS `
       rollbackCount 2
    ```
    Rollbacks last 2 executed changesets.

# Spring boot database initialisation and migration

Ref - https://docs.spring.io/spring-boot/docs/2.0.0.M5/reference/html/howto-database-initialization.html 