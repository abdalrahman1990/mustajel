<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class ServiceCatalog extends Model
{
    protected $table = 'services';
    public $timestamps = false;

    protected $fillable = [
        'slug',
        'name_ar',
        'name_en',
        'icon_key',
        'is_active',
        'base_inspection_fee',
        'per_km_rate',
        'commission_pct',
        'default_eta_mins',
        'requires_dropoff',
        'requires_before_after_photos',
        'requires_slots_and_bag',
        'sort_order',
    ];

    protected $casts = [
        'is_active' => 'boolean',
        'base_inspection_fee' => 'float',
        'per_km_rate' => 'float',
        'commission_pct' => 'float',
        'default_eta_mins' => 'integer',
        'requires_dropoff' => 'boolean',
        'requires_before_after_photos' => 'boolean',
        'requires_slots_and_bag' => 'boolean',
        'sort_order' => 'integer',
    ];

    public function toApiDto(): array
    {
        return [
            'id' => (string) $this->id,
            'slug' => $this->slug,
            'name_ar' => $this->name_ar,
            'name_en' => $this->name_en,
            'base_inspection_fee' => (int) round($this->base_inspection_fee),
            'per_km_rate' => (int) round($this->per_km_rate),
            'default_eta_mins' => (int) $this->default_eta_mins,
            'commission_pct' => (int) round($this->commission_pct),
            'is_active' => (bool) $this->is_active,
            'requires_dropoff' => (bool) $this->requires_dropoff,
            'requires_before_after_photos' => (bool) $this->requires_before_after_photos,
            'requires_slots_and_bag' => (bool) $this->requires_slots_and_bag,
        ];
    }
}
