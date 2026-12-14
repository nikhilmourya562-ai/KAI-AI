# KAI AI — Android Interface Phase 1

A native Android starter app with a futuristic hacker-console visual style.

## Included
- Animated neon KAI core
- Male Alpha / Female Nova persona toggle (starter pitch profiles)
- Device Text-to-Speech preview
- Speech-to-text input through the Android speech recognizer
- Command console
- Web search shortcut
- Android file picker shortcut
- Quick-access cards for coding and app workflow placeholders

## Important current limitations
This is a working **interface prototype**, not a fully connected AI assistant yet.
Typed commands currently receive a clear local placeholder response. No Gemini/OpenAI API is connected.
Male/Female are persona presets using Android device TTS pitch adjustments; they are not newly trained original voices.
Voice quality, offline availability and language support depend on the TTS/speech services installed on the phone.
The speech recognizer may use an online service and may request network access through that service.

## Build
1. Open this folder in Android Studio.
2. Use JDK 17.
3. Allow Gradle sync to finish.
4. Build > Build Bundle(s) / APK(s) > Build APK(s).
5. Install the debug APK on your Android phone.

## Build with GitHub Actions
Create `.github/workflows/android.yml` using the workflow supplied separately in this ZIP.
Push the project to a GitHub repository, then open Actions and run the workflow.
Download the `KAI-AI-debug-apk` artifact after a successful run.

## Test
- Launch KAI AI and check the animated core.
- Tap MALE / ALPHA, then FEMALE / NOVA, and test voice output by sending a command.
- Tap VOICE INPUT and speak a short phrase.
- Try WEB SEARCH and FILES.
- Turn off internet and test local UI/TTS; actual offline speech depends on downloaded device voice packs.
