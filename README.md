# Lumi Keys

An Android AI keyboard (package `com.novakeys.app`), styled like Gboard.

- Gboard-style layout, AMOLED black theme, typing animations and adjustable vibration
- Autocorrect, word suggestions, next-word predictions and glide typing
- Learns your words, phrases and names on the phone only (never in password or private boxes)
- Emoji panel with search, clipboard, number row, keyboard height
- Sinhala: Singlish (Helakuru-style phonetic rules) and Wijesekara, with Sinhala word suggestions and automatic English/Sinhala per word
- AI tools (Reply, Rewrite, Fix mistakes, Translate incl. Sinhala ⇄ English) with your own Gemini, Groq, DeepSeek or Claude key, entered in the app

## Build

```
gradlew.bat assembleDebug
```

Set `sdk.dir` in `local.properties` to your Android SDK. The APK is in `app/build/outputs/apk/debug/`.

## Credits

English word list: FrequencyWords by Hermit Dave, CC BY-SA 4.0 (see `design/WORDLIST-LICENSE.txt`).
