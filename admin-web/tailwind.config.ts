import type { Config } from "tailwindcss";

const config: Config = {
  darkMode: "class",
  content: [
    "./src/pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/components/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        emeraldBrand: {
          DEFAULT: "#0B6E4F",
          dark: "#084C37",
          vibrant: "#10B981",
          soft: "#E6F7F1",
        },
        tealBrand: {
          DEFAULT: "#0D9488",
          light: "#14B8A6",
          dark: "#0F766E",
          soft: "#E0F7F4",
        },
        sapphireBrand: {
          DEFAULT: "#0284C7",
          light: "#38BDF8",
          soft: "#E6F3FC",
        },
        indigoBrand: {
          DEFAULT: "#4F46E5",
          soft: "#EEF2FF",
        },
        slateBrand: {
          DEFAULT: "#0F2936",
          end: "#164356",
        },
      },
      fontFamily: {
        arabic: ["var(--font-cairo)", "var(--font-tajawal)", "sans-serif"],
        sans: ["var(--font-jakarta)", "var(--font-cairo)", "sans-serif"],
      },
    },
  },
  plugins: [],
};

export default config;
