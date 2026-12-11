// Writes one static HTML file for each route, so every page works without
// JavaScript and search engines and Play reviewers see the full text.
import { mkdir, readFile, rm, writeFile } from "node:fs/promises";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const dist = join(root, "dist");
const template = await readFile(join(dist, "index.html"), "utf8");
const { render, routes } = await import(pathToFileURL(join(root, "dist-ssr", "entry-server.js")).href);

const urls = [];
for (const route of routes) {
  const { head, html, path } = render(route.path);
  const page = template
    .replace("<!--app-head-->", head)
    .replace("<!--app-path-->", path)
    .replace("<!--app-html-->", html);
  let file;
  if (path === "/") file = join(dist, "index.html");
  else if (path === "/404") file = join(dist, "404.html");
  else file = join(dist, path.slice(1), "index.html");
  await mkdir(dirname(file), { recursive: true });
  await writeFile(file, page);
  if (path !== "/404") urls.push(path);
  console.log(`prerendered ${path}`);
}

const site = "https://lanwake.skiddph.com";
const sitemap =
  `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n` +
  urls.map((u) => `  <url><loc>${site}${u}</loc></url>`).join("\n") +
  `\n</urlset>\n`;
await writeFile(join(dist, "sitemap.xml"), sitemap);
await rm(join(root, "dist-ssr"), { recursive: true, force: true });
