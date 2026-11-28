VASANTH MIC - Android Starter with REAL local mic gain monitoring

இந்த build-ல் உண்மையான audio processing சேர்க்கப்பட்டுள்ளது:
- Android AudioRecord மூலம் microphone PCM audio capture
- Digital gain slider (0x முதல் 4x வரை)
- AudioTrack மூலம் amplified mic audio-வை phone-ன் selected output-ல் கேட்கலாம்
- Foreground notification உடன் mic monitoring

பயன்படுத்த:
1. App திறந்து Microphone permission அனுமதிக்கவும்.
2. Headphone இணைக்கவும். Speaker-ல் இயக்கினால் feedback/சத்தம் திரும்ப மைக்குள் செல்லலாம்.
3. START BACKGROUND SERVICE அழுத்தவும்.
4. Mic-ல் பேசும்போது headphone-ல் boosted sound கேட்கும்.
5. Slider மூலம் gain மாற்றவும்; STOP SERVICE அழுத்தி நிறுத்தவும்.

முக்கிய வரம்புகள்:
- இது local monitoring மட்டுமே. WhatsApp / Instagram / Free Fire / Discord-க்கு virtual microphone input ஆக அனுப்பாது.
- 4x gain சத்தத்தையும் background noise-யையும் அதிகரிக்கலாம்; clipping/distortion ஏற்படலாம்.
- Voice changer, EQ bands, noise gate, echo, soundboard இன்னும் இணைக்கப்படவில்லை.
- Android version/device policy காரணமாக foreground microphone service தொடங்கும் விதம் மாறலாம்.
- உண்மையான device testing அவசியம்.

Build:
Android Studio-வில் project folder திறந்து Gradle Sync செய்து Build > Build APK(s).
APK: app/build/outputs/apk/debug/app-debug.apk
