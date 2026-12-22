import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { resolveDispute } from "@/lib/repository";

export async function POST(
  req: NextRequest,
  context: { params: Promise<{ id: string }> },
) {
  const auth = await requireAdminSession("disputes:resolve");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const { id } = await context.params;
  const body = await req.json();
  const refundAmountSar = Math.max(0, Number(body?.refundAmountSar ?? 0));
  const resolutionNote = String(body?.resolutionNote || "").trim();
  if (!resolutionNote) {
    return NextResponse.json({ error: "Resolution note is required" }, { status: 400 });
  }
  const updated = await resolveDispute(auth.user, id, refundAmountSar, resolutionNote);
  if (!updated) {
    return NextResponse.json({ error: "Dispute not found" }, { status: 404 });
  }
  return NextResponse.json({ dispute: updated });
}
