# ALITA AI – Stage 1

Real Android app (Kotlin + Jetpack Compose). Version 0.1.0.

## APK banane ka tareeqa (GitHub Actions)
1. Is folder ko GitHub repo mein push karein (Termux mein: `git init && git add . && git commit -m "ALITA" && git push`).
2. GitHub -> Actions -> "Build ALITA APK" chalne dein (push par khud chalta hai).
3. Run khulne par neeche **Artifacts -> ALITA-APK** download karein, zip kholein, `app-debug.apk` install karein.

Local build (agar Android SDK + Gradle 8.7 + JDK 17 hon): `gradle assembleDebug`.

## Stage 1 mein kya kaam karta hai
- Home: mic dabakar bolna (Android speech recognition) -> Gemini jawab -> awaaz (ElevenLabs, warna phone ki awaaz). Status: Sun rahi hoon / Soch rahi hoon / Bol rahi hoon. Dobara tap karne par rukta hai.
- Chat: Gemini se text baat-cheet.
- Settings: naam (Sir/Boss/Sanwal), Standard/Advanced model, Gemini + ElevenLabs keys, 3 owner numbers, owner details, sab save hote hain.
- Permissions: Microphone, Notification, Contacts, Phone, SMS ke asli runtime requests; Accessibility, Notification Access, Display over apps, Battery ke asli system screens kholte hain aur asli status dikhate hain.
- Yaaddasht: dekhna, badalna, hatana, naya likhna. "ALITA yaad karo ..." bolne par save hota hai. Gemini ko ye yaaddashtein milti hain.
- Namaz alarms: Fajr/Zuhr/Asr/Isha ka time chuno, on/off; roz notification aata hai, reboot ke baad dobara set hote hain. Time aap khud chunte hain.

## Abhi kaam NAHI karta (agle stages)
Call/SMS karna, WhatsApp/Telegram, apps kholna/song chalana, notifications padhna, owner numbers par baat, wake word, background listening, video editing, website/APK banana, camera. In ke liye permissions sirf maangi jaati hain.

## Honest note
Ye code is ZIP ke saath compile ya phone par test nahi kiya gaya. Pehli build mein koi error aaye to GitHub Actions ka log bhej dein, theek kar diya jayega.
