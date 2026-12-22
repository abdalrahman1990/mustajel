<?php

namespace Tests\Unit;

use App\Services\EmergencyDispatchService;
use PHPUnit\Framework\TestCase;

class EmergencyDispatchRulesTest extends TestCase
{
    public function test_order_state_machine_allows_valid_lifecycle_and_blocks_skips(): void
    {
        $this->assertTrue(EmergencyDispatchService::canTransition('NEW', 'ACCEPTED'));
        $this->assertTrue(EmergencyDispatchService::canTransition('ACCEPTED', 'ON_THE_WAY'));
        $this->assertTrue(EmergencyDispatchService::canTransition('ON_THE_WAY', 'INSPECTING'));
        $this->assertTrue(EmergencyDispatchService::canTransition('IN_PROGRESS', 'COMPLETED'));

        // Terminal states cannot transition
        $this->assertFalse(EmergencyDispatchService::canTransition('COMPLETED', 'IN_PROGRESS'));
        $this->assertFalse(EmergencyDispatchService::canTransition('CANCELLED', 'ACCEPTED'));
        // Cannot skip directly from NEW to COMPLETED
        $this->assertFalse(EmergencyDispatchService::canTransition('NEW', 'COMPLETED'));
    }

    public function test_dispatch_wave_radius_expands_across_waves(): void
    {
        $this->assertSame(5, EmergencyDispatchService::waveRadiusKm(1));
        $this->assertSame(12, EmergencyDispatchService::waveRadiusKm(2));
        $this->assertSame(25, EmergencyDispatchService::waveRadiusKm(3));
        $this->assertSame(45, EmergencyDispatchService::waveRadiusKm(4));
    }
}
