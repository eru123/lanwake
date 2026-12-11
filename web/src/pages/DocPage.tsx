import type { ReactNode } from "react";
import { inline, parse, type Block } from "../lib/markdown";
import { docRoutes, mapRepoLink, type DocRoute } from "../routes";

function titleNode(title: string): ReactNode {
  const words = title.split(" ");
  const last = words.pop();
  return <>{words.join(" ")} <i>{last}.</i></>;
}

function renderBlock(b: Block, key: number): ReactNode {
  const t = (s: string) => inline(s, mapRepoLink);
  switch (b.type) {
    case "h2": return <h2 key={key} id={b.id}>{b.text}</h2>;
    case "h3": return <h3 key={key} id={b.id}>{b.text}</h3>;
    case "p": return <p key={key}>{t(b.text)}</p>;
    case "ul": return <ul key={key}>{b.items.map((x, i) => <li key={i}>{t(x)}</li>)}</ul>;
    case "ol": return <ol key={key}>{b.items.map((x, i) => <li key={i}>{t(x)}</li>)}</ol>;
    case "note": return <aside key={key} className="note"><b>Note</b>{t(b.text)}</aside>;
    case "code": return <pre key={key}><code>{b.text}</code></pre>;
    case "table":
      return (
        <div key={key} className="tbl">
          <table>
            <thead><tr>{b.head.map((h, i) => <th key={i} scope="col">{t(h)}</th>)}</tr></thead>
            <tbody>{b.rows.map((r, i) => <tr key={i}>{r.map((c, j) => <td key={j}>{t(c)}</td>)}</tr>)}</tbody>
          </table>
        </div>
      );
  }
}

export function DocPage({ route }: { route: DocRoute }) {
  const doc = parse(route.source);
  let blocks = doc.blocks;

  // The "Summary" section becomes the short-version box at the top.
  let summary: Block[] = [];
  const at = blocks.findIndex((b) => b.type === "h2" && b.text === "Summary");
  if (at !== -1) {
    const next = blocks.findIndex((b, i) => i > at && b.type === "h2");
    const end = next === -1 ? blocks.length : next;
    summary = blocks.slice(at + 1, end);
    blocks = [...blocks.slice(0, at), ...blocks.slice(end)];
  }
  type Heading = { type: "h2" | "h3"; text: string; id: string };
  const toc = blocks.filter((b): b is Heading => b.type === "h2");
  const others = docRoutes.filter((r) => r.path !== route.path);

  return (
    <div className="wrap">
      <div className="lt">
        <div>
          <span className="lab">{route.section}</span>
          <h1>{titleNode(route.title)}</h1>
        </div>
        <dl className="tb">
          <div><dt>Document</dt><dd>{route.docId}</dd></div>
          {doc.effective && <div><dt>Effective</dt><dd>{doc.effective}</dd></div>}
          <div><dt>Applies to</dt><dd>LAN Wake</dd></div>
        </dl>
      </div>
      <div className="lb">
        <aside className="toc" aria-label="Contents">
          {toc.length > 1 && (
            <>
              <h2 className="lab">Contents</h2>
              <ol>{toc.map((h, i) => <li key={h.id}><a href={`#${h.id}`}><i>{i + 1}.</i>{h.text}</a></li>)}</ol>
            </>
          )}
          <h2 className="lab">Other documents</h2>
          <ul>{others.map((r) => <li key={r.path}><a href={r.path}>{r.title}</a></li>)}</ul>
        </aside>
        <article className="doc">
          {summary.length > 0 && (
            <div className="short">
              <span className="lab">The short version</span>
              {summary.map((b, i) => renderBlock(b, i))}
            </div>
          )}
          {blocks.map((b, i) => renderBlock(b, i))}
        </article>
      </div>
    </div>
  );
}
