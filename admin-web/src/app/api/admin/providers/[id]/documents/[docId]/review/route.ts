import { NextRequest, NextResponse } from "next/server";
import { requireAdminSession } from "@/lib/auth";
import { reviewProviderDocument } from "@/lib/repository";
import type { DocumentVerificationStatus } from "@/lib/types";

export async function POST(
  req: NextRequest,
  context: { params: Promise<{ id: string; docId: string }> },
) {
  const auth = await requireAdminSession("providers:decide");
  if ("error" in auth) {
    return NextResponse.json({ error: auth.error }, { status: auth.status });
  }

  const { id, docId } = await context.params;
  const body = await req.json();
  const verificationStatus = String(body?.verificationStatus || "").toUpperCase();
  const rejectionNote = String(body?.rejectionNote || "").trim().slice(0, 255);

  if (!["PENDING", "VERIFIED", "REJECTED"].includes(verificationStatus)) {
    return NextResponse.json(
      { error: "Invalid verificationStatus value" },
      { status: 400 },
    );
  }

  if (verificationStatus === "REJECTED" && !rejectionNote) {
    return NextResponse.json(
      { error: "Rejection note is required when rejecting a document" },
      { status: 400 },
    );
  }

  const updated = await reviewProviderDocument(
    auth.user,
    id,
    docId,
    verificationStatus as DocumentVerificationStatus,
    rejectionNote,
  );

  if (!updated) {
    return NextResponse.json({ error: "Document not found" }, { status: 404 });
  }

  return NextResponse.json({ document: updated });
}
