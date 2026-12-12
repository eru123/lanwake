# Security Policy

## Supported versions

| Version | Supported |
| --- | --- |
| 2.0.x | Yes |
| Earlier than 2.0 | No |

## Report a vulnerability

Do not open a public issue for a security problem.

1. Go to the [Security tab](https://github.com/eru123/lanwake/security/advisories/new) of this repository.
2. Select "Report a vulnerability".
3. Describe the problem, the affected version and the steps to reproduce it.

If you cannot use GitHub, email jericho@skiddph.com with the subject "Security".

## What to expect

- The maintainer replies within 7 days.
- The maintainer confirms the problem and agrees on a disclosure date with you.
- The fix goes into a new release. The advisory credits you, unless you ask to stay anonymous.

## Scope

These items are in scope:

- The app code in this repository
- The build scripts
- The way the app stores saved devices on the phone
- The website at https://lanwake.skiddph.com

These items are out of scope:

- The Wake-on-LAN protocol itself. Magic packets have no authentication by design. Any device on the local network can send one.
- Problems that need a rooted phone or physical access to an unlocked phone

## Security design

- The app sends UDP broadcast packets to port 9 on the local network. It opens no listening ports.
- The app makes no connections to the internet.
- Saved device names and MAC addresses stay in the app's private storage on the phone.
- The release key and its passwords never enter this repository.
