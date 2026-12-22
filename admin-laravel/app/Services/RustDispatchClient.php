<?php

namespace App\Services;

use Illuminate\Support\Facades\Http;
use Throwable;

class RustDispatchClient
{
    private string $baseUrl;
    private string $secret;

    public function __construct()
    {
        $this->baseUrl = rtrim((string) config('mostajel.rust_dispatch_url', 'http://127.0.0.1:8088'), '/');
        $this->secret = (string) config('mostajel.internal_service_secret', '');
    }

    public function health(): array
    {
        try {
            $response = Http::timeout(3)->get($this->baseUrl.'/health');
            return [
                'online' => $response->successful(),
                'status_code' => $response->status(),
                'data' => $response->json(),
                'error' => $response->successful() ? null : 'Rust service degraded (HTTP '.$response->status().')',
            ];
        } catch (Throwable $e) {
            return [
                'online' => false,
                'status_code' => 0,
                'data' => null,
                'error' => 'Rust dispatch service unreachable',
            ];
        }
    }

    public function heatmap(): array
    {
        try {
            $response = Http::timeout(4)
                ->withHeaders(['X-Internal-Secret' => $this->secret])
                ->get($this->baseUrl.'/api/v1/dispatch/heatmap');

            if (!$response->successful()) {
                return [
                    'online' => false,
                    'data' => null,
                    'error' => 'Rust heatmap returned HTTP '.$response->status(),
                ];
            }

            return [
                'online' => true,
                'data' => $response->json(),
                'error' => null,
            ];
        } catch (Throwable $e) {
            return [
                'online' => false,
                'data' => null,
                'error' => 'Rust dispatch microservice is offline',
            ];
        }
    }

    public function hourlyVolume(int $hours = 24): array
    {
        $clamped = max(1, min(48, $hours));
        try {
            $response = Http::timeout(4)
                ->withHeaders(['X-Internal-Secret' => $this->secret])
                ->get($this->baseUrl.'/api/v1/dispatch/hourly-volume', [
                    'hours' => $clamped,
                ]);

            if (!$response->successful()) {
                return [
                    'online' => false,
                    'data' => null,
                    'error' => 'Rust hourly volume returned HTTP '.$response->status(),
                ];
            }

            return [
                'online' => true,
                'data' => $response->json(),
                'error' => null,
            ];
        } catch (Throwable $e) {
            return [
                'online' => false,
                'data' => null,
                'error' => 'Rust dispatch microservice is offline',
            ];
        }
    }

    public function activeProviders(?string $region = null, ?string $status = null): array
    {
        try {
            $query = [];
            if ($region !== null && $region !== '' && $region !== 'all') {
                $query['region'] = $region;
            }
            if ($status !== null && $status !== '' && $status !== 'all') {
                $query['status'] = $status;
            }

            $response = Http::timeout(4)
                ->withHeaders(['X-Internal-Secret' => $this->secret])
                ->get($this->baseUrl.'/api/v1/dispatch/active-providers', $query);

            if (!$response->successful()) {
                return [
                    'online' => false,
                    'data' => null,
                    'error' => 'Rust active providers returned HTTP '.$response->status(),
                ];
            }

            return [
                'online' => true,
                'data' => $response->json(),
                'error' => null,
            ];
        } catch (Throwable $e) {
            return [
                'online' => false,
                'data' => null,
                'error' => 'Rust dispatch microservice is offline',
            ];
        }
    }

    public function nearbyProviders(float $lat, float $lng, ?string $serviceSlug = null, float $radiusKm = 15.0): array
    {
        try {
            $query = [
                'lat' => $lat,
                'lng' => $lng,
                'radius_km' => $radiusKm,
            ];
            if ($serviceSlug !== null && $serviceSlug !== '') {
                $query['service_slug'] = $serviceSlug;
            }

            $response = Http::timeout(4)
                ->withHeaders(['X-Internal-Secret' => $this->secret])
                ->get($this->baseUrl.'/api/v1/dispatch/nearby', $query);

            return [
                'online' => $response->successful(),
                'data' => $response->successful() ? $response->json() : [],
                'error' => $response->successful() ? null : 'Rust nearby query failed',
            ];
        } catch (Throwable $e) {
            return [
                'online' => false,
                'data' => [],
                'error' => 'Rust dispatch microservice is offline',
            ];
        }
    }

    public function triggerDispatchWave(int $orderId, int $waveNo = 1): array
    {
        try {
            $response = Http::timeout(5)
                ->withHeaders(['X-Internal-Secret' => $this->secret])
                ->post($this->baseUrl.'/api/v1/dispatch/waves', [
                    'order_id' => $orderId,
                    'wave_no' => $waveNo,
                ]);

            return [
                'online' => true,
                'ok' => $response->successful(),
                'status_code' => $response->status(),
                'data' => $response->json(),
                'error' => $response->successful() ? null : ($response->json('error') ?? 'Wave dispatch failed'),
            ];
        } catch (Throwable $e) {
            return [
                'online' => false,
                'ok' => false,
                'status_code' => 503,
                'data' => null,
                'error' => 'Rust dispatch microservice is unreachable',
            ];
        }
    }
}
