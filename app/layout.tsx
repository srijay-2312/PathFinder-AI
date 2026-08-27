import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  metadataBase: new URL("https://pathfinder-ai.bhageera-sj.chatgpt.site"),
  title: "PathFinder AI",
  description: "A goal-aware learning journey that verifies mastery and unlocks one meaningful skill at a time.",
  openGraph: {
    title: "PathFinder AI",
    description: "One meaningful skill at a time.",
    type: "website",
    images: ["/og.png"],
  },
  twitter: {
    card: "summary_large_image",
    title: "PathFinder AI",
    description: "One meaningful skill at a time.",
    images: ["/og.png"],
  },
  icons: { icon: "/favicon.svg", shortcut: "/favicon.svg" },
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="en"><body>{children}</body></html>;
}
