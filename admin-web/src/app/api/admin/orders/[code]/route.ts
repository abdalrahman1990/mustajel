import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { updateOrderStatus } from "@/lib/repository";
import type { OrderStatus } from "@/lib/types";

const ALLOWED_STATUSES: OrderStatus[] = [
  "NEW",
  "ACCEPTED",
  "ON_THE_WAY",
  "INSPECTING",
  "AWAITING_PRICE_APPROVAL",
  "IN_PROGRESS",
  "COMPLETED",
  "CANCELLED",
  "DISPUTED",
];

export async function PATCH(
  req: NextRequest,
  context: { params: Promise<{ code: string }> },
) {
  const auth = await requireAdminSession("orders:write");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const { code } = await context.params;
  const body = await req.json();
  const status = String(body?.status || "").toUpperCase() as OrderStatus;
  if (!ALLOWED_STATUSES.includes(status)) {
    return NextResponse.json({ error: "Invalid order status" }, { status: 400 });
  }
  const updated = await updateOrderStatus(auth.user, code, status);
  if (!updated) {
    return NextResponse.json({ error: "Order not found" }, { status: 404 });
  }
  return NextResponse.json({ order: updated });
}
