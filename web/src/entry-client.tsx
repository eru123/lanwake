import { hydrateRoot } from "react-dom/client";
import { App } from "./App";

// Cloudflare Pages serves 404.html for unknown paths, so read the page that
// was pre-rendered, not the address bar.
const path = document.getElementById("root")!.dataset.path ?? location.pathname;
hydrateRoot(document.getElementById("root")!, <App path={path} />);
