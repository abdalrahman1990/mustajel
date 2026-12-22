import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { patchServiceBySlug } from "@/lib/repository";

export async function PATCH(
  req: NextRequest,
  context: { params: Promise<{ slug: string }> },
) {
  const auth = await requireAdminSession("services:write");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }
  const { slug } = await context.params;
  const body = await req.json();
  const updated = await patchServiceBySlug(auth.user, slug, {
    isActive: typeof body?.isActive === "boolean" ? body.isActive : undefined,
    baseInspectionFee:
      typeof body?.baseInspectionFee === "number" ? Math.max(0, body.baseInspectionFee) : undefined,
    perKmRate: typeof body?.perKmRate === "number" ? Math.max(0, body.perKmRate) : undefined,
    commissionPct:
      typeof body?.commissionPct === "number"
        ? Math.min(50, Math.max(0, body.commissionPct))
        : undefined,
    defaultEtaMins:
      typeof body?.defaultEtaMins === "number" ? Math.max(5, body.defaultEtaMins) : undefined,
  });
  if (!updated) {
    return NextResponse.json({ error: "Service not found" }, { status: 404 });
  }
  return NextResponse.json({ service: updated });
}
