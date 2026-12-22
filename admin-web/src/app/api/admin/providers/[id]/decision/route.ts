import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { decideProvider } from "@/lib/repository";

export async function POST(
  req: NextRequest,
  context: { params: Promise<{ id: string }> },
) {
  const auth = await requireAdminSession("providers:decide");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }

  const { id } = await context.params;
  const body = await req.json();
  const decision = String(body?.decision || "").toUpperCase();
  const notes = String(body?.notes || "").trim();

  if (!["APPROVE", "REJECT", "NEEDS_INFO", "SUSPEND"].includes(decision)) {
    return NextResponse.json({ error: "Invalid decision value" }, { status: 400 });
  }

  const updated = await decideProvider(
    auth.user,
    id,
    decision as "APPROVE" | "REJECT" | "NEEDS_INFO" | "SUSPEND",
    notes,
  );
  if (!updated) {
    return NextResponse.json({ error: "Provider not found" }, { status: 404 });
  }
  return NextResponse.json({ provider: updated });
}
