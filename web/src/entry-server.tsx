import { renderToString } from "react-dom/server";
import { App } from "./App";
import { findRoute, routes } from "./routes";
import { site } from "./site";

export { routes };

const esc = (s: string) => s.replace(/&/g, "&amp;").replace(/"/g, "&quot;").replace(/</g, "&lt;");

export function render(path: string) {
  const route = findRoute(path);
  const title = route.kind === "home" ? route.title : `${route.title} · LAN Wake`;
  const canonical = route.kind === "notfound" ? null : `${site.url}${route.path === "/" ? "/" : route.path}`;
  const head = [
    `<title>${esc(title)}</title>`,
    `<meta name="description" content="${esc(route.description)}">`,
    canonical ? `<link rel="canonical" href="${canonical}">` : `<meta name="robots" content="noindex">`,
    `<meta property="og:type" content="website">`,
    `<meta property="og:site_name" content="LAN Wake">`,
    `<meta property="og:title" content="${esc(title)}">`,
    `<meta property="og:description" content="${esc(route.description)}">`,
    canonical ? `<meta property="og:url" content="${canonical}">` : "",
    `<meta property="og:image" content="${site.url}/img/og.png">`,
    `<meta name="twitter:card" content="summary_large_image">`,
    route.kind === "home"
      ? `<script type="application/ld+json">${JSON.stringify({
          "@context": "https://schema.org",
          "@type": "SoftwareApplication",
          name: site.name,
          operatingSystem: "Android",
          applicationCategory: "UtilitiesApplication",
          offers: { "@type": "Offer", price: "0", priceCurrency: "USD" },
          url: site.url,
          downloadUrl: site.playUrl,
          publisher: { "@type": "Organization", name: site.publisher },
        })}</script>`
      : "",
  ].filter(Boolean).join("\n    ");
  return { head, html: renderToString(<App path={route.path} />), path: route.path };
}
