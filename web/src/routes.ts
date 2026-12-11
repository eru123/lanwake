import privacy from "../../PRIVACY.md?raw";
import support from "../../SUPPORT.md?raw";
import security from "../../SECURITY.md?raw";
import terms from "../content/terms.md?raw";
import dataSafety from "../content/data-safety.md?raw";
import deleteData from "../content/delete-data.md?raw";

export interface DocRoute {
  kind: "doc";
  path: string;
  section: "Legal" | "Help";
  docId: string;
  title: string;
  description: string;
  source: string;
}

export interface PageRoute {
  kind: "home" | "notfound";
  path: string;
  title: string;
  description: string;
}

export type Route = DocRoute | PageRoute;

export const routes: Route[] = [
  {
    kind: "home",
    path: "/",
    title: "LAN Wake: Wake-on-LAN for Android",
    description:
      "Wake your computer from the couch. LAN Wake sends a Wake-on-LAN magic packet across your network. Free, no ads, no accounts, no tracking.",
  },
  { kind: "doc", path: "/privacy", section: "Legal", docId: "LW-PRIV", title: "Privacy policy", description: "LAN Wake collects no personal data. Read how the app uses your network and what stays on your phone.", source: privacy },
  { kind: "doc", path: "/terms", section: "Legal", docId: "LW-TERMS", title: "Terms of use", description: "The terms that apply when you use the LAN Wake app and website.", source: terms },
  { kind: "doc", path: "/data-safety", section: "Legal", docId: "LW-DATA", title: "Data safety", description: "The answers from the LAN Wake Data safety section on Google Play, with every permission explained.", source: dataSafety },
  { kind: "doc", path: "/delete-data", section: "Legal", docId: "LW-DEL", title: "Delete your data", description: "How to delete the devices and settings that LAN Wake stores on your phone.", source: deleteData },
  { kind: "doc", path: "/support", section: "Help", docId: "LW-HELP", title: "Support", description: "Get help with LAN Wake. Find out why a computer does not wake and how to report a bug.", source: support },
  { kind: "doc", path: "/security", section: "Help", docId: "LW-SEC", title: "Security", description: "How to report a security problem in LAN Wake, and how the app is designed.", source: security },
  { kind: "notfound", path: "/404", title: "Page not found", description: "This page does not exist." },
];

export const docRoutes = routes.filter((r): r is DocRoute => r.kind === "doc");

export function findRoute(path: string): Route {
  const clean = path.replace(/\/+$/, "") || "/";
  return routes.find((r) => r.path === clean) ?? routes[routes.length - 1];
}

// Repository files link to each other by file name. On the website those
// links go to the matching page, or to GitHub for files without a page.
export function mapRepoLink(href: string): string {
  const pages: Record<string, string> = {
    "PRIVACY.md": "/privacy",
    "SECURITY.md": "/security",
    "SUPPORT.md": "/support",
  };
  if (pages[href]) return pages[href];
  if (/^[A-Z_]+(\.md)?$/.test(href)) return `https://github.com/eru123/lanwake/blob/main/${href}`;
  return href.replace(/^https:\/\/lanwake\.skiddph\.com/, "") || "/";
}
