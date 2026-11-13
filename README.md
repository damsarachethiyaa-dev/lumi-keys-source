# Lumi Keys

An Android AI keyboard (package `com.novakeys.app`) in AMOLED black, built to look and behave like Gboard.

## Download

Get the APK from the [latest release](../../releases/latest), open it on your phone and allow installing from your
browser or file manager. Then open **Lumi Keys** and follow **Setup** (turn it on, then switch to it).

## Features

**Typing**
- Gboard-style layout and colours, typing animations (keys sink, glow and spring back), adjustable vibration
- Word suggestions, next-word predictions, optional autocorrect (undo with Delete), glide typing
- Key correction for taps near a key's edge, no stray letters from a rolling thumb
- Learns your words, phrases and names on the phone only (never in password or private boxes)
- Hold a key for accents and numbers, swipe Delete to erase words, slide on space to move the cursor,
  hold Delete to delete whole words, hold space to switch keyboards
- Settings from Gboard: number row (and for passwords), auto-capitalization, auto-space, key pop-up, glide trail,
  touch & hold duration, no offensive words in suggestions, keyboard height

**Sinhala**
- Singlish with Helakuru's rules (`kohomadha` → කොහොමද) and the Wijesekara layout
- Sinhala suggestions from about 25,000 words, choosing English or Sinhala for each word automatically

**Clipboard and screenshots** (like Gboard)
- What you copy, and phone numbers, emails and links inside it, wait as chips above the keys; Undo chip
- Your newest screenshot as a chip, pasted as an image where the app accepts images (needs photos access)
- Clipboard panel: Recent and Pinned, hold a card to Paste, Pin or Delete; kept for an hour, pins for good

**More**
- Emoji panel with smart search (everyday words, Singlish, typos) and emoji suggestions while typing
- Text editing panel: arrows, Select, line start/end, Select all, Cut, Copy, Paste
- AI tools with your own Gemini, Groq, DeepSeek or Claude key (entered in the app, kept on the phone):
  Reply, Rewrite, Fix mistakes, Translate (including Sinhala ⇄ English), Meaning, Ask AI, Memory

## Website

Live at **https://damsarachethiyaa-dev.github.io/lumi-keys/**. The 3D landing page lives in `docs/` (plain HTML, CSS and three.js from a CDN, no build step). Open
`docs/index.html` through any static server. GitHub Pages serves the folder from the `main` branch.

## Build

```
gradlew.bat assembleRelease
```

Set `sdk.dir` in `local.properties` to your Android SDK. Release builds are signed with the local debug keystore
(`~/.android/debug.keystore`) so they update debug installs in place; use your own key for a public store.

## Credits

English word list: FrequencyWords by Hermit Dave (CC BY-SA 4.0). Sinhala word counts from Sinhala Wikipedia
(CC BY-SA 4.0). See `design/WORDLIST-LICENSE.txt`.
