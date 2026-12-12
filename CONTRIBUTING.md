# Contributing to LAN Wake

Thank you for your help. This guide tells you how to report problems and send changes.

## Before you start

- Read the [Code of Conduct](CODE_OF_CONDUCT.md).
- Search the existing issues before you open a new one.
- For a large change, open an issue first. Agree on the approach before you write code.
- Report security problems privately. Follow [SECURITY.md](SECURITY.md).

## Set up

To work on the Android app, you need these tools:

- JDK 17 or later
- Android SDK command-line tools with build-tools 35.0.0 and platform android-36
- `zip` and `bash`

Clone the repository, then run the tests and the build from the `android/` folder:

```sh
cd android
SDK=~/android-sdk ./test.sh
SDK=~/android-sdk ./build.sh
```

Install `android/build/LANWake.apk` on a phone to try your change.

To work on the website, read [web/README.md](web/README.md).

## Code rules

The full rules are in [AGENTS.md](AGENTS.md). They apply to people and to tools. These are the most important:

1. Write Java 8 source. Do not use lambdas.
2. Do not add libraries, Gradle or AndroidX.
3. Add a test in `android/test/` for each change to pure logic.
4. Write comments that explain why, not what.
5. Do not add a permission without approval.

## Writing style

Use plain, short sentences in code comments, UI text and docs. Do not use em dashes or emojis. [AGENTS.md](AGENTS.md) has the full list.

## Commits

- Write the subject line in the imperative mood, for example "Add Ethernet detection".
- Keep the subject line to 72 characters or fewer.
- Make one logical change in each commit.

## Pull requests

1. Create a branch from `main`.
2. Make your change and add tests.
3. Run `android/test.sh` and `android/build.sh` for an Android change, or `npm test` and `npm run build` in `web/` for a website change. All must pass.
4. Add an entry under "Unreleased" in [CHANGELOG.md](CHANGELOG.md) if users can see the change.
5. Open a pull request and complete the template.

The maintainer reviews each pull request. CI must pass before a merge.

## License

By contributing, you agree that your contribution is licensed under the [MIT License](LICENSE).
