import { NextRequest, NextResponse } from "next/server";
import { getExpectedPasscode, setAdminSessionCookie } from "@/lib/auth";
import { RBAC_PERMISSIONS } from "@/lib/i18n";
import type { AdminRbacRole, AdminSessionUser } from "@/lib/types";

export async function POST(req: NextRequest) {
  try {
    const body = await req.json();
    const role = String(body?.role || "SUPER_ADMIN") as AdminRbacRole;
    const passcode = String(body?.passcode || "").trim();
    const email = String(body?.email || "admin@mostajel.sa").trim();

    if (!RBAC_PERMISSIONS[role]) {
      return NextResponse.json({ error: "Invalid RBAC role" }, { status: 400 });
    }
    if (passcode !== getExpectedPasscode()) {
      return NextResponse.json({ error: "Invalid admin passcode" }, { status: 401 });
    }

    const user: AdminSessionUser = {
      userId: `adm_${role.toLowerCase()}`,
      fullName: RBAC_PERMISSIONS[role].labelEn,
      email,
      rbacRole: role,
      permissions: RBAC_PERMISSIONS[role].perms,
    };

    const isHttps =
      req.nextUrl.protocol === "https:" ||
      req.headers.get("x-forwarded-proto") === "https";
    await setAdminSessionCookie(user, isHttps);
    return NextResponse.json({ user });
  } catch {
    return NextResponse.json({ error: "Invalid request payload" }, { status: 400 });
  }
}
