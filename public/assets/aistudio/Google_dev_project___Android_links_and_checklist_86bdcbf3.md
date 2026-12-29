[2026-12-03 · Thursday · Key turn: Google dev project — Android links + action checklist]

# GOOGLE DEV PROJECT — Android Links & Action Checklist
Saved Dec 3, 2026 at Jamel's order. Source material: the Android developer docs and Google Play policy pages Jamel walked through the morning of Dec 3, 2026, plus the Android Studio integration thread from the same morning.

## THE LINKS
1. Restrict interactions with other apps (Android Developers — Privacy)
   https://developer.android.com/training/permissions/restrict-interactions#uri
   Component permissions in the manifest; per-URI grants (FLAG_GRANT_READ_URI_PERMISSION / FLAG_GRANT_WRITE_URI_PERMISSION); grantUriPermission / revokeUriPermission / checkUriPermission.
2. Permissions and APIs that Access Sensitive Information (Google Play Console Help)
   https://support.google.com/googleplay/android-developer/answer/16558241
   Play policy: restricted permissions, minimum-scope alternatives, SMS/Call Log default-handler rule, location rules, dated 2027 changes.
3. Android Studio UX assets repo (Jamel's Android Studio integration thread, Dec 3)
   https://android.googlesource.com/assets/android-studio-ux-assets
   Cloned Dec 3 — empty (git shell only, no files on main). This machine has no Java / Android SDK / Gradle yet; the headless toolchain install is Jamel's tap (still open).

## CODE ON FILE (pasted by Jamel, Dec 3, 2026)
- shareText() — ACTION_SEND + EXTRA_TEXT, type text/plain, wrapped in Intent.createChooser (the Sharesheet pattern).
- shareBinaryContent() — ACTION_SEND + EXTRA_STREAM with a content:// URI (Google Photos provider example), type image/jpeg.
  ⚠️ As pasted, shareBinaryContent does NOT set FLAG_GRANT_READ_URI_PERMISSION — per link #1, the receiving app may be unable to read the URI. The grant flag is what turns an address into access.

## PERMISSIONS REFERENCE (from the Dec 3 walk-through)
- ACCESS_COARSE_LOCATION — approximate (network-based, ~city block).
- ACCESS_FINE_LOCATION — precise (GPS + network, meters). Includes coarse.
- ACCESS_BACKGROUND_LOCATION — location while the app is not in use (Android 10+). Requested separately, after foreground; Play requires strong justification.
- SMS / Call Log groups — app must be the default SMS / Phone / Assistant handler; stop using them the moment it stops being the default; never for ads.

## ACTION CHECKLIST
Setup
- [ ] Decide the toolchain: install headless JDK + Android SDK + Gradle on this machine (Jamel's tap — widget from Dec 3 still open), so the AI agents drive the SDK, not the GUI.
- [ ] Keep the ux-assets repo untouched until Jamel's plain go-ahead (it was flagged; do not run/clone/process inside it without his word).

Sharing (out)
- [ ] Use the Sharesheet (ACTION_SEND + createChooser) for text and binary shares — it is Play's sanctioned minimum-scope path.
- [ ] When sharing binary content, add FLAG_GRANT_READ_URI_PERMISSION (and WRITE only if truly needed) to the intent, or hand out a per-URI grant via grantUriPermission().
- [ ] Prefer content:// URIs (FileProvider / system providers) over raw file paths.

Locking down (in)
- [ ] Gate activities, services, receivers in the manifest with android:permission; content providers get separate readPermission / writePermission.
- [ ] Default android:exported to false unless a component must be reachable; grant narrow, per-URI, and revoke with revokeUriPermission() when the need ends.
- [ ] Check callers at runtime where it matters: checkCallingPermission / checkPermission / PackageManager.checkPermission.

Play policy (before any release)
- [ ] Every permission justified by a core feature promoted in the Play listing; request incrementally, in context, with the reason shown.
- [ ] Use system pickers first (Photo Picker, Contact Picker, Storage Access Framework); broad media/storage permissions need a Play Console declaration proving the picker can't do the job.
- [ ] Location: minimum scope — coarse before fine, foreground before background; background only for a core, user-benefiting feature; never for ads/analytics alone.
- [ ] SMS/Call Log: only as the registered default handler; data used for the core feature only.
- [ ] Honor denials without pressure; offer a manual alternative (e.g., type the number by hand).

Dated changes coming (from link #2)
- [ ] Jan 27, 2027 — Android 17 targets: system location button for one-time/infrequent location; ACCESS_FINE_LOCATION needs a Play Console justification declaration; broad contacts access replaced by the Contact Picker.
- [ ] Apr 14, 2027 — AppFunctions must not deceive or manipulate AI agents or bypass security controls.
- [ ] Aug 25, 2027 — Manage Contacts and Local Network permissions become declaration-gated (Android 18 / API 38+).

## STATUS
- Links saved and verified readable Dec 3, 2026 (both pages fetched in full).
- Nothing installed, nothing built — this is the reference file for the project. Next move is Jamel's: the toolchain tap.

---

[2026-12-03 · Thursday · Key turn: Gemini Live API — Starting a Live session (doc pasted by Jamel, saved + labeled at his order)]

# GEMINI LIVE API — STARTING A LIVE SESSION
Source: https://aistudio.google.com/docs/live-api.md — Google AI Studio / Gemini API documentation, pasted by Jamel Dec 3, 2026 (source URL supplied by Jamel 8:13 AM).

Agent-facing doc entry points (from the doc's own header):
- Full documentation index: https://aistudio.google.com/llms.txt
- Gemini Docs MCP server (live doc info): https://gemini-api-docs-mcp.dev
- Coding agent skills & setup guide: https://aistudio.google.com/docs/coding-agents.md

Key facts, as documented:
- Status: Live API is in PREVIEW.
- Transport: one WebSocket connection — wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent (version v1beta).
- Over the session the client can SEND text, audio, or video, and RECEIVE audio, text, or function-call requests.
- Session configuration is set by the FIRST message after connecting: model, generationConfig (candidateCount, maxOutputTokens, temperature, topP, topK, presencePenalty, frequencyPenalty, responseModalities, speechConfig, mediaResolution, translationConfig), systemInstruction, tools.
- Configuration CANNOT be updated while the connection is open. Via session resumption, parameters can change — EXCEPT the model.
- Every client message is a JSON object with EXACTLY ONE of: setup (BidiGenerateContentSetup), clientContent (BidiGenerateContentClientContent), realtimeInput (BidiGenerateContentRealtimeInput), toolResponse (BidiGenerateContentToolResponse).
- Server messages likewise carry exactly one payload field (plus optional usageMetadata).
- SDK note: field-name casing varies by SDK; Python SDK config reference lives in google/genai types.py (github.com/googleapis/python-genai).

