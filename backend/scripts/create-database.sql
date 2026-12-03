-- ===========================================================================
-- DayFlow — local database bootstrap
--
-- Run once as a MySQL administrator before starting the backend:
--   mysql -u root -p < backend/scripts/create-database.sql
--
-- Replace the placeholder password before using this script. Never commit a
-- real password. The application reads credentials from environment variables
-- (see .env.example).
-- ===========================================================================

CREATE DATABASE IF NOT EXISTS dayflow_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

-- Optional: create a dedicated application user.
-- CREATE USER IF NOT EXISTS 'dayflow'@'localhost' IDENTIFIED BY 'change-me';
-- GRANT ALL PRIVILEGES ON dayflow_db.* TO 'dayflow'@'localhost';
-- FLUSH PRIVILEGES;
