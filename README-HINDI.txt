SKS AI Android Starter - मोबाइल से APK बनाने की गाइड
====================================================

यह पहला वास्तविक native Android APK starter है। इसमें Chat UI, Backend URL setting,
YouTube link intake, स्थानीय preference setting और opt-in Accessibility Service है।

अभी शामिल नहीं: पूरा AI backend, YouTube transcript/audio processing, Telegram file
download, screenshot/MediaProjection, voice wake word, image generation, autonomous
Termux execution. इन्हें अगले चरणों में सुरक्षित तरीके से जोड़ेंगे।

सुरक्षा:
- API key APK के अंदर कभी न डालें। AI के लिए सुरक्षित backend server चाहिए।
- Accessibility सेवा अभी स्क्रीन रिकॉर्ड/अपलोड नहीं करती। इसे Android Settings में
  उपयोगकर्ता स्वयं चालू करता है।
- अनजान ZIP/APK/स्क्रिप्ट को चलाने से पहले जाँचें।
- यह debug APK होगा; सार्वजनिक वितरण के लिए release signing चाहिए।

मोबाइल से APK:
1) https://github.com/new पर GitHub अकाउंट से लॉगिन करके SKS-AI नाम का repository बनाएँ।
2) ZIP extract करें। Android archive manager से सभी फाइलें निकालें।
3) GitHub repository में Add file > Upload files से सभी फाइलें अपलोड करें।
   .github नाम का hidden folder भी अपलोड होना चाहिए।
4) Commit changes करें।
5) Repository के Actions tab में जाएँ।
6) "Build SKS AI APK" workflow चुनें और Run workflow दबाएँ।
7) Run पूरा होने पर Artifacts में SKS-AI-debug-apk डाउनलोड करें।
8) ZIP extract करें, app-debug.apk पर tap करके इंस्टॉल करें।
9) Android अगर अनुमति माँगे तो इस स्रोत से Install unknown apps की अनुमति दें।

अगर Actions workflow न दिखे:
- .github/workflows/build-apk.yml path सही है जाँचें।
- Repository Settings > Actions में workflows enabled हों।
- Actions tab refresh करें।

पहली बार build में कुछ मिनट लग सकते हैं। GitHub Actions cloud build इस्तेमाल करता है;
आपके फोन पर Android SDK/Gradle डाउनलोड करने की जरूरत नहीं है।

अगला चरण: backend deploy करना और ऐप में सुरक्षित API connection जोड़ना।
