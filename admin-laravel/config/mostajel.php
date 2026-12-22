<?php

return [
    'rust_dispatch_url' => env('MOSTAJEL_RUST_URL', 'http://127.0.0.1:8088'),
    'internal_service_secret' => env('INTERNAL_SERVICE_SECRET', ''),
    'admin_bootstrap_passcode' => env('ADMIN_BOOTSTRAP_PASSCODE', ''),
    'cors_allowed_origin' => env('CORS_ALLOWED_ORIGIN', 'http://localhost:8000'),
    'vat_pct' => 15,
    'supported_cities' => ['Riyadh', 'Jeddah', 'Dammam', 'Khobar', 'Makkah', 'Madinah'],
];
