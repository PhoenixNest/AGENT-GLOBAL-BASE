# Privacy Policy — MAPAPER

**Effective Date:** 2026-06-17  
**App:** MAPAPER (`io.dev.mapaper`)  
**Developer:** MapaperCo Ltd  
**Contact:** _(Party A support email — to be added before submission)_

---

## 1. Overview

MAPAPER is a wallpaper application that renders 3D maps of world landmarks on your Android
device. We are committed to your privacy. **MAPAPER does not collect, store, transmit, or
share any personal information about you.**

---

## 2. Information We Do Not Collect

We do not collect:

- Your name, email address, or any account information (no account required)
- Your precise or approximate location
- Device identifiers (advertising ID, IMEI, serial number)
- Usage analytics or behavioural data
- Crash reports or diagnostic logs sent to our servers
- Photos, files, or any content from your device storage
- Contacts, calendar, or health data

---

## 3. How the App Works

MAPAPER operates as follows:

| Feature            | How it works                                                               | Data involved           |
| :----------------- | :------------------------------------------------------------------------- | :---------------------- |
| Map rendering      | Mapbox Maps SDK fetches map tiles over HTTPS from Mapbox servers           | IP address (via Mapbox) |
| Landmark data      | Bundled locally in `landmarks.json` — no network request for landmark data | None                    |
| Filter preferences | Stored on-device only in Jetpack DataStore (no cloud sync)                 | None (local only)       |
| Wallpaper save     | Written to your device's MediaStore via Android scoped storage             | None (local only)       |
| Tutorial seen flag | Stored on-device only in Jetpack DataStore                                 | None (local only)       |

---

## 4. Mapbox Third-Party Services

MAPAPER uses the **Mapbox Maps SDK for Android** (version 11.24.3) to render 3D map tiles.
Mapbox's services require an internet connection to download map tiles.

When you use the map features, your device's **IP address** is shared with Mapbox servers
as part of standard HTTPS network requests (this is unavoidable for any internet-connected
app). Mapbox may also collect anonymised telemetry data about SDK usage.

**MAPAPER disables Mapbox telemetry by default.** You can review and change this setting
at any time via: **Settings → Privacy → Mapbox Telemetry**.

Mapbox's privacy policy: [https://www.mapbox.com/legal/privacy](https://www.mapbox.com/legal/privacy)

---

## 5. Permissions

MAPAPER requests the following Android permissions:

| Permission         | Why we need it                                 |
| :----------------- | :--------------------------------------------- |
| INTERNET           | To download map tiles from Mapbox servers      |
| FOREGROUND_SERVICE | To run the wallpaper rendering process         |
| SET_WALLPAPER      | To set your chosen map as the device wallpaper |

We do **not** request: location, camera, microphone, contacts, phone, SMS, or any storage
read permission.

---

## 6. Children's Privacy

MAPAPER is not directed at children under 13 (or the applicable age in your jurisdiction)
and does not knowingly collect personal information from children.

---

## 7. Changes to This Policy

We will post any changes to this Privacy Policy in the app listing on Google Play. Your
continued use of MAPAPER after changes are posted constitutes your acceptance of those changes.

---

## 8. Contact Us

If you have any questions about this Privacy Policy, please contact us at:
_(Party A developer email — to be provisioned before Play Store submission)_

---

_MapaperCo Ltd · MAPAPER v1.0 · Privacy Policy v1.0 · 2026-06-17_  
_Produced by CSO Dr. Sarah Chen + CLO Dr. Victoria Svensson-Park · Phase 10B_
