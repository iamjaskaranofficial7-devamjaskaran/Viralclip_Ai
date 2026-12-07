# Backend deploy — phone se

1. GitHub par project repository mein updated ZIP ke contents upload/replace karo.
2. Render.com par account banao, GitHub connect karo aur **New → Blueprint** choose karo.
3. Project ke root mein `render.yaml` already included hai; usse root par hi rehne do.
4. Render blueprint detect karega; service create karo.
5. `VIRALCUT_API_TOKEN` ko ek long random secret se set karo. Is token ko public mat karna.
6. Deploy ke baad `/health` endpoint test karo.

Note: Free hosting can sleep, have limited memory/time/storage, and may not handle long videos or Whisper reliably. Uploaded files may be temporary on free instances. This backend is an early prototype, not a production-ready secure media platform.

## Implemented now
- Video upload endpoint
- CPU Whisper transcription (tiny model by default)
- Detected spoken-language label
- Heuristic top-five speech segment suggestions
- FFmpeg center-crop 9:16 render endpoint
- Job status and delete endpoints

## Not active yet
- Dubbing and lip-sync return HTTP 501 until their separate model adapters/workers are connected.
- Smart face tracking is not implemented; render uses center crop.
- Highlight scoring is heuristic, not a guaranteed viral predictor.
