-- ============================================================================
-- مستعجل (Mosta'jel) — Phase 3 Production MySQL 8.0+ Schema (InnoDB + SRID 4326)
-- Target Market: Saudi Arabia (SAR, VAT 15%, +966 E.164)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS mostajel_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE mostajel_db;

-- 1. Users & Phone OTP Challenges
CREATE TABLE users (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  phone_e164 VARCHAR(20) NOT NULL UNIQUE,
  full_name VARCHAR(120) NOT NULL,
  role ENUM('CUSTOMER', 'PROVIDER', 'ADMIN') NOT NULL DEFAULT 'CUSTOMER',
  preferred_lang ENUM('ar', 'en') NOT NULL DEFAULT 'ar',
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB;

CREATE TABLE otp_challenges (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  phone_e164 VARCHAR(20) NOT NULL,
  otp_hash CHAR(64) NOT NULL,
  attempts_count TINYINT UNSIGNED NOT NULL DEFAULT 0,
  request_count_window TINYINT UNSIGNED NOT NULL DEFAULT 1,
  expires_at DATETIME(3) NOT NULL,
  locked_until DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  INDEX idx_otp_phone_created (phone_e164, created_at)
) ENGINE=InnoDB;

-- 2. Admin RBAC & Immutable Audit Trail
CREATE TABLE admin_roles (
  user_id BIGINT UNSIGNED PRIMARY KEY,
  admin_role ENUM('SUPER_ADMIN', 'OPS_REVIEWER', 'FINANCE', 'SUPPORT') NOT NULL,
  permissions_json JSON NOT NULL,
  assigned_by BIGINT UNSIGNED NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_admin_roles_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  actor_user_id BIGINT UNSIGNED NOT NULL,
  actor_role VARCHAR(32) NOT NULL,
  action VARCHAR(80) NOT NULL,
  entity_type VARCHAR(48) NOT NULL,
  entity_id VARCHAR(64) NOT NULL,
  before_json JSON NULL,
  after_json JSON NULL,
  ip_address VARCHAR(45) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  INDEX idx_audit_entity (entity_type, entity_id),
  INDEX idx_audit_created (created_at DESC)
) ENGINE=InnoDB;

-- 3. Providers, KYC Documents, Custom Pricing & Spatial Live Locations
CREATE TABLE providers (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL UNIQUE,
  provider_type ENUM('INDIVIDUAL', 'COMPANY') NOT NULL DEFAULT 'INDIVIDUAL',
  display_name_ar VARCHAR(120) NOT NULL,
  display_name_en VARCHAR(120) NOT NULL,
  commercial_reg_no_enc VARBINARY(255) NULL,
  status ENUM('DRAFT', 'UNDER_REVIEW', 'NEEDS_INFO', 'APPROVED', 'REJECTED', 'SUSPENDED') NOT NULL DEFAULT 'DRAFT',
  review_notes TEXT NULL,
  is_online TINYINT(1) NOT NULL DEFAULT 0,
  estimated_arrival_mins INT UNSIGNED NOT NULL DEFAULT 15,
  rating_avg DECIMAL(3,2) NOT NULL DEFAULT 5.00,
  rating_count INT UNSIGNED NOT NULL DEFAULT 0,
  approved_at DATETIME(3) NULL,
  approved_by BIGINT UNSIGNED NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  INDEX idx_providers_status_online (status, is_online),
  CONSTRAINT fk_providers_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE provider_documents (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  provider_id BIGINT UNSIGNED NOT NULL,
  doc_type ENUM('NATIONAL_ID', 'IQAMA', 'CR_LICENSE', 'VEHICLE_REG', 'INSURANCE', 'CERT') NOT NULL,
  file_url VARCHAR(512) NOT NULL,
  verification_status ENUM('PENDING', 'VERIFIED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
  rejection_note VARCHAR(255) NULL,
  uploaded_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_provider_docs_provider FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE provider_locations (
  provider_id BIGINT UNSIGNED PRIMARY KEY,
  coords POINT NOT NULL SRID 4326,
  heading_deg SMALLINT UNSIGNED NOT NULL DEFAULT 0,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  SPATIAL INDEX idx_provider_coords (coords),
  CONSTRAINT fk_provider_loc_provider FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. Dashboard-Extensible Services Catalog
CREATE TABLE services (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  slug VARCHAR(40) NOT NULL UNIQUE,
  name_ar VARCHAR(80) NOT NULL,
  name_en VARCHAR(80) NOT NULL,
  icon_key VARCHAR(40) NOT NULL DEFAULT 'maintenance',
  is_active TINYINT(1) NOT NULL DEFAULT 0,
  base_inspection_fee DECIMAL(10,2) NOT NULL DEFAULT 80.00,
  per_km_rate DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  commission_pct DECIMAL(5,2) NOT NULL DEFAULT 15.00,
  default_eta_mins INT UNSIGNED NOT NULL DEFAULT 15,
  requires_dropoff TINYINT(1) NOT NULL DEFAULT 0,
  requires_before_after_photos TINYINT(1) NOT NULL DEFAULT 0,
  requires_slots_and_bag TINYINT(1) NOT NULL DEFAULT 0,
  sort_order INT UNSIGNED NOT NULL DEFAULT 100
) ENGINE=InnoDB;

CREATE TABLE provider_services (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  provider_id BIGINT UNSIGNED NOT NULL,
  service_id BIGINT UNSIGNED NOT NULL,
  custom_base_price DECIMAL(10,2) NULL,
  is_enabled TINYINT(1) NOT NULL DEFAULT 1,
  UNIQUE KEY uq_provider_service (provider_id, service_id),
  CONSTRAINT fk_ps_provider FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE CASCADE,
  CONSTRAINT fk_ps_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE service_field_definitions (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  service_id BIGINT UNSIGNED NOT NULL,
  field_key VARCHAR(48) NOT NULL,
  label_ar VARCHAR(100) NOT NULL,
  label_en VARCHAR(100) NOT NULL,
  field_type ENUM('TEXT', 'NUMBER', 'SELECT', 'SLOT', 'PHOTO') NOT NULL,
  options_json JSON NULL,
  is_required TINYINT(1) NOT NULL DEFAULT 0,
  CONSTRAINT fk_sfd_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. Orders, Dispatch Waves (60s Radius Expansion), Quotes & Vertical Details
CREATE TABLE orders (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_code VARCHAR(16) NOT NULL UNIQUE,
  customer_id BIGINT UNSIGNED NOT NULL,
  provider_id BIGINT UNSIGNED NULL,
  service_id BIGINT UNSIGNED NOT NULL,
  status ENUM(
    'NEW', 'ACCEPTED', 'ON_THE_WAY', 'INSPECTING',
    'AWAITING_PRICE_APPROVAL', 'IN_PROGRESS', 'COMPLETED',
    'CANCELLED', 'DISPUTED'
  ) NOT NULL DEFAULT 'NEW',
  pickup_coords POINT NOT NULL SRID 4326,
  pickup_address_ar VARCHAR(255) NOT NULL,
  pickup_address_en VARCHAR(255) NOT NULL,
  promised_eta_mins INT UNSIGNED NOT NULL,
  promised_eta_at DATETIME(3) NOT NULL,
  arrived_at DATETIME(3) NULL,
  sla_late_credit_applied TINYINT(1) NOT NULL DEFAULT 0,
  estimated_min DECIMAL(10,2) NOT NULL,
  estimated_max DECIMAL(10,2) NOT NULL,
  approved_final_total DECIMAL(10,2) NULL,
  commission_pct_snapshot DECIMAL(5,2) NOT NULL DEFAULT 15.00,
  platform_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  provider_net DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  payment_method ENUM('MADA', 'CARD', 'APPLE_PAY', 'CASH', 'WALLET') NOT NULL DEFAULT 'MADA',
  payment_status ENUM('UNPAID', 'AUTHORIZED', 'PAID', 'REFUNDED') NOT NULL DEFAULT 'UNPAID',
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  SPATIAL INDEX idx_order_pickup (pickup_coords),
  INDEX idx_orders_status (status, created_at DESC),
  CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT fk_orders_provider FOREIGN KEY (provider_id) REFERENCES providers(id),
  CONSTRAINT fk_orders_service FOREIGN KEY (service_id) REFERENCES services(id)
) ENGINE=InnoDB;

CREATE TABLE order_dispatch_waves (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NOT NULL,
  wave_no TINYINT UNSIGNED NOT NULL,
  radius_km SMALLINT UNSIGNED NOT NULL,
  provider_id BIGINT UNSIGNED NOT NULL,
  offer_status ENUM('SENT', 'ACCEPTED', 'DECLINED', 'EXPIRED') NOT NULL DEFAULT 'SENT',
  sent_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  expires_at DATETIME(3) NOT NULL,
  CONSTRAINT fk_odw_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_odw_provider FOREIGN KEY (provider_id) REFERENCES providers(id)
) ENGINE=InnoDB;

CREATE TABLE order_quotes (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NOT NULL,
  provider_id BIGINT UNSIGNED NOT NULL,
  items_json JSON NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  vat_amount DECIMAL(10,2) NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL,
  status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
  customer_responded_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_quotes_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE order_media (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NOT NULL,
  stage ENUM('ISSUE', 'TOWING_BEFORE', 'TOWING_AFTER', 'CHAT') NOT NULL,
  file_url VARCHAR(512) NOT NULL,
  uploaded_by_user_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_media_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE order_towing_details (
  order_id BIGINT UNSIGNED PRIMARY KEY,
  dropoff_coords POINT NOT NULL SRID 4326,
  dropoff_address VARCHAR(255) NOT NULL,
  distance_km DECIMAL(6,2) NOT NULL,
  vehicle_plate VARCHAR(24) NULL,
  vehicle_model VARCHAR(80) NULL,
  SPATIAL INDEX idx_towing_dropoff (dropoff_coords),
  CONSTRAINT fk_towing_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE order_laundry_details (
  order_id BIGINT UNSIGNED PRIMARY KEY,
  pickup_slot_start DATETIME NOT NULL,
  pickup_slot_end DATETIME NOT NULL,
  delivery_slot_start DATETIME NOT NULL,
  delivery_slot_end DATETIME NOT NULL,
  item_count SMALLINT UNSIGNED NOT NULL,
  bag_code VARCHAR(32) NOT NULL,
  CONSTRAINT fk_laundry_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. Wallets, Payments (Tokenized), Chat, Ratings, Disputes & Platform Settings
CREATE TABLE wallets (
  user_id BIGINT UNSIGNED PRIMARY KEY,
  balance_sar DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_wallets_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE wallet_transactions (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  wallet_user_id BIGINT UNSIGNED NOT NULL,
  order_id BIGINT UNSIGNED NULL,
  tx_type ENUM('SLA_LATE_CREDIT', 'ORDER_PAYMENT', 'REFUND', 'PAYOUT', 'TOPUP') NOT NULL,
  amount_sar DECIMAL(10,2) NOT NULL,
  note_ar VARCHAR(255) NOT NULL,
  note_en VARCHAR(255) NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_wtx_user FOREIGN KEY (wallet_user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE payments (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NOT NULL,
  gateway_provider VARCHAR(32) NOT NULL,
  gateway_tx_ref VARCHAR(128) NOT NULL,
  amount_sar DECIMAL(10,2) NOT NULL,
  method ENUM('MADA', 'CARD', 'APPLE_PAY', 'CASH', 'WALLET') NOT NULL,
  status ENUM('AUTHORIZED', 'CAPTURED', 'FAILED', 'REFUNDED') NOT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

CREATE TABLE chat_messages (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NOT NULL,
  sender_user_id BIGINT UNSIGNED NOT NULL,
  body_text TEXT NOT NULL,
  attachment_url VARCHAR(512) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_chat_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE ratings (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NOT NULL UNIQUE,
  customer_id BIGINT UNSIGNED NOT NULL,
  provider_id BIGINT UNSIGNED NOT NULL,
  stars TINYINT UNSIGNED NOT NULL,
  comment VARCHAR(500) NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  CONSTRAINT fk_ratings_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

CREATE TABLE disputes (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT UNSIGNED NOT NULL UNIQUE,
  opened_by_user_id BIGINT UNSIGNED NOT NULL,
  reason_code VARCHAR(40) NOT NULL,
  description TEXT NOT NULL,
  status ENUM('OPEN', 'UNDER_INVESTIGATION', 'RESOLVED_REFUND', 'RESOLVED_NO_REFUND') NOT NULL DEFAULT 'OPEN',
  refund_amount_sar DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  resolved_by_admin_id BIGINT UNSIGNED NULL,
  resolution_note TEXT NULL,
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  resolved_at DATETIME(3) NULL,
  CONSTRAINT fk_disputes_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

CREATE TABLE platform_settings (
  setting_key VARCHAR(64) PRIMARY KEY,
  setting_value_json JSON NOT NULL,
  updated_by_admin_id BIGINT UNSIGNED NULL,
  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB;

-- ============================================================================
-- Seed v1 Services (Plumbing, Electricity, Towing Active; Others Configurable)
-- ============================================================================
INSERT INTO services (slug, name_ar, name_en, icon_key, is_active, base_inspection_fee, per_km_rate, commission_pct, default_eta_mins, requires_dropoff, requires_before_after_photos, requires_slots_and_bag, sort_order)
VALUES
  ('plumbing',    'السباكة',        'Plumbing',            'plumbing',    1,  85.00, 0.00, 15.00, 14, 0, 0, 0, 1),
  ('electricity', 'الكهرباء',       'Electricity',         'electricity', 1,  95.00, 0.00, 15.00, 12, 0, 0, 0, 2),
  ('towing',      'سطحة سيارات',    'Car Towing',          'towing',      1, 140.00, 6.00, 12.00, 16, 1, 1, 0, 3),
  ('ac',          'تكييف وتبريد',   'AC & Cooling',        'ac',          0, 110.00, 0.00, 15.00, 20, 0, 0, 0, 4),
  ('carpentry',   'النجارة',        'Carpentry',           'carpentry',   0, 100.00, 0.00, 15.00, 25, 0, 0, 0, 5),
  ('cleaning',    'تنظيف سريع',     'Express Cleaning',    'cleaning',    0, 120.00, 0.00, 15.00, 30, 0, 0, 0, 6),
  ('laundry',     'غسيل وكوي',      'Laundry',             'laundry',     0,  55.00, 0.00, 12.00, 35, 0, 0, 1, 7),
  ('maintenance', 'صيانة عامة',     'General Maintenance', 'maintenance', 0,  90.00, 0.00, 15.00, 20, 0, 0, 0, 8);

INSERT INTO platform_settings (setting_key, setting_value_json)
VALUES
  ('default_commission_pct', JSON_OBJECT('value', 15)),
  ('sla_late_credit_pct', JSON_OBJECT('value', 10)),
  ('dispatch_wave_seconds', JSON_OBJECT('value', 60)),
  ('vat_pct', JSON_OBJECT('value', 15));
