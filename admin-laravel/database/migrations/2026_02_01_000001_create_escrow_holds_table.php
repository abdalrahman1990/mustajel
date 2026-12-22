<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        if (Schema::hasTable('wallets')) {
            Schema::table('wallets', function (Blueprint $table) {
                if (!Schema::hasColumn('wallets', 'escrow_held_sar')) {
                    $table->decimal('escrow_held_sar', 10, 2)->default(0)->after('balance_sar');
                }
                if (!Schema::hasColumn('wallets', 'provider_available_sar')) {
                    $table->decimal('provider_available_sar', 10, 2)->default(0)->after('escrow_held_sar');
                }
                if (!Schema::hasColumn('wallets', 'total_released_sar')) {
                    $table->decimal('total_released_sar', 10, 2)->default(0)->after('provider_available_sar');
                }
                if (!Schema::hasColumn('wallets', 'total_refunded_sar')) {
                    $table->decimal('total_refunded_sar', 10, 2)->default(0)->after('total_released_sar');
                }
            });
        }

        if (!Schema::hasTable('escrow_holds')) {
            Schema::create('escrow_holds', function (Blueprint $table) {
                $table->id();
                $table->unsignedBigInteger('order_id')->nullable();
                $table->string('order_code', 32)->unique();
                $table->unsignedBigInteger('customer_user_id')->nullable();
                $table->unsignedBigInteger('provider_id')->nullable();
                $table->string('service_name_ar', 120);
                $table->string('service_name_en', 120);
                $table->string('provider_name', 160);
                $table->decimal('amount_sar', 10, 2);
                $table->decimal('platform_fee_sar', 10, 2)->default(0);
                $table->decimal('provider_net_sar', 10, 2)->default(0);
                $table->enum('payment_method', ['MADA', 'APPLE_PAY', 'CARD', 'WALLET'])->default('MADA');
                $table->string('gateway_ref', 128);
                $table->string('masked_instrument', 64)->nullable();
                $table->enum('status', ['HELD', 'RELEASED', 'REFUNDED', 'DISPUTED'])->default('HELD');
                $table->timestamp('settled_at')->nullable();
                $table->timestamps();
                $table->index(['status', 'provider_id']);
            });
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('escrow_holds');
    }
};
