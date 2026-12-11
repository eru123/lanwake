import { Layout } from "./components/Layout";
import { DocPage } from "./pages/DocPage";
import { Home } from "./pages/Home";
import { NotFound } from "./pages/NotFound";
import { findRoute } from "./routes";
import "@fontsource/geist-sans/400.css";
import "@fontsource/geist-sans/500.css";
import "@fontsource/geist-sans/600.css";
import "@fontsource/geist-mono/400.css";
import "@fontsource/geist-mono/500.css";
import "@fontsource/instrument-serif/400.css";
import "@fontsource/instrument-serif/400-italic.css";
import "./styles/site.css";

export function App({ path }: { path: string }) {
  const route = findRoute(path);
  return (
    <Layout>
      {route.kind === "home" && <Home />}
      {route.kind === "doc" && <DocPage route={route} />}
      {route.kind === "notfound" && <NotFound />}
    </Layout>
  );
}
