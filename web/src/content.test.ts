import { readdirSync, readFileSync, statSync } from "node:fs";
import { join } from "node:path";
import { describe, expect, it } from "vitest";
import { render } from "./entry-server";
import { parse } from "./lib/markdown";
import { docRoutes, routes } from "./routes";
import { site } from "./site";

describe("legal and help documents", () => {
  for (const r of docRoutes) {
    const doc = parse(r.source);

    it(`${r.path} has a title`, () => {
      expect(doc.title.length).toBeGreaterThan(0);
    });

    if (r.section === "Legal") {
      it(`${r.path} has an effective date`, () => {
        expect(doc.effective).toMatch(/^\d{1,2} [A-Z][a-z]+ \d{4}$/);
      });

      it(`${r.path} names the contact email from site.ts`, () => {
        expect(r.source).toContain(site.email);
      });
    }
  }

  it("the privacy policy names the publisher and the package", () => {
    const privacy = docRoutes.find((r) => r.path === "/privacy")!.source;
    expect(privacy).toContain(site.publisher);
    expect(privacy).toContain(site.packageName);
  });

  it("the terms name the publisher and the governing law", () => {
    const terms = docRoutes.find((r) => r.path === "/terms")!.source;
    expect(terms).toContain(site.publisher);
    expect(terms).toContain(site.governingLaw);
  });
});

describe("pre-rendered pages", () => {
  for (const r of routes) {
    it(`${r.path} renders with its title and description`, () => {
      const out = render(r.path);
      expect(out.head).toContain(`<title>`);
      expect(out.head).toContain(r.description.slice(0, 40));
      expect(out.html).toContain("<main");
      if (r.kind === "notfound") expect(out.head).toContain("noindex");
      else expect(out.head).toContain(`<link rel="canonical" href="${site.url}`);
    });
  }

  it("every internal link points to a page that exists", () => {
    const known = new Set(routes.map((r) => r.path));
    for (const r of routes) {
      const html = render(r.path).html;
      for (const m of html.matchAll(/href="(\/[^"#]*)/g)) {
        // Files such as images are assets, not pages.
        if (/\.[a-z0-9]+$/.test(m[1])) continue;
        const path = m[1].replace(/\/$/, "") || "/";
        expect(known.has(path), `${r.path} links to ${m[1]}`).toBe(true);
      }
    }
  });
});

describe("writing style", () => {
  const files: string[] = [];
  const walk = (dir: string) => {
    for (const name of readdirSync(dir)) {
      const p = join(dir, name);
      if (statSync(p).isDirectory()) walk(p);
      else if (/\.(tsx?|md|css)$/.test(name) && !name.endsWith(".test.ts")) files.push(p);
    }
  };
  walk(join(__dirname));
  walk(join(__dirname, "..", "content"));

  it("uses no em dashes, en dashes or arrows", () => {
    for (const f of files) {
      expect(readFileSync(f, "utf8"), f).not.toMatch(new RegExp("[\u2013\u2014\u2192]"));
    }
  });
});
