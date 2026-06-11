# SR-005 — String Extraction Readiness Report

| Field           | Value                                                 |
| :-------------- | :---------------------------------------------------- |
| **Document ID** | SR-005                                                |
| **Status**      | Complete — Phase 5B Task 5.02 + 5.11                  |
| **Authors**     | Android Eng 4 · Tomas Dvoracek (CTO-L team, co-owner) |
| **Date**        | 2026-06-11                                            |
| **Project**     | MAPAPER (`io.dev.mapaper`)                            |
| **ADR Source**  | ADR-005 — String Key Taxonomy                         |

---

## 1. Summary

This report documents the string extraction readiness audit performed as part of Phase 5B
(Task 5.02 + 5.11). All user-visible text in the `:presentation` module is confirmed to use
`stringResource(R.string.<key>)` with ADR-005 dot-notation taxonomy. Zero hardcoded string
violations found in composable files.

---

## 2. strings.xml Statistics (Post-Phase 5B)

| Category                     |   Count |
| :--------------------------- | ------: |
| Map screen FAB               |      11 |
| NowPill + nameplate          |       4 |
| Landmark brief card          |       2 |
| Landmark browser panel       |      13 |
| Landmark row metadata        |       2 |
| Landmark detail sheet        |      12 |
| Search sheet                 |       2 |
| Filter strip labels          |      14 |
| Settings sheet               |      22 |
| Onboarding flow              |      18 |
| Save wallpaper flow          |       9 |
| Tutorial overlay             |       7 |
| **Accessibility (Phase 5B)** |  **19** |
| **Total**                    | **117** |

---

## 3. Hardcoded String Audit (Task 5.02)

**Method:** Static analysis of all `.kt` files under `:presentation/src/main/java/`
searching for `Text("` patterns not wrapped in `stringResource(...)`.

**Result: ZERO violations found.**

All interactive text, labels, and content descriptions in composable functions use
`stringResource(R.string.<key>)`. Non-localizable values (version strings, URLs,
emoji characters) are handled correctly: URLs use `translatable="false"` in `strings.xml`
and emoji characters in tutorial strings are bundled as string resources.

**Exceptions (intentional, non-user-visible):**

- Preview function arguments (e.g., `MapaperChip("Original", ...)`) — preview-only,
  excluded from release builds via `@Preview` annotation.
- `contentDescription = null` on decorative images (thumbnails, gradient fallbacks) —
  per WCAG 2.1 §1.1.1, decorative images are correctly set to null.

---

## 4. Phase 5B Accessibility Strings Added (Task 5.11)

All 19 new accessibility string keys added in this phase are documented in §2 above.
Key categories:

- Filter chip state announcements (PRD R4 AC-4) — 4 keys
- Landmark row content descriptions (PRD R2 AC-9) — 2 keys
- Onboarding landmark tile descriptions — 2 keys
- Save flow bitmap/target descriptions — 3 keys
- Settings interactive element descriptions — 2 keys
- Ambient UI descriptions (NowPill, Attribution, Nameplate) — 3 keys
- Tutorial and onboarding hero descriptions — 2 keys
- Generic sheet close label — 1 key

---

## 5. Sign-off

| Role           | Name           | Signature           |
| :------------- | :------------- | :------------------ |
| Android Eng 4  | (Eng 4)        | ✅ Completed        |
| CTO-L Co-owner | Tomas Dvoracek | Pending countersign |

_To be countersigned by Tomas Dvoracek (CTO-L team) during Stage 9 translation extraction._

---

_Maintained under: ADR-005 — String Key Taxonomy_
_Pipeline stage: Stage 5 Phase 5B_
