<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Provider extends Model
{
    protected $table = 'providers';
    public const UPDATED_AT = null;

    protected $fillable = [
        'user_id',
        'provider_type',
        'display_name_ar',
        'display_name_en',
        'status',
        'review_notes',
        'is_online',
        'estimated_arrival_mins',
        'rating_avg',
        'rating_count',
        'approved_at',
        'approved_by',
    ];

    protected $casts = [
        'is_online' => 'boolean',
        'estimated_arrival_mins' => 'integer',
        'rating_avg' => 'float',
        'rating_count' => 'integer',
        'approved_at' => 'datetime',
    ];

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class, 'user_id');
    }

    public function documents(): HasMany
    {
        return $this->hasMany(ProviderDocument::class, 'provider_id');
    }

    public function ratings(): HasMany
    {
        return $this->hasMany(Rating::class, 'provider_id');
    }
}
