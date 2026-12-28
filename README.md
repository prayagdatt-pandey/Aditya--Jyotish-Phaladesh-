# आदित्य ज्योतिष फलादेश

हिंदी Android ऐप — ऑफलाइन जन्मकुंडली एवं वैदिक ज्योतिष गणना।

## इस संस्करण में जोड़ा गया
- Android WebView आधारित हिंदी ऐप और मोबाइल-अनुकूल नेवीगेशन।
- जन्म प्रोफाइल स्थानीय मोबाइल स्टोरेज में सुरक्षित, लोड और हटाने की सुविधा।
- Ephemera ग्रह-गणना लाइब्रेरी (MIT) का Android/JNI आधारित एकीकरण।
- स्थानीय जन्म समय और समय क्षेत्र से UT/Julian Day रूपांतरण।
- लाहिड़ी अयनांश के आधार पर निरयन ग्रह स्थिति; सूर्य, चन्द्र, मंगल, बुध, गुरु, शुक्र, शनि, राहु और केतु।
- लग्न/MC, राशि-आधारित Whole Sign भाव, ग्रहों का भाव-स्थान।
- चन्द्रमा के नक्षत्र से विंशोत्तरी महादशा शेष, महादशा और अंतर्दशा तालिका।
- रिपोर्ट स्क्रीन और प्रिंट/PDF संवाद का विकल्प।

## गणना सेटिंग
- Ephemeris: Ephemera 1.3.0 (MIT; built-in planetary series, DE440-derived).
- Ayanamsa: Lahiri.
- Zodiac: sidereal/nirayana.
- House display: Whole Sign.
- Lunar node: mean node; Ketu is 180° opposite Rahu.
- Planet positions are calculated locally; internet is not needed after APK installation.

## अभी बाकी मॉड्यूल
गोचर तुलना, शनि-गुरु-मंगल आधारित विवाह-योग सूत्र, योग/दोष नियम, विस्तृत स्वचालित फलादेश और अंतिम ज्योतिषीय परीक्षण अभी इस बिल्ड में पूरे नहीं हैं। इन्हें सक्रिय करने से पहले पराशरी/जैमिनी आदि में प्रयुक्त प्रत्येक नियम और orb/दृष्टि/गणना पद्धति को स्पष्ट कर के नमूना कुंडलियों से जाँचना आवश्यक है। इस संस्करण को अभी पूर्ण अंतिम फलादेश सॉफ्टवेयर न समझें।

## APK बनाना
GitHub Actions → **Build Android APK** → सफल run → **Artifacts** → `Aditya-Jyotish-Phaladesh-debug-apk` डाउनलोड करें। यह debug APK है, release-signed APK नहीं।

## लाइसेंस
ऐप का मौजूदा LICENSE GPL-3.0 है। Ephemera dependency MIT लाइसेंस के अंतर्गत है; उसके copyright/license notice को बनाए रखें।
