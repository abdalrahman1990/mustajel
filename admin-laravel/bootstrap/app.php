<?php

use App\Http\Middleware\VerifyAdminRbac;
use App\Http\Middleware\VerifyAdminWebSession;
use App\Http\Middleware\VerifyBearerSession;
use Illuminate\Foundation\Application;
use Illuminate\Foundation\Configuration\Exceptions;
use Illuminate\Foundation\Configuration\Middleware;

return Application::configure(basePath: dirname(__DIR__))
    ->withRouting(
        web: __DIR__.'/../routes/web.php',
        api: __DIR__.'/../routes/api.php',
        apiPrefix: 'api/v1',
        health: '/up',
    )
    ->withMiddleware(function (Middleware $middleware) {
        $middleware->trustProxies(at: '*');
        $middleware->alias([
            'admin.rbac'  => VerifyAdminRbac::class,
            'admin.web'   => VerifyAdminWebSession::class,
            'auth.bearer' => VerifyBearerSession::class,
        ]);
    })
    ->withExceptions(function (Exceptions $exceptions) {
        // Return JSON errors for /api/* routes automatically
    })
    ->create();
