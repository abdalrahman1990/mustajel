<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasTable('ratings')) {
            DB::statement(<<<'SQL'
                CREATE TABLE ratings (
                  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                  order_id BIGINT UNSIGNED NOT NULL UNIQUE,
                  customer_id BIGINT UNSIGNED NOT NULL,
                  provider_id BIGINT UNSIGNED NOT NULL,
                  stars TINYINT UNSIGNED NOT NULL,
                  comment VARCHAR(500) NULL,
                  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                  INDEX idx_ratings_provider_created (provider_id, created_at DESC),
                  CONSTRAINT fk_ratings_order FOREIGN KEY (order_id) REFERENCES orders(id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            SQL);
        }
    }

    public function down(): void
    {
        // Forward-only schema for production safety
    }
};
