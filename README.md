# Backend integration contract (planned)

The Android app should call a backend rather than provider APIs directly.

Suggested endpoints:
- `POST /v1/jobs/clips` — submit an authorized video for transcription and highlight analysis.
- `GET /v1/jobs/{jobId}` — poll job status and progress.
- `GET /v1/jobs/{jobId}/clips` — return up to five suggested clips with start/end timestamps and reasons.
- `POST /v1/jobs/{jobId}/render` — render selected clips as vertical video.
- `POST /v1/jobs/{jobId}/dub` — create a translation and dubbed audio track using an approved voice.
- `POST /v1/jobs/{jobId}/lipsync` — optional experimental lip-sync job.
- `DELETE /v1/jobs/{jobId}` — delete source media and generated outputs.

The backend is intentionally not deployed or connected in this starter. It requires a hosting account, a worker capable of media processing, provider configuration, and privacy/consent controls.
