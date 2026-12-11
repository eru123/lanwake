import { useEffect, useState, type ReactNode } from "react";
import { site } from "../site";
import { PowerIcon } from "./icons";

const nav = [
  { href: "/#how", label: "How it works" },
  { href: "/#inside", label: "Inside" },
  { href: "/#setup", label: "Setup" },
  { href: "/support", label: "Support" },
];

function Logo() {
  return (
    <a className="logo" href="/" aria-label="LAN Wake home">
      <span className="pw"><PowerIcon /></span>LAN Wake
    </a>
  );
}

function Header() {
  const [open, setOpen] = useState(false);
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => e.key === "Escape" && setOpen(false);
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [open]);

  return (
    <header className="wrap top">
      <Logo />
      <nav id="site-nav" className={open ? "nav open" : "nav"} aria-label="Main">
        {nav.map((n) => (
          <a key={n.href} href={n.href} onClick={() => setOpen(false)}>{n.label}</a>
        ))}
        <a className="cta" href={site.playUrl} rel="noopener noreferrer">Get the app</a>
      </nav>
      <button
        type="button"
        className="menu"
        aria-expanded={open}
        aria-controls="site-nav"
        aria-label={open ? "Close menu" : "Open menu"}
        onClick={() => setOpen(!open)}
      >
        <span />
      </button>
    </header>
  );
}

function Footer() {
  return (
    <footer className="foot">
      <div className="wrap">
        <p className="fbig">Good morning, <i>computer.</i></p>
        <div className="fl">
          <div>
            <Logo />
            <p className="fdesc">Wake-on-LAN for Android. No ads, no accounts, no tracking.</p>
          </div>
          <div>
            <h2>App</h2>
            <ul>
              <li><a href="/#how">How it works</a></li>
              <li><a href="/#inside">What is inside</a></li>
              <li><a href="/#setup">Setup</a></li>
              <li><a href={site.playUrl} rel="noopener noreferrer">Google Play</a></li>
            </ul>
          </div>
          <div>
            <h2>Legal</h2>
            <ul>
              <li><a href="/privacy">Privacy policy</a></li>
              <li><a href="/terms">Terms of use</a></li>
              <li><a href="/data-safety">Data safety</a></li>
              <li><a href="/delete-data">Delete your data</a></li>
            </ul>
          </div>
          <div>
            <h2>Help</h2>
            <ul>
              <li><a href="/support">Support</a></li>
              <li><a href="/security">Security</a></li>
              <li><a href={site.githubUrl} rel="noopener noreferrer">Source code</a></li>
              <li><a href={`mailto:${site.email}`}>Email us</a></li>
            </ul>
          </div>
        </div>
        <div className="fb lab">
          <span>© {site.year} {site.publisher} · MIT License</span>
          <span>lanwake.skiddph.com</span>
        </div>
      </div>
    </footer>
  );
}

export function Layout({ children }: { children: ReactNode }) {
  return (
    <>
      <a className="skip" href="#main">Skip to content</a>
      <Header />
      <main id="main">{children}</main>
      <Footer />
    </>
  );
}
