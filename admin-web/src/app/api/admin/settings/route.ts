import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { getAdminSnapshot, updatePlatformSettings } from "@/lib/repository";

export async function GET() {
  const auth = await requireAdminSession();
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const snap = await getAdminSnapshot();
  return NextResponse.json({ settings: snap.settings });
}

export async function PATCH(req: NextRequest) {
  const auth = await requireAdminSession("settings:write");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const body = await req.json();
  const settings = await updatePlatformSettings(auth.user, {
    defaultCommissionPct: Math.min(50, Math.max(0, Number(body?.defaultCommissionPct ?? 15))),
    slaLateCreditPct: Math.min(50, Math.max(0, Number(body?.slaLateCreditPct ?? 10))),
    dispatchWaveSeconds: Math.min(300, Math.max(15, Number(body?.dispatchWaveSeconds ?? 60))),
    vatPct: Math.min(30, Math.max(0, Number(body?.vatPct ?? 15))),
  });
  return NextResponse.json({ settings });
}
