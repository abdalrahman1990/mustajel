-- ============================================================================
-- مستعجل (Mosta'jel) — V2 Client & Provider Accounts + Authorization Migration
-- MySQL 8.0+ InnoDB • Ready for Android Mobile Client & React Admin Dashboard
-- ============================================================================

USE mostajel_db;

-- Extend core users table with city & optional email for Client/Provider onboarding
ALTER TABLE users
  ADD COLUMN email VARCHAR(160) NULL AFTER full_name,
  ADD COLUMN city VARCHAR(80) NOT NULL DEFAULT 'Riyadh' AFTER preferred_lang;

-- 1. Client Accounts & Default Service Addresses
CREATE TABLE IF NOT EXISTS client_profiles (
  user_id BIGINT UNSIGNED PRIMARY KEY,
  city VARCHAR(80) NOT NULL DEFAULT 'Riyadh',
  default_address_ar VARCHAR(255) NOT NULL DEFAULT 'حي العليا، طريق الملك فهد، الرياض',
  default_address_en VARCHAR(255) NOT NULL DEFAULT 'Al Olaya, King Fahd Rd, Riyadh',
  default_lat DECIMAL(10,7) NOT NULL DEFAULT 24.7136000,
  default_lng DECIMAL(10,7) NOT NULL DEFAULT 46.6753000,
  phone_verified_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_client_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 2. Server-Verified Bearer Sessions & Revocation
CREATE TABLE IF NOT EXISTS auth_sessions (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  account_type ENUM('CLIENT', 'PROVIDER', 'ADMIN') NOT NULL,
  token_hash CHAR(64) NOT NULL UNIQUE,
  refresh_token_hash CHAR(64) NOT NULL UNIQUE,
  device_platform VARCHAR(24) NOT NULL DEFAULT 'android',
  expires_at DATETIME(3) NOT NULL,
  revoked_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  INDEX idx_auth_sessions_user (user_id, revoked_at),
  CONSTRAINT fk_auth_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Role-Based Authorization Matrix (Managed by React Admin Dashboard)
CREATE TABLE IF NOT EXISTS account_authorizations (
  user_id BIGINT UNSIGNED PRIMARY KEY,
  account_type ENUM('CLIENT', 'PROVIDER', 'ADMIN') NOT NULL,
  can_book_orders TINYINT(1) NOT NULL DEFAULT 1,
  can_accept_jobs TINYINT(1) NOT NULL DEFAULT 0,
  provider_approval_status ENUM('NONE', 'DRAFT', 'UNDER_REVIEW', 'NEEDS_INFO', 'APPROVED', 'REJECTED', 'SUSPENDED') NOT NULL DEFAULT 'NONE',
  authorized_by_admin_id BIGINT UNSIGNED NULL,
  authorization_notes VARCHAR(500) NULL,
  authorized_at DATETIME(3) NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  INDEX idx_auth_status (account_type, provider_approval_status),
  CONSTRAINT fk_account_auth_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;
