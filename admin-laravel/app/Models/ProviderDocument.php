<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class ProviderDocument extends Model
{
    protected $table = 'provider_documents';
    public $timestamps = false;

    protected $fillable = [
        'provider_id',
        'doc_type',
        'file_url',
        'verification_status',
        'rejection_note',
    ];

    protected $casts = [
        'uploaded_at' => 'datetime',
    ];

    public function provider(): BelongsTo
    {
        return $this->belongsTo(Provider::class, 'provider_id');
    }
}
