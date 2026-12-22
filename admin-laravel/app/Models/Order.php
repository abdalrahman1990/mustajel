<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Order extends Model
{
    protected $table = 'orders';
    public const UPDATED_AT = null;

    protected $fillable = [
        'order_code',
        'customer_id',
        'provider_id',
        'service_id',
        'region_id',
        'status',
        'pickup_address_ar',
        'pickup_address_en',
        'promised_eta_mins',
        'promised_eta_at',
        'arrived_at',
        'sla_late_credit_applied',
        'estimated_min',
        'estimated_max',
        'approved_final_total',
        'commission_pct_snapshot',
        'platform_fee',
        'provider_net',
        'payment_method',
        'payment_status',
    ];

    protected $casts = [
        'sla_late_credit_applied' => 'boolean',
        'estimated_min' => 'float',
        'estimated_max' => 'float',
        'approved_final_total' => 'float',
        'platform_fee' => 'float',
        'provider_net' => 'float',
        'promised_eta_at' => 'datetime',
        'arrived_at' => 'datetime',
    ];

    public function customer(): BelongsTo
    {
        return $this->belongsTo(User::class, 'customer_id');
    }

    public function provider(): BelongsTo
    {
        return $this->belongsTo(Provider::class, 'provider_id');
    }

    public function service(): BelongsTo
    {
        return $this->belongsTo(ServiceCatalog::class, 'service_id');
    }

    public function region(): BelongsTo
    {
        return $this->belongsTo(Region::class, 'region_id');
    }
}
