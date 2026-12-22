<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class EscrowHold extends Model
{
    protected $table = 'escrow_holds';

    protected $fillable = [
        'order_id',
        'order_code',
        'customer_user_id',
        'provider_id',
        'service_name_ar',
        'service_name_en',
        'provider_name',
        'amount_sar',
        'platform_fee_sar',
        'provider_net_sar',
        'payment_method',
        'gateway_ref',
        'masked_instrument',
        'status',
        'settled_at',
    ];

    protected $casts = [
        'amount_sar' => 'float',
        'platform_fee_sar' => 'float',
        'provider_net_sar' => 'float',
        'settled_at' => 'datetime',
    ];

    public function order(): BelongsTo
    {
        return $this->belongsTo(Order::class, 'order_id');
    }

    public function customer(): BelongsTo
    {
        return $this->belongsTo(User::class, 'customer_user_id');
    }

    public function provider(): BelongsTo
    {
        return $this->belongsTo(Provider::class, 'provider_id');
    }
}
