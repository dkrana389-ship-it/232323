# Glass Call

Premium glassmorphism incoming-call screen for Android (Kotlin + Jetpack Compose).

## Kya hai
- Incoming / Connected / Ended, teeno states glass design mein
- Android 12+ par wallpaper system blur hota hai (`setBackgroundBlurRadius`); purane phones par soft gradient
- Mute, Keypad (DTMF), Speaker, End call
- Ended screen par duration, start time, call type; Message aur Call back buttons
- Contacts permission dene par contact ka naam aur photo dikhta hai

## APK banane ka tarika (GitHub Actions)
1. GitHub par naya repository banayein.
2. Is ZIP ke andar ki saari files (hidden `.github` folder samet) repository mein upload/push karein.
3. Repository ke **Actions** tab mein **Build APK** workflow chalegi (ya "Run workflow" dabayein).
4. Workflow khatam hone par run page ke neeche **Artifacts** mein `GlassCall-debug-apk` download karein.
5. ZIP ke andar `app-debug.apk` milegi, use phone mein install karein.

## Phone par setup
1. App kholein, **Allow permissions** dabayein (Phone, Contacts, Notifications).
2. **Set as default phone app** dabayein aur Glass Call chunein.
   Android sirf default phone app ko custom call screen dikhane deta hai.
3. **Preview call screen** se bina asli call ke design dekh sakte hain.

## Dhyan dein
- Default phone app badalne par aapka purana dialer replace ho jaata hai. App mein sirf basic dial pad hai
  (call log / contacts list nahi). Wapas jaane ke liye: Settings > Apps > Default apps > Phone app.
- Blur effect sirf Android 12+ aur jahan "window blur" enabled ho wahin dikhega.
- Is project ko abhi tak kisi device par test nahi kiya gaya; pehli build mein koi error aaye to Actions ka log bhej dein.
