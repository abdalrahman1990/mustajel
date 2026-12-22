<?php

namespace Tests\Unit;

use App\Models\AdminRole;
use App\Models\ServiceCatalog;
use PHPUnit\Framework\TestCase;

class ServiceCatalogDtoTest extends TestCase
{
    public function test_service_catalog_serializes_exact_android_dto_keys(): void
    {
        $service = new ServiceCatalog([
            'slug' => 'towing',
            'name_ar' => 'سطحة سيارات',
            'name_en' => 'Car Towing',
            'base_inspection_fee' => 140.00,
            'per_km_rate' => 6.00,
            'commission_pct' => 12.00,
            'default_eta_mins' => 16,
            'is_active' => true,
            'requires_dropoff' => true,
            'requires_before_after_photos' => true,
            'requires_slots_and_bag' => false,
        ]);
        $service->id = 3;

        $dto = $service->toApiDto();

        $this->assertSame('3', $dto['id']);
        $this->assertSame('towing', $dto['slug']);
        $this->assertSame(140, $dto['base_inspection_fee']);
        $this->assertSame(6, $dto['per_km_rate']);
        $this->assertTrue($dto['requires_dropoff']);
        $this->assertTrue($dto['requires_before_after_photos']);
        $this->assertFalse($dto['requires_slots_and_bag']);
    }

    public function test_admin_role_permission_checks_enforce_rbac(): void
    {
        $super = new AdminRole(['admin_role' => 'SUPER_ADMIN', 'permissions_json' => []]);
        $ops = new AdminRole(['admin_role' => 'OPS_REVIEWER', 'permissions_json' => ['providers.review', 'dispatch.manage']]);

        $this->assertTrue($super->hasPermission('settings.manage'));
        $this->assertTrue($ops->hasPermission('providers.review'));
        $this->assertFalse($ops->hasPermission('settings.manage'));
    }
}
