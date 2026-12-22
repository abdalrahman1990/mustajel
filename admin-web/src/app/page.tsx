import { getAdminSession } from "@/lib/auth";
import { getAdminSnapshot } from "@/lib/repository";
import AdminDashboardClient from "@/components/AdminDashboardClient";

export const dynamic = "force-dynamic";

export default async function AdminHomePage() {
  const sessionUser = await getAdminSession();
  const initialSnapshot = sessionUser ? await getAdminSnapshot() : null;

  return (
    <AdminDashboardClient
      initialUser={sessionUser}
      initialSnapshot={initialSnapshot}
    />
  );
}
