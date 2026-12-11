import type { ReactNode } from "react";

// A small Markdown renderer for the legal and help pages. It supports only the
// syntax that those files use, so the site needs no Markdown dependency.

export type Block =
  | { type: "h2" | "h3"; text: string; id: string }
  | { type: "p"; text: string }
  | { type: "ul" | "ol"; items: string[] }
  | { type: "table"; head: string[]; rows: string[][] }
  | { type: "note"; text: string }
  | { type: "code"; text: string };

export interface Doc {
  title: string;
  effective?: string;
  blocks: Block[];
}

export function slug(text: string): string {
  return text
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-|-$/g, "");
}

const cells = (line: string) =>
  line.trim().replace(/^\||\|$/g, "").split("|").map((c) => c.trim());

export function parse(source: string): Doc {
  const lines = source.replace(/\r\n/g, "\n").split("\n");
  const doc: Doc = { title: "", blocks: [] };
  let i = 0;
  while (i < lines.length) {
    const line = lines[i];
    if (!line.trim()) { i++; continue; }

    if (line.startsWith("```")) {
      const body: string[] = [];
      i++;
      while (i < lines.length && !lines[i].startsWith("```")) body.push(lines[i++]);
      i++;
      doc.blocks.push({ type: "code", text: body.join("\n") });
      continue;
    }
    const h = /^(#{1,3}) (.+)$/.exec(line);
    if (h) {
      const text = h[2].trim();
      if (h[1] === "#") doc.title = text;
      else doc.blocks.push({ type: h[1] === "##" ? "h2" : "h3", text, id: slug(text) });
      i++;
      continue;
    }
    const eff = /^Effective date: (.+)$/.exec(line);
    if (eff) { doc.effective = eff[1].trim(); i++; continue; }

    if (line.startsWith("|")) {
      const head = cells(line);
      i += 2; // the header row and the separator row
      const rows: string[][] = [];
      while (i < lines.length && lines[i].startsWith("|")) rows.push(cells(lines[i++]));
      doc.blocks.push({ type: "table", head, rows });
      continue;
    }
    if (line.startsWith("> ")) {
      const body: string[] = [];
      while (i < lines.length && lines[i].startsWith(">")) body.push(lines[i++].replace(/^> ?/, ""));
      doc.blocks.push({ type: "note", text: body.join(" ") });
      continue;
    }
    const list = /^(- |\d+\. )/.exec(line);
    if (list) {
      const ordered = list[1] !== "- ";
      const items: string[] = [];
      while (i < lines.length && /^(- |\d+\. )/.test(lines[i])) {
        items.push(lines[i++].replace(/^(- |\d+\. )/, ""));
      }
      doc.blocks.push({ type: ordered ? "ol" : "ul", items });
      continue;
    }
    const para: string[] = [];
    while (i < lines.length && lines[i].trim() && !/^(#|\||> |- |\d+\. |```)/.test(lines[i])) {
      para.push(lines[i++].trim());
    }
    doc.blocks.push({ type: "p", text: para.join(" ") });
  }
  return doc;
}

export type LinkMap = (href: string) => string;

// Inline syntax: **bold**, *italic*, `code`, [text](href), and bare https
// URLs and email addresses, which become links.
export function inline(text: string, link: LinkMap = (h) => h): ReactNode[] {
  const out: ReactNode[] = [];
  const re = /(\*\*[^*]+\*\*|\*[^*]+\*|`[^`]+`|\[[^\]]+\]\([^)]+\)|https:\/\/[^\s)]+[^\s).,]|[\w.+-]+@[\w-]+\.[\w.]+[a-z])/g;
  let last = 0;
  let m: RegExpExecArray | null;
  let k = 0;
  while ((m = re.exec(text))) {
    if (m.index > last) out.push(text.slice(last, m.index));
    const t = m[0];
    if (t.startsWith("**")) out.push(<strong key={k++}>{t.slice(2, -2)}</strong>);
    else if (t.startsWith("`")) out.push(<code key={k++}>{t.slice(1, -1)}</code>);
    else if (t.startsWith("[")) {
      const lm = /^\[([^\]]+)\]\(([^)]+)\)$/.exec(t)!;
      const href = link(lm[2]);
      const external = /^https?:/.test(href);
      out.push(
        <a key={k++} href={href} {...(external ? { rel: "noopener noreferrer" } : {})}>
          {lm[1]}
        </a>,
      );
    } else if (t.startsWith("https://")) {
      const href = link(t);
      const external = /^https?:/.test(href);
      out.push(
        <a key={k++} href={href} {...(external ? { rel: "noopener noreferrer" } : {})}>
          {t.replace(/^https:\/\//, "")}
        </a>,
      );
    } else if (t.includes("@")) {
      out.push(<a key={k++} href={`mailto:${t}`}>{t}</a>);
    } else out.push(<em key={k++}>{t.slice(1, -1)}</em>);
    last = m.index + t.length;
  }
  if (last < text.length) out.push(text.slice(last));
  return out;
}
