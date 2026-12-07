# VIRALCUT AI — Project status (important)

This ZIP is an Android source project plus an optional backend prototype. It is **not a ready-made APK** and has not been compiled or device-tested in this environment.

## Included and currently usable in the Android app
- Native Kotlin + Jetpack Compose Android app shell
- Select a local video and preview it
- 9:16 preview frame
- Caption text preview with multicolour and single-colour style choices

## Backend prototype (separate; not yet connected to the Android app)
- Video upload API
- faster-whisper transcription (tiny model by default)
- Detected language label
- Up to five speech-rich highlight suggestions using simple heuristics (not an AI virality predictor)
- FFmpeg center-crop 9:16 render endpoint

## Final requested features — actual status
| Feature | Status |
|---|---|
| Automatic AI best 5 clips | Backend prototype suggests up to 5 speech-rich moments; not a trained AI highlight/virality model, and not connected to app |
| 9:16 Reels conversion | Backend render endpoint included; center crop only, not face tracking, and not connected to app |
| Auto subtitles | Backend transcription data is generated; subtitle burn-in/export is not implemented and app is not connected |
| Multicolour captions | Android screen has a visual caption-style preview only; word-timed rendered captions are not implemented |
| AI dubbing | Not implemented (API returns 501) |
| Lip-sync | Not implemented (API returns 501); requires separate model, suitable compute, and consent |

## Build a debug APK using GitHub Actions (phone-friendly)
1. Create a GitHub repository.
2. Upload the contents of this ZIP to the repository root. Include the hidden `.github` folder.
3. Open the repository's **Actions** tab and enable workflows if prompted.
4. Run **Build VIRALCUT AI APK**.
5. When it finishes, download the `VIRALCUT-AI-debug-apk` artifact and extract `app-debug.apk`.

The workflow uses GitHub-hosted build runners. The resulting debug APK is for testing, not a signed Play Store release.

## Backend setup
See `backend/DEPLOY_HINGLISH.md` and `backend/README.md`. The backend needs FFmpeg/FFprobe and Python dependencies. Free hosting may sleep, limit CPU/RAM, or run out of disk; the Whisper model download can be large and slow.

## Safe use
Only upload videos you own or have permission to edit. Use voice dubbing only with permission from the voice owner. Lip-sync should only be used with the person's informed consent and must not be used to mislead viewers.
