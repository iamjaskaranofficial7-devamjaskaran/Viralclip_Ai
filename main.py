import os, uuid, shutil, subprocess, threading, time
from pathlib import Path
from typing import Optional
from fastapi import FastAPI, UploadFile, File, HTTPException, Header
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

BASE = Path(os.getenv("DATA_DIR", "/tmp/viralcut"))
UPLOADS = BASE / "uploads"
OUTPUTS = BASE / "outputs"
UPLOADS.mkdir(parents=True, exist_ok=True)
OUTPUTS.mkdir(parents=True, exist_ok=True)
API_TOKEN = os.getenv("VIRALCUT_API_TOKEN", "")
MODEL_SIZE = os.getenv("WHISPER_MODEL", "tiny")
jobs = {}

app = FastAPI(title="VIRALCUT AI API", version="0.2.0")
app.add_middleware(
    CORSMiddleware, allow_origins=["*"], allow_credentials=False,
    allow_methods=["GET", "POST", "DELETE"], allow_headers=["*"]
)

def auth(x_api_token: Optional[str]):
    if API_TOKEN and x_api_token != API_TOKEN:
        raise HTTPException(401, "Invalid API token")

def run(cmd):
    p = subprocess.run(cmd, capture_output=True, text=True)
    if p.returncode:
        raise RuntimeError(p.stderr[-2500:])
    return p.stdout

def duration(path: Path) -> float:
    out = run(["ffprobe", "-v", "error", "-show_entries", "format=duration",
               "-of", "default=noprint_wrappers=1:nokey=1", str(path)])
    return max(0.1, float(out.strip()))

def transcribe(path: Path):
    from faster_whisper import WhisperModel
    model = WhisperModel(MODEL_SIZE, device="cpu", compute_type="int8")
    segments, info = model.transcribe(str(path), vad_filter=True, word_timestamps=True)
    rows = []
    for seg in segments:
        words = []
        if seg.words:
            for w in seg.words:
                words.append({"word": w.word, "start": round(w.start, 3), "end": round(w.end, 3)})
        rows.append({"start": round(seg.start, 3), "end": round(seg.end, 3),
                     "text": seg.text.strip(), "words": words})
    return info.language, rows

def rank_segments(rows, total):
    # Lightweight baseline ranking; this is not a trained virality predictor.
    candidates = []
    for i, row in enumerate(rows):
        start = max(0.0, row["start"] - 1.5)
        end = min(total, row["end"] + 2.0)
        length = end - start
        if length < 4:
            continue
        text = row["text"]
        words = len(text.split())
        punctuation = sum(text.count(c) for c in "!?")
        # Prefer compact, speech-rich segments; a simple heuristic for candidate discovery.
        score = min(100, 25 + min(words, 24) * 2.1 + punctuation * 8 + min(length, 18))
        candidates.append({"start": round(start, 2), "end": round(end, 2),
                           "duration": round(length, 2), "score": round(score, 1),
                           "reason": "Speech-rich segment; review this suggested highlight",
                           "transcript": text})
    candidates.sort(key=lambda x: x["score"], reverse=True)
    chosen = []
    for c in candidates:
        if all(c["end"] <= x["start"] or c["start"] >= x["end"] for x in chosen):
            chosen.append(c)
        if len(chosen) == 5:
            break
    return sorted(chosen, key=lambda x: x["start"])

def process_job(job_id):
    job = jobs[job_id]
    try:
        job["status"] = "transcribing"
        lang, rows = transcribe(Path(job["source"]))
        total = duration(Path(job["source"]))
        job["language"] = lang
        job["transcript"] = rows
        job["clips"] = rank_segments(rows, total)
        job["status"] = "ready"
        job["progress"] = 100
    except Exception as e:
        job["status"] = "failed"
        job["error"] = str(e)

@app.get("/health")
def health():
    return {"ok": True, "service": "VIRALCUT AI", "version": "0.2.0"}

