# Fairshare - Database setup notes

This Spring Boot application expects a MySQL database named `db_pmss` to be available and reachable by the configured username/password.

## Why your `users` table isn't showing

Common reasons why the `users` table (and other tables) do not appear in `db_pmss`:

- The application could not connect to MySQL due to incorrect credentials. Check the logs - you may see "Access denied for user 'root'@'localhost'"
- The `db_pmss` database does not exist, or the DB user does not have privileges to create/alter tables.
- The DB server is not running on `localhost:3306`.

## Recommended steps to fix

1. Ensure MySQL is running on your machine and listening on port 3306.

2. Create the `db_pmss` database and a dedicated user:

```
# Run this in PowerShell or MySQL client
mysql -u root -p
# After entering the root password:
CREATE DATABASE db_pmss;
CREATE USER 'fairshare'@'localhost' IDENTIFIED BY 'fairshare_password_here';
GRANT ALL PRIVILEGES ON db_pmss.* TO 'fairshare'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

3. Update `src/main/resources/application.properties` or set environment variables `DB_USER` and `DB_PASS` to the created user and password:

```
# environment variable example (PowerShell)
$env:DB_USER = "fairshare"
$env:DB_PASS = "fairshare_password_here"

# Or edit application.properties
spring.datasource.username=${DB_USER:fairshare}
spring.datasource.password=${DB_PASS:fairshare_password_here}
```

4. Run the app with `mvn spring-boot:run`. If successful, `spring.jpa.hibernate.ddl-auto=update` will create the `users` table and any missing schema objects. The application will also run `data.sql` to populate a couple of sample rows.

5. Use a DB client to confirm:

```
mysql -u fairshare -p -e "USE db_pmss; SHOW TABLES; SELECT * FROM users;"
```

## If you want a local fallback for dev (H2)
If you don't have MySQL locally or you want a quick path to test, set the Spring profile to 'local' and configure an in-memory H2 datasource in `application-local.properties` with `spring.profiles.active=local`.

## Logging and troubleshooting
- The app logs a clear message if the connection fails or if it can't query `users`.
- Check `run.log` and `run_debug.log` for startup errors.

If you still see errors after following these steps, paste the startup logs here and I will continue debugging.

## Docker option (quick local MySQL)
If you prefer to run a disposable local MySQL server in Docker, use the provided `docker-compose.yml`:

```
# Start a local MySQL server (test config)
docker compose up -d

# Stop it later
docker compose down
```

The Docker setup creates a MySQL instance with:

- root password: "Admin.1234"
- database: db_pmss
- user: fairshare
- password: fairshare_password_here

Update your `DB_USER` / `DB_PASS` or `application.properties` accordingly to use these credentials (app defaults to `fairshare`/`fairshare_password_here` if not set).

