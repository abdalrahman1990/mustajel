<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class AccountAuthorization extends Model
{
    protected $table = 'account_authorizations';
    protected $primaryKey = 'user_id';
    public $incrementing = false;
    public const CREATED_AT = null;

    protected $fillable = [
        'user_id',
        'account_type',
        'can_book_orders',
        'can_accept_jobs',
        'provider_approval_status',
        'authorized_by_admin_id',
        'authorization_notes',
        'authorized_at',
    ];

    protected $casts = [
        'can_book_orders' => 'boolean',
        'can_accept_jobs' => 'boolean',
        'authorized_at' => 'datetime',
    ];
}
