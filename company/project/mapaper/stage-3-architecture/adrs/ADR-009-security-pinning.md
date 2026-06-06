# ADR-009 — Security: Certificate Pinning

| Field       | Value                                                               |
| :---------- | :------------------------------------------------------------------ |
| **ID**      | ADR-009                                                             |
| **Status**  | Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                        |
| **Date**    | 2026-06-05                                                          |
| **Project** | MAPAPER (`io.dev.mapaper`)                                          |

## Context

Certificate pinning is a defence against man-in-the-middle (MitM) attacks where an attacker
presents a fraudulent certificate that is nonetheless trusted by the device's system trust store.
It is typically implemented in applications that make custom HTTPS requests to a specific backend
API and need assurance that the server they are communicating with is the authentic one.

MAPAPER makes no application-authored HTTPS requests at v1.0. The entirety of the app's network
traffic consists of:

1. **Mapbox tile requests** — managed internally by the Mapbox Maps SDK for Android (`v11.24.3`).
   The SDK manages its own `OkHttpClient` and TLS connection pool. The application has no access
   to the underlying SSL sockets.

2. **Mapbox telemetry** — managed internally by the Mapbox SDK. Same constraint applies.

The SRD §8 made an explicit risk-accepted decision that certificate pinning is not required at v1.0
and documented the reasoning. This ADR confirms that SRD decision with Stage 3 architectural
authority and locks it.

Additionally, this ADR defines the Network Security Configuration that enforces HTTPS-only traffic
(`usesCleartextTraffic = false`), which is the correct network security control for MAPAPER's
threat profile.

## Decision

1. **Application-level certificate pinning is NOT implemented at v1.0.** This is a risk-accepted,
   documented decision — not an oversight.

2. **HTTPS-only network traffic is enforced** via Android Network Security Configuration
   (`res/xml/network_security_config.xml`) with `cleartextTrafficPermitted="false"`. This
   configuration is referenced in `AndroidManifest.xml`.

3. **No domain-specific exceptions** are permitted in the Network Security Config without CSO
   Dr. Sarah Chen written approval.

4. The future trigger for certificate pinning implementation is clearly documented below.

## Rationale

### Why Pinning Is Architecturally Incorrect for MAPAPER v1.0

Certificate pinning is only possible when the application owns the TLS connection — i.e., when
the application constructs an `OkHttpClient` (or equivalent) and configures the `CertificatePinner`
on it. The Mapbox SDK manages its own internal `OkHttpClient`. The application cannot intercept
or modify the SDK's TLS connections.

Even if the SDK exposed a hook to inject a custom `OkHttpClient`, pinning the Mapbox CDN and API
certificates would introduce an operational risk: Mapbox rotates its TLS certificates on a
schedule that is not published to SDK consumers. A pinned certificate would invalidate all tile
and telemetry requests upon Mapbox certificate rotation, making the app non-functional until a new
APK with updated pins was deployed through Google Play — a deployment that typically takes 1–7 days.

This risk is not proportionate to the threat being mitigated: MitM attacks on the Mapbox tile CDN
against a free wallpaper app with no user accounts and no sensitive data in transit.

### Network Security Config as the Correct Control

`usesCleartextTraffic = false` in the Network Security Config ensures that:

1. No HTTP traffic is possible from `io.dev.mapaper` — all connections must use HTTPS.
2. This is enforced at the Android networking layer before any socket is opened.
3. The Mapbox SDK's tile and telemetry requests already use HTTPS; this configuration provides
   defence-in-depth.
4. MASVS-NETWORK compliance is achieved without the operational fragility of certificate pinning.

This is the appropriate control for the actual threat: ensuring that all traffic from the app
uses TLS, not that a specific server's certificate matches a hardcoded pin.

## Alternatives Considered

