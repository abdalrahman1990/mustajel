import type { Metadata } from "next";
import { Cairo, Plus_Jakarta_Sans } from "next/font/google";
import "./globals.css";

const cairo = Cairo({
  subsets: ["arabic", "latin"],
  weight: ["400", "500", "600", "700", "800"],
  variable: "--font-cairo",
});

const jakarta = Plus_Jakarta_Sans({
  subsets: ["latin"],
  weight: ["400", "500", "600", "700", "800"],
  variable: "--font-jakarta",
});

export const metadata: Metadata = {
  title: "مستعجل (Mosta'jel) — Admin Control Center | Blue Byte Company",
  description:
    "Next.js & MySQL 8.0 Admin Control Center for Mosta'jel on-demand home maintenance & car towing platform by Blue Byte Company (شركة بلو بايت).",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="ar" dir="rtl" suppressHydrationWarning>
      <body className={`${cairo.variable} ${jakarta.variable} font-arabic antialiased`}>
        {children}
      </body>
    </html>
  );
}
