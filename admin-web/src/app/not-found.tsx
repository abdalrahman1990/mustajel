import Link from "next/link";

export default function NotFound() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center p-6 text-center">
      <div className="clay-card max-w-md rounded-3xl p-8">
        <h2 className="text-2xl font-extrabold text-[#0B6E4F]">404 — Page Not Found</h2>
        <p className="mt-2 text-sm text-slate-500">
          The requested admin dashboard route could not be found.
        </p>
        <Link
          href="/"
          className="mt-5 inline-block rounded-2xl bg-[#0D9488] px-5 py-2.5 text-xs font-bold text-white shadow"
        >
          Back to Admin Control Center
        </Link>
      </div>
    </div>
  );
}
