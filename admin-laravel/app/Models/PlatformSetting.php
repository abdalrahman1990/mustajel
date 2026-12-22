<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class PlatformSetting extends Model
{
    protected $table = 'platform_settings';
    protected $primaryKey = 'setting_key';
    public $incrementing = false;
    protected $keyType = 'string';
    public const CREATED_AT = null;

    protected $fillable = [
        'setting_key',
        'setting_value_json',
        'updated_by_admin_id',
    ];

    protected $casts = [
        'setting_value_json' => 'array',
    ];

    public static function getInt(string $key, int $default): int
    {
        $record = static::find($key);
        $val = $record?->setting_value_json['value'] ?? null;
        return is_numeric($val) ? (int) $val : $default;
    }
}
