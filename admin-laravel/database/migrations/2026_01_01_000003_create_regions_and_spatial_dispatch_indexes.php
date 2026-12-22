<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasTable('regions')) {
            DB::statement(<<<'SQL'
                CREATE TABLE regions (
                  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                  code VARCHAR(16) NOT NULL UNIQUE,
                  name_ar VARCHAR(80) NOT NULL,
                  name_en VARCHAR(80) NOT NULL,
                  center_coords POINT NOT NULL SRID 4326,
                  boundary POLYGON NOT NULL SRID 4326,
                  radius_km DECIMAL(6,2) NOT NULL DEFAULT 35.00,
                  dispatch_priority TINYINT UNSIGNED NOT NULL DEFAULT 10,
                  is_active TINYINT(1) NOT NULL DEFAULT 1,
                  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                  updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
                  SPATIAL INDEX idx_regions_center (center_coords),
                  SPATIAL INDEX idx_regions_boundary (boundary),
                  INDEX idx_regions_active_priority (is_active, dispatch_priority)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            SQL);
        }

        if (!Schema::hasTable('provider_regions')) {
            DB::statement(<<<'SQL'
                CREATE TABLE provider_regions (
                  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                  provider_id BIGINT UNSIGNED NOT NULL,
                  region_id BIGINT UNSIGNED NOT NULL,
                  is_primary TINYINT(1) NOT NULL DEFAULT 1,
                  max_radius_km SMALLINT UNSIGNED NOT NULL DEFAULT 25,
                  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                  UNIQUE KEY uq_provider_region (provider_id, region_id),
                  INDEX idx_pr_region_primary (region_id, is_primary, provider_id),
                  CONSTRAINT fk_pr_provider FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE CASCADE,
                  CONSTRAINT fk_pr_region FOREIGN KEY (region_id) REFERENCES regions(id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            SQL);
        }

        $this->ensureIndex('providers', 'idx_providers_dispatch_fast', 'ALTER TABLE providers ADD INDEX idx_providers_dispatch_fast (status, is_online, rating_avg DESC, id)');
        $this->ensureIndex('provider_locations', 'idx_provider_coords', 'ALTER TABLE provider_locations ADD SPATIAL INDEX idx_provider_coords (coords)');
        $this->ensureIndex('provider_locations', 'idx_provider_loc_updated', 'ALTER TABLE provider_locations ADD INDEX idx_provider_loc_updated (updated_at DESC)');
        $this->ensureIndex('provider_services', 'idx_ps_service_enabled', 'ALTER TABLE provider_services ADD INDEX idx_ps_service_enabled (service_id, is_enabled, provider_id)');
        $this->ensureIndex('order_dispatch_waves', 'idx_odw_order_provider_status', 'ALTER TABLE order_dispatch_waves ADD INDEX idx_odw_order_provider_status (order_id, provider_id, offer_status)');

        if (Schema::hasTable('orders') && !Schema::hasColumn('orders', 'region_id')) {
            DB::statement(<<<'SQL'
                ALTER TABLE orders
                  ADD COLUMN region_id BIGINT UNSIGNED NULL AFTER service_id,
                  ADD INDEX idx_orders_dispatch_fast (status, service_id, region_id, created_at DESC),
                  ADD CONSTRAINT fk_orders_region FOREIGN KEY (region_id) REFERENCES regions(id) ON DELETE SET NULL
            SQL);
        }

        DB::statement(<<<'SQL'
            INSERT INTO regions (code, name_ar, name_en, center_coords, boundary, radius_km, dispatch_priority, is_active)
            VALUES
              (
                'RUH', 'الرياض', 'Riyadh',
                ST_GeomFromText('POINT(46.6753 24.7136)', 4326, 'axis-order=long-lat'),
                ST_GeomFromText('POLYGON((46.1500 24.2000, 47.2000 24.2000, 47.2000 25.2500, 46.1500 25.2500, 46.1500 24.2000))', 4326, 'axis-order=long-lat'),
                55.00, 1, 1
              ),
              (
                'JED', 'جدة', 'Jeddah',
                ST_GeomFromText('POINT(39.1925 21.4858)', 4326, 'axis-order=long-lat'),
                ST_GeomFromText('POLYGON((38.8000 21.1000, 39.6000 21.1000, 39.6000 21.9000, 38.8000 21.9000, 38.8000 21.1000))', 4326, 'axis-order=long-lat'),
                45.00, 2, 1
              ),
              (
                'DMM', 'الدمام', 'Dammam',
                ST_GeomFromText('POINT(50.0888 26.4207)', 4326, 'axis-order=long-lat'),
                ST_GeomFromText('POLYGON((49.7500 26.1500, 50.3500 26.1500, 50.3500 26.7000, 49.7500 26.7000, 49.7500 26.1500))', 4326, 'axis-order=long-lat'),
                35.00, 3, 1
              ),
              (
                'KHB', 'الخبر', 'Khobar',
                ST_GeomFromText('POINT(50.1971 26.2172)', 4326, 'axis-order=long-lat'),
                ST_GeomFromText('POLYGON((49.9000 25.9500, 50.4500 25.9500, 50.4500 26.4000, 49.9000 26.4000, 49.9000 25.9500))', 4326, 'axis-order=long-lat'),
                30.00, 4, 1
              ),
              (
                'MKH', 'مكة المكرمة', 'Makkah',
                ST_GeomFromText('POINT(39.8579 21.3891)', 4326, 'axis-order=long-lat'),
                ST_GeomFromText('POLYGON((39.5500 21.1500, 40.1500 21.1500, 40.1500 21.6500, 39.5500 21.6500, 39.5500 21.1500))', 4326, 'axis-order=long-lat'),
                35.00, 5, 1
              ),
              (
                'MDN', 'المدينة المنورة', 'Madinah',
                ST_GeomFromText('POINT(39.5692 24.5247)', 4326, 'axis-order=long-lat'),
                ST_GeomFromText('POLYGON((39.2500 24.2500, 39.9000 24.2500, 39.9000 24.8000, 39.2500 24.8000, 39.2500 24.2500))', 4326, 'axis-order=long-lat'),
                35.00, 6, 1
              )
            ON DUPLICATE KEY UPDATE
              name_ar = VALUES(name_ar),
              name_en = VALUES(name_en),
              center_coords = VALUES(center_coords),
              boundary = VALUES(boundary),
              radius_km = VALUES(radius_km),
              dispatch_priority = VALUES(dispatch_priority),
              is_active = VALUES(is_active)
        SQL);
    }

    public function down(): void
    {
        // Forward-only schema for production safety
    }

    private function ensureIndex(string $table, string $indexName, string $alterSql): void
    {
        if (!Schema::hasTable($table)) {
            return;
        }
        $exists = DB::selectOne('SHOW INDEX FROM `'.$table.'` WHERE Key_name = ?', [$indexName]);
        if ($exists === null) {
            DB::statement($alterSql);
        }
    }
};
