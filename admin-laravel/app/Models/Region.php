<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Region extends Model
{
    protected $table = 'regions';

    protected $fillable = [
        'code',
        'name_ar',
        'name_en',
        'radius_km',
        'dispatch_priority',
        'is_active',
    ];

    protected $casts = [
        'radius_km' => 'float',
        'dispatch_priority' => 'integer',
        'is_active' => 'boolean',
    ];
}