| Alternative                                               | Assessment                                                                                         | Verdict                                                |
| :-------------------------------------------------------- | :------------------------------------------------------------------------------------------------- | :----------------------------------------------------- |
| **Certificate pinning via `network_security_config.xml`** | Cannot override SDK-managed connections; domain-specific pins only affect app-authored connections | ❌ N/A (app-authored connections do not exist at v1.0) |
| **OkHttpClient `CertificatePinner` injection**            | Mapbox SDK does not expose its internal OkHttpClient for third-party modification                  | ❌ Not feasible                                        |
| **OkHttp 3.x `CertificatePinner` on app requests**        | No app-authored requests exist at v1.0                                                             | ❌ Not applicable                                      |
| **Play Integrity API as alternative trust anchor**        | Attests device integrity, not server certificate — different attack surface; not required (SRD §7) | ❌ Rejected (out of scope)                             |
| **TrustKit or similar pinning library**                   | Same architectural limitation as above — cannot modify SDK connections; adds library weight        | ❌ Rejected                                            |

## Consequences

### Positive

- Zero operational risk from Mapbox certificate rotation.
- No pinning library dependency added to APK.
- HTTPS-only enforcement via Network Security Config achieves MASVS-NETWORK compliance.
- Future trigger is clearly documented for when a custom backend API is introduced.

### Negative / Trade-offs

- MAPAPER is technically vulnerable to a MitM attack on Mapbox CDN tile traffic if an attacker
  controls the network path and the device's trust store. This risk is accepted because:
  (a) tile data is public map content — there is no sensitive information in transit,
  (b) a successful MitM would show the user slightly different map tiles — no data exfiltration
  or user harm results,
  (c) the Mapbox SDK uses HTTP/2 and may have internal TLS integrity mechanisms.
- CSO Dr. Sarah Chen must re-confirm this risk acceptance posture at Stage 6 sign-off against
  the actual release candidate.

## Implementation Notes

### Network Security Configuration File

Create `res/xml/network_security_config.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <!-- Enforce HTTPS for all connections from io.dev.mapaper -->
    <!-- No domain-specific exceptions without CSO written approval (SR-006) -->
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <!-- Trust the system certificate store only -->
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

### AndroidManifest.xml Reference

```xml
<application
    android:networkSecurityConfig="@xml/network_security_config"
    android:usesCleartextTraffic="false"
    ...>
    <!-- Both android:networkSecurityConfig and android:usesCleartextTraffic="false"
         are set for defence-in-depth. The Network Security Config is the authoritative
         control on API 24+; usesCleartextTraffic is the legacy fallback. -->
</application>
```

### MASVS-NETWORK Compliance Mapping

| MASVS Control                                             | Status         | Evidence                                                                         |
| :-------------------------------------------------------- | :------------- | :------------------------------------------------------------------------------- |
| All network connections use TLS                           | Compliant      | Network Security Config: `cleartextTrafficPermitted="false"`                     |
| TLS configuration follows current best practices          | Compliant      | Android 13+ enforces TLS 1.2 minimum by default; Mapbox SDK uses TLS             |
| App verifies the server's digital certificate             | Compliant      | System trust store used; no custom trust anchors that weaken verification        |
| Certificate pinning implemented for sensitive endpoints   | N/A — accepted | No app-authored connections to sensitive endpoints; documented decision (SRD §8) |
| App does not accept self-signed or untrusted certificates | Compliant      | No `<trust-anchors>` override to add user/debug CAs in production config         |

**Note:** For Stage 7 network traffic inspection testing, the Network Security Config does not
include a user-certificate trust anchor. Android Lead must use an Android Emulator with system
CA injection (rooted) or a network proxy tool that can intercept at the TCP layer for traffic
inspection during testing — not via user certificate installation.

### Future Trigger: Custom Backend API

If any v1.1+ feature introduces an application-authored HTTPS API call to a custom backend, the
following pinning implementation becomes mandatory before that feature ships:

1. Obtain the backend server certificate's Subject Public Key Info (SPKI) hash.
2. Generate at least two backup pins (e.g., from an intermediate CA).
3. Add domain-specific `<pin-set>` in `network_security_config.xml`:

```xml
<domain-config>
    <domain includeSubdomains="true">api.mapaper.io</domain>
    <pin-set expiration="YYYY-MM-DD">
        <pin digest="SHA-256">primary_spki_hash_base64</pin>
        <pin digest="SHA-256">backup_spki_hash_base64</pin>
    </pin-set>
</domain-config>
```

4. Document pin rotation procedure in the security runbook.
5. Author a new ADR updating ADR-009 with the pinning implementation.
6. CSO must sign off before the feature ships.

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).