@app.post("/v1/jobs/clips")
async def create_clip_job(video: UploadFile = File(...), x_api_token: Optional[str] = Header(None)):
    auth(x_api_token)
    ext = Path(video.filename or "upload.mp4").suffix.lower()
    if ext not in {".mp4", ".mov", ".mkv", ".webm", ".m4v"}:
        raise HTTPException(400, "Upload an MP4, MOV, MKV, WEBM or M4V video you are authorized to edit.")
    job_id = str(uuid.uuid4())
    dest = UPLOADS / f"{job_id}{ext}"
    with dest.open("wb") as out:
        shutil.copyfileobj(video.file, out)
    jobs[job_id] = {"id": job_id, "status": "queued", "progress": 5,
                    "source": str(dest), "created": time.time()}
    threading.Thread(target=process_job, args=(job_id,), daemon=True).start()
    return {"jobId": job_id, "status": "queued"}

@app.get("/v1/jobs/{job_id}")
def get_job(job_id: str, x_api_token: Optional[str] = Header(None)):
    auth(x_api_token)
    if job_id not in jobs:
        raise HTTPException(404, "Job not found")
    j = jobs[job_id]
    return {k: v for k, v in j.items() if k not in {"source", "transcript"}}

@app.get("/v1/jobs/{job_id}/clips")
def get_clips(job_id: str, x_api_token: Optional[str] = Header(None)):
    auth(x_api_token)
    if job_id not in jobs:
        raise HTTPException(404, "Job not found")
    j = jobs[job_id]
    if j["status"] != "ready":
        return {"status": j["status"], "clips": []}
    return {"status": "ready", "detectedLanguage": j["language"],
            "transcript": j["transcript"], "clips": j["clips"]}

class RenderRequest(BaseModel):
    clipIndex: int
    aspect: str = "9:16"

@app.post("/v1/jobs/{job_id}/render")
def render_clip(job_id: str, req: RenderRequest, x_api_token: Optional[str] = Header(None)):
    auth(x_api_token)
    if job_id not in jobs or jobs[job_id]["status"] != "ready":
        raise HTTPException(404, "Ready job not found")
    clips = jobs[job_id]["clips"]
    if req.clipIndex < 0 or req.clipIndex >= len(clips):
        raise HTTPException(400, "Invalid clip index")
    c = clips[req.clipIndex]
    source = Path(jobs[job_id]["source"])
    target = OUTPUTS / f"{job_id}-{req.clipIndex}.mp4"
    # Center crop to 9:16 baseline. Face-aware tracking is not implemented in this worker yet.
    vf = "scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920"
    run(["ffmpeg", "-y", "-ss", str(c["start"]), "-i", str(source),
         "-t", str(c["duration"]), "-vf", vf, "-c:v", "libx264",
         "-preset", "veryfast", "-crf", "23", "-c:a", "aac", str(target)])
    return {"status": "rendered", "file": target.name,
            "note": "Center-cropped 9:16 output. Face-aware tracking is not enabled."}

@app.post("/v1/jobs/{job_id}/dub")
def dub_not_configured(job_id: str, x_api_token: Optional[str] = Header(None)):
    auth(x_api_token)
    raise HTTPException(501, "Dubbing adapter is not configured. Connect a permitted translation and TTS model first.")

@app.post("/v1/jobs/{job_id}/lipsync")
def lipsync_not_configured(job_id: str, x_api_token: Optional[str] = Header(None)):
    auth(x_api_token)
    raise HTTPException(501, "Lip-sync worker is not configured. It requires a separate model worker, consent checks and compute.")

@app.delete("/v1/jobs/{job_id}")
def delete_job(job_id: str, x_api_token: Optional[str] = Header(None)):
    auth(x_api_token)
    j = jobs.pop(job_id, None)
    if not j:
        raise HTTPException(404, "Job not found")
    for p in [Path(j["source"]), *OUTPUTS.glob(f"{job_id}-*")]:
        try: p.unlink(missing_ok=True)
        except OSError: pass
    return {"deleted": True}
