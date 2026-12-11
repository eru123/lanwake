# LAN Wake website

This folder holds the website for LAN Wake at https://lanwake.skiddph.com. It is a React 19 site that Vite builds into static HTML. Cloudflare Pages hosts it.

## Pages

| Path | Source |
| --- | --- |
| `/` | `src/pages/Home.tsx` |
| `/privacy` | `../PRIVACY.md` |
| `/terms` | `content/terms.md` |
| `/data-safety` | `content/data-safety.md` |
| `/delete-data` | `content/delete-data.md` |
| `/support` | `../SUPPORT.md` |
| `/security` | `../SECURITY.md` |
| 404 | `src/pages/NotFound.tsx` |

The privacy policy, support page and security page come from the Markdown files in the repository root. Edit those files, not a copy. The site and GitHub then always show the same text.

## Commands

You need Node.js 20 or later.

```sh
npm ci
npm run dev
npm test
npm run build
```

`npm run build` checks the types, builds the client, then pre-renders each page into `dist/`. Every page works without JavaScript. JavaScript only adds the mobile menu.

## Change the publisher or contact details

Edit `src/site.ts`. The tests check that the legal pages use the same email, publisher and governing law, so update the Markdown files at the same time.

## Deploy to Cloudflare Workers

The site deploys as a Worker with static assets. `wrangler.jsonc` tells Wrangler to serve the `dist` folder. Create a Workers Builds project from the GitHub repository with these settings:

| Setting | Value |
| --- | --- |
| Root directory | `web` |
| Build command | `npm ci && npm run build` |
| Deploy command | `npx wrangler deploy` |
| Build watch include paths | `web/*` |

The `name` in `wrangler.jsonc` must match the Worker name in Cloudflare. Then add the custom domain `lanwake.skiddph.com` in the Worker's Domains and Routes settings.

Do not remove `wrangler.jsonc`. Without it, `wrangler deploy` tries to reconfigure the project and breaks the build.

`public/_headers` sets the security headers, and `public/_redirects` sets the short addresses. Workers serves `dist/404.html` for unknown paths.

## Security headers

The site loads nothing from other origins. The fonts are self-hosted, and there are no analytics. So the content security policy allows only the site's own origin. If you add a script, style or image from another origin, you must update `public/_headers`.

## Before the Play release

- Replace the text-only Google Play button in `src/components/PlayButton.tsx` with the official badge from Google. Google's brand rules require the official artwork.
- Replace `public/img/app-home.webp` with a real screen capture if the app UI changes.
