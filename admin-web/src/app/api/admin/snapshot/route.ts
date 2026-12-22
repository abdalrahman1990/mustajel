import { NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { getAdminSnapshot } from "@/lib/repository";

export async function GET() {
  const auth = await requireAdminSession();
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const snapshot = await getAdminSnapshot();
  return NextResponse.json({ user: auth.user, snapshot });
}
