import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { toggleAccountAuthorization } from "@/lib/repository";

export async function PATCH(
  req: NextRequest,
  context: { params: Promise<{ id: string }> },
) {
  const auth = await requireAdminSession("accounts:auth");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const { id } = await context.params;
  const body = await req.json();
  const updated = await toggleAccountAuthorization(auth.user, id, {
    canBookOrders: typeof body?.canBookOrders === "boolean" ? body.canBookOrders : undefined,
    canAcceptJobs: typeof body?.canAcceptJobs === "boolean" ? body.canAcceptJobs : undefined,
    isActive: typeof body?.isActive === "boolean" ? body.isActive : undefined,
    notes: typeof body?.notes === "string" ? body.notes : undefined,
  });
  if (!updated) {
    return NextResponse.json({ error: "Account not found" }, { status: 404 });
  }
  return NextResponse.json({ account: updated });
}
