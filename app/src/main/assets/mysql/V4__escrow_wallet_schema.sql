-- Mosta'jel (مستعجل) MySQL 8.0 Migration V4: SAR Digital Escrow Wallet & Gateway Metadata
-- Supports Mada, Apple Pay (Web/iOS token session), Card, and Wallet escrow settlements.
-- Never stores full card numbers (PAN) or CVV values.

ALTER TABLE wallets
  ADD COLUMN escrow_held_sar DECIMAL(10,2) NOT NULL DEFAULT 0.00 AFTER balance_sar,
  ADD COLUMN provider_available_sar DECIMAL(10,2) NOT NULL DEFAULT 0.00 AFTER escrow_held_sar,
  ADD COLUMN total_released_sar DECIMAL(10,2) NOT NULL DEFAULT 0.00 AFTER provider_available_sar,
  ADD COLUMN total_refunded_sar DECIMAL(10,2) NOT NULL DEFAULT 0.00 AFTER total_released_sar;

ALTER TABLE wallet_transactions
  ADD COLUMN tx_category VARCHAR(32) NOT NULL DEFAULT 'GENERAL' AFTER tx_type,
  ADD COLUMN gateway VARCHAR(24) NOT NULL DEFAULT 'WALLET' AFTER tx_category,
  ADD COLUMN gateway_ref VARCHAR(128) NULL AFTER gateway,
  ADD COLUMN escrow_status ENUM('HELD','RELEASED','REFUNDED','DISPUTED') NULL AFTER gateway_ref;

CREATE TABLE IF NOT EXISTS escrow_holds (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NULL,
  order_code VARCHAR(32) NOT NULL UNIQUE,
  customer_user_id BIGINT UNSIGNED NULL,
  provider_id BIGINT UNSIGNED NULL,
  service_name_ar VARCHAR(120) NOT NULL,
  service_name_en VARCHAR(120) NOT NULL,
  provider_name VARCHAR(160) NOT NULL,
  amount_sar DECIMAL(10,2) NOT NULL,
  platform_fee_sar DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  provider_net_sar DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  payment_method ENUM('MADA','APPLE_PAY','CARD','WALLET') NOT NULL DEFAULT 'MADA',
  gateway_ref VARCHAR(128) NOT NULL,
  masked_instrument VARCHAR(64) NULL,
  status ENUM('HELD','RELEASED','REFUNDED','DISPUTED') NOT NULL DEFAULT 'HELD',
  settled_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  INDEX idx_escrow_status (status),
  INDEX idx_escrow_provider (provider_id, status),
  CONSTRAINT fk_escrow_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE SET NULL,
  CONSTRAINT fk_escrow_customer FOREIGN KEY (customer_user_id) REFERENCES users(id) ON DELETE SET NULL,
  CONSTRAINT fk_escrow_provider FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE SET NULL
) ENGINE=InnoDB;
