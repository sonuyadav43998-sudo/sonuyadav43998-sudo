# BINA AI — Your Smart AI Companion

Android app (Kotlin + Jetpack Compose). Hindi primary, English secondary.

## Kya-kya bana hai
- AI chat (Anthropic API), context ke saath, Room DB me history
- Voice: speech-to-text (hi-IN / en-IN), text-to-speech, voice conversation
- Phone control: app kholna, alarm, battery, Wi-Fi/Bluetooth/brightness settings, web search
- Futuristic dark/light UI, splash, chat, history, settings
- Memory/personalization controls, API key encrypted storage

## Abhi shamil NAHI (agle phases)
- AI image / video generation (Phase 5) — iske liye koi image/video API chahiye
- Wake-word ("Hey Bina") — Android me background mic service chahiye
- Real-time web search by AI

## APK banane ke 3 tareeke

### 1) GitHub Actions (sirf phone se, PC nahi chahiye)
1. GitHub par naya repo banao, is folder ki saari files upload karo (`.github` folder samet).
2. Repo > Actions > "Build BINA AI APK" > Run workflow.
3. Run khatam hone par neeche "Artifacts" se `BINA-AI-debug-apk` download karo, zip kholo, `app-debug.apk` install karo.

### 2) Android Studio
File > Open > BinaAI folder > Build > Build APK(s).

### 3) Command line (PC par JDK 17 + Android SDK + Gradle 8.9)
```
cd BinaAI
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Pehli baar chalane par
Settings tab me apni Anthropic API key daalo (console.anthropic.com se).
# sonuyadav43998-sudo
