<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasOne;

class User extends Model
{
    protected $table = 'users';

    protected $fillable = [
        'phone_e164',
        'full_name',
        'email',
        'role',
        'preferred_lang',
        'city',
        'is_active',
    ];

    protected $casts = [
        'is_active' => 'boolean',
    ];

    public function adminRole(): HasOne
    {
        return $this->hasOne(AdminRole::class, 'user_id');
    }

    public function provider(): HasOne
    {
        return $this->hasOne(Provider::class, 'user_id');
    }

    public function authorization(): HasOne
    {
        return $this->hasOne(AccountAuthorization::class, 'user_id');
    }
}
