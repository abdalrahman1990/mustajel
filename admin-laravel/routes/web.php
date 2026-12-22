<?php

use App\Http\Controllers\AdminAuthController;
use App\Http\Controllers\AdminDashboardController;
use Illuminate\Support\Facades\Route;

Route::get('/', fn () => redirect()->route('admin.dashboard'));

Route::get('/locale/{locale}', [AdminAuthController::class, 'switchLocale'])
    ->whereIn('locale', ['ar', 'en'])
    ->name('locale.switch');

Route::prefix('admin')->group(function () {
    Route::get('/login', [AdminAuthController::class, 'showLogin'])->name('admin.login');
    Route::post('/login', [AdminAuthController::class, 'login'])->name('admin.login.submit');
    Route::post('/claim', [AdminAuthController::class, 'claimBootstrap'])->name('admin.claim');
    Route::post('/logout', [AdminAuthController::class, 'logout'])->name('admin.logout');

    Route::middleware(['admin.web'])->group(function () {
        Route::get('/', [AdminDashboardController::class, 'index'])->name('admin.dashboard');
        Route::get('/telemetry/hourly-volume', [AdminDashboardController::class, 'hourlyVolumeTelemetry'])->name('admin.telemetry.hourly_volume');
        Route::get('/telemetry/active-providers', [AdminDashboardController::class, 'activeProvidersTelemetry'])->name('admin.telemetry.active_providers');
        Route::get('/telemetry/revenue-analytics', [AdminDashboardController::class, 'revenueAnalyticsTelemetry'])->name('admin.telemetry.revenue_analytics');
        Route::post('/providers/{id}/decision', [AdminDashboardController::class, 'decideProvider'])->name('admin.providers.decision');
        Route::post('/providers/{providerId}/documents/{documentId}/review', [AdminDashboardController::class, 'reviewDocument'])
            ->whereNumber(['providerId', 'documentId'])
            ->name('admin.providers.documents.review');
        Route::post('/providers/{providerId}/documents/verify-all', [AdminDashboardController::class, 'verifyAllDocuments'])
            ->whereNumber('providerId')
            ->name('admin.providers.documents.verify_all');
        Route::post('/services', [AdminDashboardController::class, 'createService'])->name('admin.services.create');
        Route::patch('/services/{slug}', [AdminDashboardController::class, 'toggleService'])->name('admin.services.toggle');
        Route::post('/disputes/{id}/resolve', [AdminDashboardController::class, 'resolveDispute'])->name('admin.disputes.resolve');
        Route::patch('/settings', [AdminDashboardController::class, 'updateSettings'])->name('admin.settings.update');
        Route::post('/orders/{orderId}/dispatch-wave', [AdminDashboardController::class, 'triggerWave'])->name('admin.dispatch.wave');
    });
});
