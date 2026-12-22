<?php

namespace App\Services;

use App\Models\AuditLog;

class AuditTrailService
{
    public function record(
        int $actorUserId,
        string $actorRole,
        string $action,
        string $entityType,
        string $entityId,
        ?array $before,
        ?array $after,
        ?string $ipAddress = null,
    ): AuditLog {
        return AuditLog::create([
            'actor_user_id' => $actorUserId,
            'actor_role' => $actorRole,
            'action' => $action,
            'entity_type' => $entityType,
            'entity_id' => $entityId,
            'before_json' => $before,
            'after_json' => $after,
            'ip_address' => $ipAddress,
        ]);
    }
}
