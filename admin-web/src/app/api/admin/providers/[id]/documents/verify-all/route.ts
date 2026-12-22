import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { verifyAllProviderDocuments } from "@/lib/repository";

export async function POST(
  _req: NextRequest,
  context: { params: Promise<{ id: string }> },
) {
  const auth = await requireAdminSession("providers:decide");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }

  const { id } = await context.params;
  const verifiedCount = await verifyAllProviderDocuments(auth.user, id);

  return NextResponse.json({ ok: true, verifiedCount });
}
