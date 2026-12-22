<?php

use App\Http\Controllers\Api\AdminApiController;
use App\Http\Controllers\Api\EmergencyDispatchController;
use App\Http\Controllers\Api\ProviderStatusController;
use Illuminate\Support\Facades\Route;

// Public service catalog consumed by Mosta'jel Android client
Route::get('/services', [AdminApiController::class, 'services']);

// Authenticated Emergency Service Request & Dispatch Lifecycle (Client, Provider, or Admin)
Route::prefix('emergency')->middleware(['auth.bearer:CLIENT|PROVIDER|ADMIN'])->group(function () {
    Route::get('/requests', [EmergencyDispatchController::class, 'index']);
    Route::post('/requests', [EmergencyDispatchController::class, 'store']);
    Route::get('/requests/{orderId}', [EmergencyDispatchController::class, 'show'])->whereNumber('orderId');
    Route::post('/requests/{orderId}/dispatch-wave', [EmergencyDispatchController::class, 'dispatchWave'])->whereNumber('orderId');
    Route::patch('/requests/{orderId}/status', [EmergencyDispatchController::class, 'updateStatus'])->whereNumber('orderId');
});

// Authenticated Provider Self-Service Status, GPS Heartbeat & Wave Acceptance
Route::prefix('provider')->middleware(['auth.bearer:PROVIDER'])->group(function () {
    Route::patch('/me/status', [ProviderStatusController::class, 'updateMyStatus']);
    Route::post('/me/orders/{orderId}/accept', [ProviderStatusController::class, 'acceptOffer'])->whereNumber('orderId');
});

// RBAC-protected Admin REST routes (Bearer SHA-256 session + admin_roles)
Route::prefix('admin')->middleware(['admin.rbac'])->group(function () {
    Route::post('/providers/{id}/decision', [AdminApiController::class, 'decideProvider'])
        ->middleware('admin.rbac:providers.review');
    Route::post('/providers/{providerId}/documents/{documentId}/review', [AdminApiController::class, 'reviewProviderDocument'])
        ->whereNumber(['providerId', 'documentId'])
        ->middleware('admin.rbac:providers.review');
    Route::post('/providers/{providerId}/documents/verify-all', [AdminApiController::class, 'verifyAllProviderDocuments'])
        ->whereNumber('providerId')
        ->middleware('admin.rbac:providers.review');
    Route::patch('/providers/{providerId}/status', [ProviderStatusController::class, 'adminUpdateStatus'])
        ->whereNumber('providerId')
        ->middleware('admin.rbac:dispatch.manage');

    Route::post('/services', [AdminApiController::class, 'createService'])
        ->middleware('admin.rbac:services.manage');
    Route::patch('/services/{slug}', [AdminApiController::class, 'toggleService'])
        ->middleware('admin.rbac:services.manage');

    Route::post('/disputes/{id}/resolve', [AdminApiController::class, 'resolveDispute'])
        ->middleware('admin.rbac:disputes.resolve');

    Route::patch('/settings', [AdminApiController::class, 'updateSettings'])
        ->middleware('admin.rbac:settings.manage');

    Route::get('/audit-logs', [AdminApiController::class, 'auditLogs'])
        ->middleware('admin.rbac:audit.read');

    Route::get('/dispatch/heatmap', [AdminApiController::class, 'dispatchHeatmap'])
        ->middleware('admin.rbac:dispatch.manage');
    Route::get('/dispatch/hourly-volume', [AdminApiController::class, 'dispatchHourlyVolume'])
        ->middleware('admin.rbac:dispatch.manage');
    Route::get('/dispatch/active-providers', [AdminApiController::class, 'dispatchActiveProviders'])
        ->middleware('admin.rbac:dispatch.manage');
    Route::get('/analytics/revenue', [AdminApiController::class, 'revenueAnalytics'])
        ->middleware('admin.rbac:audit.read');
    Route::post('/dispatch/waves', [AdminApiController::class, 'triggerWave'])
        ->middleware('admin.rbac:dispatch.manage');

    Route::post('/emergency/requests/{orderId}/assign', [EmergencyDispatchController::class, 'assignProvider'])
        ->whereNumber('orderId')
        ->middleware('admin.rbac:dispatch.manage');
});
