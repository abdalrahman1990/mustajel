<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class AdminRole extends Model
{
    protected $table = 'admin_roles';
    protected $primaryKey = 'user_id';
    public $incrementing = false;
    public const CREATED_AT = null;

    protected $fillable = [
        'user_id',
        'admin_role',
        'permissions_json',
        'assigned_by',
    ];

    protected $casts = [
        'permissions_json' => 'array',
    ];

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class, 'user_id');
    }

    public function hasPermission(string $permission): bool
    {
        if ($this->admin_role === 'SUPER_ADMIN') {
            return true;
        }
        $perms = $this->permissions_json ?? [];
        return in_array($permission, $perms, true) || in_array('*', $perms, true);
    }
}
