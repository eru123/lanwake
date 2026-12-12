# Data Safety

Effective date: 11 December 2026

This page gives the same answers as the Data safety section of LAN Wake on Google Play. The [privacy policy](/privacy) has the full details.

## Summary

LAN Wake collects no data and shares no data. Everything that you save stays on your phone.

## Data collection

| Question | Answer |
| --- | --- |
| Does the app collect user data? | No |
| Does the app share user data with third parties? | No |
| Does the app send data off the phone? | No. It sends only a wake packet on your local network. |
| Is data encrypted in transit? | Not applicable. No data leaves the phone. |
| Can you delete your data? | Yes. See [Delete your data](/delete-data). |

## Data stored on your phone

| Data | Why | Where |
| --- | --- | --- |
| Device names | To label your computers | Private app storage |
| MAC addresses | To build the wake packet | Private app storage |
| Selected device | To open the app on the last computer that you used | Private app storage |
| Keep awake target | To keep sending to the same computer in the background | Private app storage |

> Google Play does not count data that never leaves the phone as collected. That is why the Play listing says "No data collected".

## Permissions

| Permission | Use |
| --- | --- |
| `INTERNET` | Send the wake packet as a UDP broadcast on the local network |
| `ACCESS_NETWORK_STATE` | Show the network type and find the broadcast address |
| `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_DATA_SYNC` | Run Keep awake in the background |
| `POST_NOTIFICATIONS` | Show the Keep awake notification and its Stop button |

## Security practices

- The app has no servers and no accounts.
- The app contains no third-party code.
- The source code is public, so anyone can check these answers.

## Contact

Email jericho@skiddph.com with any question about your data.
