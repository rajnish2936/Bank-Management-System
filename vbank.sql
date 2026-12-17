-- VBank database (one file). Import it in phpMyAdmin (XAMPP) > Import.
-- Safe to import again: it NEVER deletes your data. It creates missing tables,
-- adds missing columns to an older VBank database, and adds the 3 sample clients
-- only when there are no clients yet.
CREATE DATABASE IF NOT EXISTS vbank CHARACTER SET utf8mb4;
USE vbank;

CREATE TABLE IF NOT EXISTS admins (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      VARCHAR(255),
    password_hash VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clients (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    first_name     VARCHAR(50)  NOT NULL,
    last_name      VARCHAR(50)  NOT NULL,
    payee_address  VARCHAR(70)  NOT NULL UNIQUE,
    password       VARCHAR(255),
    password_hash  VARCHAR(100) NOT NULL,
    created_on     DATE         NOT NULL,
    photo          MEDIUMBLOB,
    photo_original MEDIUMBLOB,
    photo_type     VARCHAR(10)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS accounts (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    client_id      INT           NOT NULL,
    type           ENUM('CHECKING','SAVINGS') NOT NULL,
    account_number VARCHAR(20)   NOT NULL UNIQUE,
    balance        DECIMAL(15,2) NOT NULL,
    limit_value    DECIMAL(15,2) NOT NULL,
    created_on     DATE          NOT NULL,
    UNIQUE (client_id, type),
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    sender   VARCHAR(70)   NOT NULL,
    receiver VARCHAR(70)   NOT NULL,
    amount   DECIMAL(15,2) NOT NULL,
    sent_on  DATE          NOT NULL,
    message  VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reports (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    client_id  INT           NOT NULL,
    message    VARCHAR(1000) NOT NULL,
    created_on DATE          NOT NULL,
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Upgrade an older VBank database (does nothing if the columns already exist).
ALTER TABLE admins  ADD COLUMN IF NOT EXISTS password VARCHAR(255) AFTER username;
ALTER TABLE clients ADD COLUMN IF NOT EXISTS password VARCHAR(255) AFTER payee_address;
ALTER TABLE clients ADD COLUMN IF NOT EXISTS photo MEDIUMBLOB;
ALTER TABLE clients ADD COLUMN IF NOT EXISTS photo_original MEDIUMBLOB;
ALTER TABLE clients ADD COLUMN IF NOT EXISTS photo_type VARCHAR(10);

-- Sample data, added only when the database has no clients yet.
-- No admin is added: the app asks you to register one on first run.
-- Sample clients log in with password 123456.
SET @fresh = (SELECT COUNT(*) = 0 FROM clients);

INSERT INTO clients (id, first_name, last_name, payee_address, password, password_hash, created_on)
SELECT 1, 'Benjamin', 'Baker',   '@bBaker1',   '123456', 'zU1UteIFjBRhs5J0M093zg==:qNhZ3KI9aGo0gHEJoIJ5ay2BoPnVKIG4ReGLFYeFofA=', '2026-12-01' FROM DUAL WHERE @fresh
UNION ALL
SELECT 2, 'Fiona',    'Roberts', '@fRoberts2', '123456', 'KD41QeMi9fQbDdhekXDbVg==:60V3deKjEwWDAQaZL+bQaugS///WLsNfRfM26wbp91w=', '2026-12-01' FROM DUAL WHERE @fresh
UNION ALL
SELECT 3, 'Cali',     'Clark',   '@cClark3',   '123456', 'KqpZm36P0wNaCndSFaVygQ==:s8KtI+WZdi5S6YE6AtXhicRFVpj9y1H5QwHihDIeqao=', '2026-12-02' FROM DUAL WHERE @fresh;

INSERT INTO accounts (client_id, type, account_number, balance, limit_value, created_on)
SELECT 1, 'CHECKING', '3201 6901', 1236.32, 10,   '2026-12-01' FROM DUAL WHERE @fresh
UNION ALL SELECT 1, 'SAVINGS',  '3201 3475', 23000, 2000, '2026-12-01' FROM DUAL WHERE @fresh
UNION ALL SELECT 2, 'CHECKING', '3201 5877', 3000,  10,   '2026-12-01' FROM DUAL WHERE @fresh
UNION ALL SELECT 2, 'SAVINGS',  '3201 4681', 12000, 2000, '2026-12-01' FROM DUAL WHERE @fresh
UNION ALL SELECT 3, 'CHECKING', '3201 7087', 1500,  10,   '2026-12-02' FROM DUAL WHERE @fresh
UNION ALL SELECT 3, 'SAVINGS',  '3201 6083', 5000,  2000, '2026-12-02' FROM DUAL WHERE @fresh;

INSERT INTO transactions (sender, receiver, amount, sent_on, message)
SELECT '@bBaker1',   '@fRoberts2', 100, '2026-12-03', 'Dinner' FROM DUAL WHERE @fresh
UNION ALL SELECT '@bBaker1',   '@cClark3',    50, '2026-12-05', 'Thank you for the game' FROM DUAL WHERE @fresh
UNION ALL SELECT '@cClark3',   '@bBaker1',   600, '2026-12-08', 'Rent share' FROM DUAL WHERE @fresh
UNION ALL SELECT '@fRoberts2', '@bBaker1',   300, '2026-12-10', 'Tickets' FROM DUAL WHERE @fresh;
