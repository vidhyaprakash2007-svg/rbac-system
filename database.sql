CREATE DATABASE IF NOT EXISTS rbac_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- For local development, create a dedicated user and set a strong password:
-- CREATE USER 'rbac_user'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';
-- GRANT ALL PRIVILEGES ON rbac_db.* TO 'rbac_user'@'localhost';
-- FLUSH PRIVILEGES;
-- Spring Boot / Hibernate creates and updates tables from the entity classes.
