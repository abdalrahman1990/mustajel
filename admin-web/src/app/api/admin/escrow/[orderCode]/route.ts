import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { settleEscrowHold } from "@/lib/repository";

export async function POST(
  req: NextRequest,
  context: { params: Promise<{ orderCode: string }> },
) {
  const auth = await requireAdminSession("disputes:resolve");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const { orderCode } = await context.params;
  const cleanCode = String(orderCode || "").trim();
  if (!/^[A-Za-z0-9_-]{3,32}$/.test(cleanCode)) {
    return NextResponse.json({ error: "Invalid order code" }, { status: 400 });
  }
  const body = await req.json();
  const action = String(body?.action || "").toUpperCase();
  if (action !== "RELEASE" && action !== "REFUND") {
    return NextResponse.json({ error: "Action must be RELEASE or REFUND" }, { status: 400 });
  }

  const updated = await settleEscrowHold(auth.user, cleanCode, action);
  if (!updated) {
    return NextResponse.json({ error: "Escrow hold not found or already settled" }, { status: 404 });
  }
  return NextResponse.json({ escrowHold: updated });
}
