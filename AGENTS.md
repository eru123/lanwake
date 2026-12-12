# AGENTS.md

This file is the binding contract for every AI agent and every automated tool that changes this repository. Human contributors follow the same rules through [CONTRIBUTING.md](CONTRIBUTING.md). If a task conflicts with this file, stop and ask the maintainer.

## Project facts

- LAN Wake is a Wake-on-LAN app. The Android app lives in `android/` and the website lives in `web/`. A future iOS app goes in `ios/`.
- The Android package name is `com.skiddph.lanwake`. Do not change it, because Google Play uses it as the permanent app ID.
- The build uses `javac`, `d8`, `aapt2`, `zipalign` and `apksigner` through `android/build.sh`. There is no Gradle and there is no Android Studio project.
- The Android app has no third-party libraries and no AndroidX.
- `minSdk` is 24. `targetSdk` is 36. The manifest is the only place that sets them for the build.

## Commands

For a change to the Android app, run these commands before you report that the change is complete:

```sh
cd android
SDK=~/android-sdk ./test.sh
SDK=~/android-sdk ./build.sh
```

For a change to the website in `web/`, run these commands:

```sh
cd web
npm ci
npm test
npm run build
```

All commands must exit with code 0. If you cannot run them, say so in your report. Never claim that a change was tested when it was not.

## Repository rules

1. Each platform lives in its own top-level folder: `android/`, `web/` and later `ios/`. Do not put platform code at the root.
2. Each platform folder has its own README with build, test and release steps.
3. The root holds only files that apply to every platform: the license, the policies, the changelog and the contributor guides.
4. Do not share source code between platforms. Share behavior through the docs, for example the magic packet layout in the root README.

## Android code rules

1. Write Java 8 source. Do not use lambdas, method references or streams. Use anonymous classes.
2. Do not add a dependency, a Gradle file or a code generator.
3. Build the UI in code. Draw icons in `IconDrawable`. Add resource files only for the launcher icon.
4. Put pure logic in `WolSender` or another class with no Android calls, and add a test for it in `android/test/`.
5. Do network work off the main thread.
6. Keep the permission list as it is. A new permission needs approval from the maintainer and an update to [PRIVACY.md](PRIVACY.md).
7. The app must not send data to any server. The only network traffic is the magic packet on the local network.

## Website rules

1. The website is a React 19 app in `web/`, built by Vite and pre-rendered to static HTML.
2. Do not add a router, a CSS framework or a Markdown library. The site has its own small versions.
3. Do not load anything from another origin: no CDN, no web fonts from Google, no analytics, no trackers. The content security policy in `web/public/_headers` blocks them.
4. Every page must work without JavaScript.
5. The privacy policy, support page and security page come from `PRIVACY.md`, `SUPPORT.md` and `SECURITY.md`. Edit those files, not a copy.
6. Keep publisher, email and governing law in `web/src/site.ts` and in the legal Markdown files. The tests check that they match.
7. Do not use inline styles or inline scripts. The content security policy blocks them.

## Writing rules

These rules apply to code comments, UI text, docs, commit messages and pull requests.

1. Use plain, concise English. Use active voice.
2. Keep instruction sentences to 20 words or fewer. Keep description sentences to 25 words or fewer.
3. Do not use em dashes, en dashes or arrows. Do not use emojis or filler.
4. Do not use "etc.", "some", "several" or "and so on". Name the items.
5. Use "that" for restrictive clauses. Do not use a slash for "or" or "and".
6. Write comments that explain why. Do not write comments that repeat the code. Do not add decorative comments or separator lines.
7. Use lists for more than 3 items. Keep paragraphs to 6 sentences or fewer.

## Git rules

1. Do not commit or push unless the maintainer asks.
2. The author and committer is eru123 (jericho@skiddph.com).
3. Do not add `Co-Authored-By`, `Claude-Session` or any other AI attribution lines to commits or pull requests.
4. Never commit a keystore, a password or a `keystore.properties` file.
5. Add an entry to [CHANGELOG.md](CHANGELOG.md) under "Unreleased" for each change that users can see.

## Release rules

1. Increase `versionCode` in `android/AndroidManifest.xml` for every Play upload.
2. Build the Play bundle with `android/bundle.sh`. Sign it with the upload key. The key stays outside the repository.
3. Follow the release checklist in the maintainer's Google Play doc before each release.
