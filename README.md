# செங்காந்தள் மலர் மேலாண்மை — Android App Project

இந்த ZIP கோப்பில் முழுமையான Android Studio / GitHub Actions செயலித் திட்டம் (Project) உள்ளது.

## சிறப்பம்சங்கள்
- `AndroidManifest.xml` கோப்பில் தேவையற்ற அனுமதிகள் (Permissions) மற்றும் Receiver-கள் எதுவும் இல்லை (`INTERNET` மட்டும்).
- `MainActivity.java`-இல் WebView + `localStorage` + புகைப்படம் / PDF பதிவேற்ற ஆதரவு உள்ளது.
- `.github/workflows/build-apk.yml` மூலம் GitHub-இல் பதிவேற்றியவுடன் `app-debug.apk` தானாக உருவாகும்.

## APK உருவாக்கும் படிகள் (GitHub Actions)
1. இந்த ZIP கோப்பைப் பிரித்தெடுத்து (Extract), புதிய GitHub repository-இல் அனைத்துக் கோப்புகளையும் (`.github/workflows/build-apk.yml` உட்பட) பதிவேற்றவும்.
2. GitHub-இல் **Actions** தாவலைத் திறந்து **Build Senkanthal Android APK** run-ஐத் தேர்ந்தெடுக்கவும்.
3. பில்ட் முடிந்ததும் **Artifacts** பகுதியில் உள்ள **`senkanthal-app-debug-apk`** ZIP-ஐப் பதிவிறக்கவும்.
4. ZIP-ஐப் பிரித்தெடுத்து **`app-debug.apk`** கோப்பை நிறுவவும்.

⚠️ **பாதுகாப்பு குறிப்பு:** சோதனைக்காக (Debug APK) உருவாக்கப்பட்டதால் Play Protect எச்சரிக்கை காட்டலாம்; பாதுகாப்பை அணைக்காமல் காரணத்தைச் சரிபார்த்து, நிரந்தரப் பயன்பாட்டிற்கு Play Store / Signed Release APK முறையைப் பயன்படுத்தவும்.
