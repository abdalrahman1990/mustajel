<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Dispute extends Model
{
    protected $table = 'disputes';
    public const UPDATED_AT = null;

    protected $fillable = [
        'order_id',
        'opened_by_user_id',
        'reason_code',
        'description',
        'status',
        'refund_amount_sar',
        'resolved_by_admin_id',
        'resolution_note',
        'resolved_at',
    ];

    protected $casts = [
        'refund_amount_sar' => 'float',
        'resolved_at' => 'datetime',
    ];

    public function order(): BelongsTo
    {
        return $this->belongsTo(Order::class, 'order_id');
    }

    public function opener(): BelongsTo
    {
        return $this->belongsTo(User::class, 'opened_by_user_id');
    }
}
