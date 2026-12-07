# VIRALCUT AI — Android source project

Ye ZIP ek native Android source project aur optional backend prototype hai. **Ye ready APK nahi hai.** Project ko GitHub Actions se debug APK mein build karne ka workflow included hai.

## Phone se APK build
1. GitHub par `viralcut-ai-android` naam ka repository banao.
2. ZIP ke andar ke saare files/folders repository ke root mein upload karo. Hidden `.github` folder bhi upload hona chahiye.
3. Repository ke **Actions** tab mein jao; zarurat pade to workflows enable karo.
4. **Build VIRALCUT AI APK** workflow open karke **Run workflow** dabao.
5. Build complete hone ke baad `VIRALCUT-AI-debug-apk` artifact download karo, ZIP extract karo aur `app-debug.apk` install karo.

## Is build mein kya hai?
- Native Android UI (Kotlin + Jetpack Compose)
- Local video picker aur video preview
- 9:16 preview frame
- Caption text/style preview
- Optional backend prototype: upload, Whisper transcription, heuristic highlight suggestions, FFmpeg center-crop render

## Zaroori sachchai
Final 6 features abhi ek fully connected, tested app ke roop mein complete nahi hain. `PROJECT_STATUS_HINGLISH.md` mein har feature ka exact status diya hai. Dubbing aur lip-sync abhi implemented nahi hain. Backend Android app se connected nahi hai. APK build/test hone ki guarantee tabhi hogi jab GitHub Actions workflow successfully complete ho.

Backend ke liye `backend/DEPLOY_HINGLISH.md` dekho. YouTube se videos download karne ke bajay apni ya permission wali video upload karo.
