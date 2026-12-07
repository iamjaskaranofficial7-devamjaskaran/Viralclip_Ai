# VIRALCUT AI — Free-tier AI integration plan

This document describes the intended AI pipeline. It does not claim the AI features are already live.

## 1) Automatic clip selection
Pipeline:
1. User imports a video they own or are authorized to edit.
2. Backend extracts audio/video metadata and creates a speech transcript.
3. Transcript is divided into timestamped segments.
4. A scoring service ranks candidate segments using hooks, complete thoughts, emotional emphasis, topic changes and pacing.
5. The app shows up to five suggested clips for user approval.
6. A video worker renders approved clips to 9:16.

Free-first options:
- Run FFmpeg in a hosted worker you control, or on-device where supported.
- Use an open-source Whisper-compatible speech-to-text model in a self-hosted worker.
- Use rule-based highlight ranking as a no-cost baseline; an LLM is optional and may have quotas.

Important: "viral" cannot be guaranteed. The system finds candidate highlights, not guaranteed viral content.

## 2) Dubbing
Pipeline:
1. Transcribe source speech with timestamps.
2. Translate transcript into the chosen language.
3. Generate speech using a licensed/consented voice.
4. Fit speech timing to the source clip and mix audio.
5. Let the user preview and approve the dub.

Free-first options:
- Open-source translation and text-to-speech models can be self-hosted.
- Free hosted inference tiers are quota-limited and can change.
- Voice cloning is disabled by default. Only use a voice with clear permission from its owner.

## 3) Lip synchronization
Lip-sync is a separate, compute-heavy video-generation stage. A truly free hosted service with reliable availability cannot be promised.
- The first release should support dubbed audio + original video, with a clearly labelled "Lip-sync experimental" option only after a suitable model worker is configured.
- Never alter a real person's face/voice to imply they said something they did not consent to.
- The user must have rights and consent for the face and voice used.

## Security and privacy
- Never put provider API keys in the Android app or GitHub repository.
- Store secrets in GitHub Actions Secrets or, preferably, backend secret storage.
- Send media only to a provider/backend after clear user consent.
- Delete uploaded media and temporary renders after the configured retention period.
- Do not fetch/download YouTube videos from pasted links. Accept user-uploaded or creator-authorized files; a link may be used only for permitted metadata/preview.

## Release stages
- Stage A: native Android UI, video import/preview, caption styling.
- Stage B: backend upload, transcription, timestamped transcript, highlight suggestions.
- Stage C: clip rendering/export and multilingual subtitles.
- Stage D: dubbing with permitted voices.
- Stage E: optional lip-sync worker after compute, licensing, consent and safety validation.

Free tiers are not guaranteed to remain free, may have rate limits, and may require an account. Check current provider terms before enabling a provider.
