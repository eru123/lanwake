import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  // The legal pages import Markdown files from the repository root, so the
  // dev server must be allowed to read one level up.
  server: { fs: { allow: [".."] } },
  // Inlined assets become data: URLs, which the content security policy blocks.
  build: { outDir: "dist", emptyOutDir: true, assetsInlineLimit: 0 },
  test: { environment: "node" },
});
