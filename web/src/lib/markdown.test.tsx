import { describe, expect, it } from "vitest";
import { renderToStaticMarkup } from "react-dom/server";
import { inline, parse, slug } from "./markdown";

const html = (text: string, map?: (h: string) => string) =>
  renderToStaticMarkup(<>{inline(text, map)}</>);

describe("parse", () => {
  const doc = parse(
    [
      "# Privacy Policy",
      "",
      "Effective date: 11 December 2026",
      "",
      "## Summary",
      "",
      "First line",
      "second line.",
      "",
      "- one",
      "- two",
      "",
      "1. first",
      "2. second",
      "",
      "| A | B |",
      "| --- | --- |",
      "| a1 | b1 |",
      "| a2 | b2 |",
      "",
      "> A note",
      "> on two lines.",
      "",
      "### Small heading",
      "",
      "```sh",
      "./test.sh",
      "```",
    ].join("\n"),
  );

  it("reads the title and the effective date", () => {
    expect(doc.title).toBe("Privacy Policy");
    expect(doc.effective).toBe("11 December 2026");
  });

  it("joins paragraph lines", () => {
    expect(doc.blocks[1]).toEqual({ type: "p", text: "First line second line." });
  });

  it("reads headings with ids", () => {
    expect(doc.blocks[0]).toEqual({ type: "h2", text: "Summary", id: "summary" });
    expect(doc.blocks.find((b) => b.type === "h3")).toEqual({
      type: "h3",
      text: "Small heading",
      id: "small-heading",
    });
  });

  it("reads bullet and numbered lists", () => {
    expect(doc.blocks[2]).toEqual({ type: "ul", items: ["one", "two"] });
    expect(doc.blocks[3]).toEqual({ type: "ol", items: ["first", "second"] });
  });

  it("reads tables without the separator row", () => {
    expect(doc.blocks[4]).toEqual({
      type: "table",
      head: ["A", "B"],
      rows: [["a1", "b1"], ["a2", "b2"]],
    });
  });

  it("reads block quotes as notes", () => {
    expect(doc.blocks[5]).toEqual({ type: "note", text: "A note on two lines." });
  });

  it("reads code blocks", () => {
    expect(doc.blocks[7]).toEqual({ type: "code", text: "./test.sh" });
  });
});

describe("inline", () => {
  it("renders bold, italic and code", () => {
    expect(html("a **b** *c* `d`")).toBe("a <strong>b</strong> <em>c</em> <code>d</code>");
  });

  it("maps link targets", () => {
    expect(html("[Security](SECURITY.md)", (h) => (h === "SECURITY.md" ? "/security" : h))).toBe(
      '<a href="/security">Security</a>',
    );
  });

  it("marks external links", () => {
    expect(html("[GitHub](https://github.com)")).toBe(
      '<a href="https://github.com" rel="noopener noreferrer">GitHub</a>',
    );
  });

  it("links bare URLs without the trailing period", () => {
    expect(html("See https://example.com/a.")).toBe(
      'See <a href="https://example.com/a" rel="noopener noreferrer">example.com/a</a>.',
    );
  });

  it("links email addresses", () => {
    expect(html("Email jericho@skiddph.com, or")).toBe(
      'Email <a href="mailto:jericho@skiddph.com">jericho@skiddph.com</a>, or',
    );
  });

  it("escapes HTML in text", () => {
    expect(html("<script>")).toBe("&lt;script&gt;");
  });
});

describe("slug", () => {
  it("makes URL-safe ids", () => {
    expect(slug("Delete your data!")).toBe("delete-your-data");
  });
});
