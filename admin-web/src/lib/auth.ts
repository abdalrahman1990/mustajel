import crypto from "crypto";
import { cookies } from "next/headers";
import type { AdminRbacRole, AdminSessionUser } from "./types";
import { RBAC_PERMISSIONS } from "./i18n";

const COOKIE_NAME = "mostajel_admin_session";
const SESSION_TTL_MS = 12 * 60 * 60 * 1000;

function getSecret(): string {
  return (
    process.env.ADMIN_SESSION_SECRET?.trim() ||
    "mostajel-local-dev-signing-secret-blue-byte"
  );
}

export function getExpectedPasscode(): string {
  return process.env.ADMIN_PORTAL_PASSCODE?.trim() || "mostajel2026";
}

function signPayload(payloadB64: string): string {
  return crypto
    .createHmac("sha256", getSecret())
    .update(payloadB64)
    .digest("base64url");
}

export function createSessionToken(user: AdminSessionUser): string {
  const payload = JSON.stringify({
    ...user,
    exp: Date.now() + SESSION_TTL_MS,
  });
  const payloadB64 = Buffer.from(payload, "utf8").toString("base64url");
  const sig = signPayload(payloadB64);
  return `${payloadB64}.${sig}`;
}

export function verifySessionToken(token: string | undefined): AdminSessionUser | null {
  if (!token || !token.includes(".")) return null;
  const [payloadB64, sig] = token.split(".", 2);
  if (!payloadB64 || !sig) return null;
  const expected = signPayload(payloadB64);
  const sigBuf = Buffer.from(sig);
  const expBuf = Buffer.from(expected);
  if (sigBuf.length !== expBuf.length || !crypto.timingSafeEqual(sigBuf, expBuf)) {
    return null;
  }
  try {
    const parsed = JSON.parse(Buffer.from(payloadB64, "base64url").toString("utf8"));
    if (!parsed || typeof parsed.exp !== "number" || parsed.exp < Date.now()) {
      return null;
    }
    const role = parsed.rbacRole as AdminRbacRole;
    if (!RBAC_PERMISSIONS[role]) return null;
    return {
      userId: String(parsed.userId),
      fullName: String(parsed.fullName),
      email: String(parsed.email),
      rbacRole: role,
      permissions: RBAC_PERMISSIONS[role].perms,
    };
  } catch {
    return null;
  }
}

export async function getAdminSession(): Promise<AdminSessionUser | null> {
  const cookieStore = await cookies();
  const token = cookieStore.get(COOKIE_NAME)?.value;
  return verifySessionToken(token);
}

export async function setAdminSessionCookie(user: AdminSessionUser, isHttps = false): Promise<void> {
  const cookieStore = await cookies();
  const token = createSessionToken(user);
  cookieStore.set(COOKIE_NAME, token, {
    httpOnly: true,
    sameSite: "lax",
    secure: isHttps || process.env.FORCE_SECURE_COOKIE === "true",
    path: "/",
    maxAge: Math.floor(SESSION_TTL_MS / 1000),
  });
}

export async function clearAdminSessionCookie(): Promise<void> {
  const cookieStore = await cookies();
  cookieStore.delete(COOKIE_NAME);
}

export async function requireAdminSession(
  requiredPermission?: string,
): Promise<{ user: AdminSessionUser } | { error: string; status: number }> {
  const user = await getAdminSession();
  if (!user) {
    return { error: "Unauthorized: Please sign in as Admin", status: 401 };
  }
  if (requiredPermission && !user.permissions.includes(requiredPermission)) {
    return {
      error: `Forbidden: Role ${user.rbacRole} lacks permission ${requiredPermission}`,
      status: 403,
    };
  }
  return { user };
}
