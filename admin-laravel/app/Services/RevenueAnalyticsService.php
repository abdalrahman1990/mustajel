<?php

namespace App\Services;

use App\Models\Order;
use Carbon\Carbon;
use Illuminate\Support\Facades\DB;

class RevenueAnalyticsService
{
    /**
     * Aggregate daily revenue and service request analytics from the orders table.
     *
     * @param  int  $days  Supported window: 7, 14, 30, or 90 days.
     * @return array<string, mixed>
     */
    public function build(int $days = 30): array
    {
        $windowDays = in_array($days, [7, 14, 30, 90], true) ? $days : 30;
        $endDate = Carbon::now('UTC')->endOfDay();
        $startDate = Carbon::now('UTC')->subDays($windowDays - 1)->startOfDay();

        $dailyRows = Order::query()
            ->select([
                DB::raw('DATE(created_at) as bucket_date'),
                DB::raw('COUNT(*) as total_requests'),
                DB::raw("SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) as completed_requests"),
                DB::raw("SUM(CASE WHEN status IN ('NEW','ACCEPTED','ON_THE_WAY','INSPECTING','AWAITING_PRICE_APPROVAL','IN_PROGRESS') THEN 1 ELSE 0 END) as active_requests"),
                DB::raw("SUM(CASE WHEN status IN ('CANCELLED','DISPUTED') THEN 1 ELSE 0 END) as disputed_or_cancelled"),
                DB::raw("SUM(CASE WHEN status = 'COMPLETED' THEN COALESCE(approved_final_total, 0) ELSE 0 END) as gmv_sar"),
                DB::raw("SUM(CASE WHEN status = 'COMPLETED' THEN COALESCE(platform_fee, 0) ELSE 0 END) as platform_fee_sar"),
                DB::raw("SUM(CASE WHEN status = 'COMPLETED' THEN COALESCE(provider_net, 0) ELSE 0 END) as provider_net_sar"),
            ])
            ->whereBetween('created_at', [$startDate, $endDate])
            ->groupBy(DB::raw('DATE(created_at)'))
            ->orderBy('bucket_date')
            ->get()
            ->keyBy('bucket_date');

        $series = [];
        $totalGmv = 0.0;
        $totalPlatformFee = 0.0;
        $totalProviderNet = 0.0;
        $totalRequests = 0;
        $totalCompleted = 0;
        $totalActive = 0;

        $cursor = $startDate->copy();
        while ($cursor->lte($endDate)) {
            $dateKey = $cursor->toDateString();
            $row = $dailyRows->get($dateKey);

            $reqCount = $row ? (int) $row->total_requests : 0;
            $completedCount = $row ? (int) $row->completed_requests : 0;
            $activeCount = $row ? (int) $row->active_requests : 0;
            $issueCount = $row ? (int) $row->disputed_or_cancelled : 0;
            $gmv = $row ? round((float) $row->gmv_sar, 2) : 0.0;
            $fee = $row ? round((float) $row->platform_fee_sar, 2) : 0.0;
            $net = $row ? round((float) $row->provider_net_sar, 2) : 0.0;

            $totalRequests += $reqCount;
            $totalCompleted += $completedCount;
            $totalActive += $activeCount;
            $totalGmv += $gmv;
            $totalPlatformFee += $fee;
            $totalProviderNet += $net;

            $series[] = [
                'date' => $dateKey,
                'label' => $cursor->format('M d'),
                'total_requests' => $reqCount,
                'completed_requests' => $completedCount,
                'active_requests' => $activeCount,
                'disputed_or_cancelled' => $issueCount,
                'gmv_sar' => $gmv,
                'platform_fee_sar' => $fee,
                'provider_net_sar' => $net,
            ];

            $cursor->addDay();
        }

        $byService = Order::query()
            ->join('services', 'services.id', '=', 'orders.service_id')
            ->select([
                'services.slug',
                'services.name_ar',
                'services.name_en',
                DB::raw('COUNT(orders.id) as requests_count'),
                DB::raw("SUM(CASE WHEN orders.status = 'COMPLETED' THEN COALESCE(orders.approved_final_total, 0) ELSE 0 END) as gmv_sar"),
                DB::raw("SUM(CASE WHEN orders.status = 'COMPLETED' THEN COALESCE(orders.platform_fee, 0) ELSE 0 END) as platform_fee_sar"),
            ])
            ->whereBetween('orders.created_at', [$startDate, $endDate])
            ->groupBy('services.slug', 'services.name_ar', 'services.name_en')
            ->orderByDesc('gmv_sar')
            ->orderByDesc('requests_count')
            ->limit(8)
            ->get()
            ->map(fn ($r) => [
                'slug' => (string) $r->slug,
                'name_ar' => (string) $r->name_ar,
                'name_en' => (string) $r->name_en,
                'requests_count' => (int) $r->requests_count,
                'gmv_sar' => round((float) $r->gmv_sar, 2),
                'platform_fee_sar' => round((float) $r->platform_fee_sar, 2),
            ])
            ->values()
            ->all();

        $completionRate = $totalRequests > 0
            ? round(($totalCompleted / $totalRequests) * 100, 1)
            : 0.0;
        $avgOrderValue = $totalCompleted > 0
            ? round($totalGmv / $totalCompleted, 2)
            : 0.0;

        return [
            'days' => $windowDays,
            'start_date' => $startDate->toDateString(),
            'end_date' => $endDate->toDateString(),
            'generated_at' => Carbon::now('UTC')->toIso8601String(),
            'summary' => [
                'total_gmv_sar' => round($totalGmv, 2),
                'total_platform_fee_sar' => round($totalPlatformFee, 2),
                'total_provider_net_sar' => round($totalProviderNet, 2),
                'total_requests' => $totalRequests,
                'completed_requests' => $totalCompleted,
                'active_requests' => $totalActive,
                'completion_rate_pct' => $completionRate,
                'avg_order_value_sar' => $avgOrderValue,
            ],
            'series' => $series,
            'by_service' => $byService,
        ];
    }
}
