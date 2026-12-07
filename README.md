<div align="center">

# Serenity Glow — تطبيق الاسترخاء والتلوين للكبار

**Color. Breathe. Unwind. | لوّن، تنفّس، واسترخِ.**

[![Live Demo](https://img.shields.io/badge/Live%20Demo-%D8%AC%D8%B1%D9%91%D8%A8%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D9%85%D8%AA%D8%B5%D9%81%D8%AD-2E8B57?style=for-the-badge&logo=googlechrome&logoColor=white)](https://salehelatawy.github.io/Serenity-Glow/)
[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20Web-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/salehelatawy/Serenity-Glow)
[![Tech](https://img.shields.io/badge/Kotlin%20%7C%20HTML5-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://github.com/salehelatawy/Serenity-Glow)
[![Languages](https://img.shields.io/badge/Languages-Arabic%20%7C%20English-E9A27A?style=for-the-badge)](#)
[![License: MIT](https://img.shields.io/badge/License-MIT-6D9DC5?style=for-the-badge)](#المساهمة-والترخيص--contributing--license)

### [جرّب التطبيق الآن على المتصفح | Try Live Demo](https://salehelatawy.github.io/Serenity-Glow/)

<br />

<img src="./Gemini_Generated_Image_sjvxtqsjvxtqsjvx.jpeg" alt="Serenity Glow — Adult Relaxation & Coloring App" width="460" />

</div>

---

## نبذة عن المشروع | Overview

**Serenity Glow** هو تطبيق مفتوح المصدر للاسترخاء والتلوين الرقمي للكبار، يجمع بين **التلوين الرقمي بفرش وخامات واقعية**، **مشغل أصوات الطبيعة الهادئة المدمج**، **الاقتباسات اليومية الملهمة**، و**تمارين التنفس الموجّهة** في واجهة واحدة مريحة للعين بألوان الباستيل.

**Serenity Glow** is an open-source bilingual (Arabic RTL & English LTR) adult relaxation and digital coloring application built for **Android (Kotlin + Gradle Kotlin DSL)** and **Web (HTML5 Canvas + Web Audio API)**. It combines realistic brush textures, an integrated ambient soundscape player, daily motivational quotes, and guided breathing in one low-distraction pastel workspace.

---

## الميزات الرئيسية | Key Features

### 1. محرك التلوين والخامات | Coloring Engine & Brushes
- **3 أوضاع تلوين | 3 Coloring Modes:**
  - **داخل الحدود (`Stay-in-Lines`):** قفل ذكي تلقائي داخل حدود المنطقة المغلقة بمجرد اللمس، لتلوين مريح بالفرش الواقعية دون الخروج عن الخطوط.
  - **الملء بلمسة واحدة (`Tap-to-Fill`):** تعبئة فورية للمساحات المغلقة مع ملمس ورقي ناعم.
  - **التلوين الحر (`Freehand`):** تلوين وتظليل حر فوق كامل اللوحة.
- **4 فرش وخامات واقعية + ممحاة | 4 Realistic Brushes + Eraser:**

| الأداة / Brush | التأثير البصري / Visual Feel | عناصر التحكم / Controls |
| :--- | :--- | :--- |
| **ألوان خشب (Colored Pencil)** | خطوط حبيبية تُظهر ملمس الورق الطبيعي وتزداد كثافتها بالتمرير | الحجم، الشفافية، ملمس الورق |
| **ألوان مائية (Watercolor)** | شفافية عالية وحواف ناعمة وتداخل لوني متدرج | الحجم، نسبة الماء |
| **ألوان زيتية (Oil Paint)** | تغطية كثيفة مع بروز ضربات الفرشاة ومزج الألوان المجاورة | الحجم، كثافة المزج (Smudge) |
| **قلم ماركر (Soft Marker)** | لون ناعم ومتجانس ممتاز للتفاصيل الدقيقة | الحجم، الشفافية |
| **ممحاة (Eraser)** | مسح دقيق داخل الحدود أو بحرية كاملة | الحجم |

- **أدوات مساعدة | Studio Helpers:**
  - لوحات ألوان متناسقة جاهزة (*Serenity Pastel, Meadow Nature, Warm Sunset, Twilight Calm*).
  - عجلة ألوان مخصّصة (`Color Picker`) وقطارة لسحب الألوان من اللوحة (`Eyedropper`).
  - التكبير والتحريك بإصبعين (`Pinch-to-Zoom & Pan`) والتراجع والإعادة (`Undo / Redo`).
  - وضع التركيز (`Focus Mode`) لإخفاء البطاقات السفلية وتوسيع مساحة التلوين.
  - حفظ الأعمال في الملف الشخصي وتصدير اللوحات بدقة عالية بصيغة `PNG` مباشرة إلى المعرض (`Pictures/SerenityGlow`).

### 2. الأصوات الهادئة ومازج الطبيعة | Ambient Sounds & Mixer
- مشغل صوتيات مدمج مباشرة أسفل لوحة التلوين دون مغادرة الرسمة، مع عرض الموجة الصوتية الحية والتحكم في مستوى الصوت.
- محرك صوتي مولّد فورياً عبر `Web Audio API` (دون ملفات صوتية ضخمة) مع مازج طبقات مخصّص (*مطر لطيف، عصافير الغابة، أمواج هادئة، أجراس التأمل، نغمة دافئة*).

### 3. التأمل والاقتباسات اليومية | Meditate & Daily Quotes
- **بطاقة الاقتباس اليومي (`Inspiring Daily Quote`):** اقتباسات يومية إيجابية مع إمكانية التبديل وحفظ المفضلات.
- **تبويب التأمل (`Meditate`):** تمارين تنفس موجّهة تفاعلية بأنماط (*4-7-8 Relax*, *4-4-4-4 Box*, *5-5 Balance*) ومدد اختيارية (1 / 3 / 5 دقائق).

### 4. استيراد الرسومات الخارجية | External Artwork Import
- دعم استيراد رسوماتك الخارجية بصيغة **SVG** أو **PNG** مباشرة من ذاكرة الهاتف أو الكمبيوتر.

---

## هيكل التنقل | App Navigation

| التبويب / Tab | الوظيفة / Purpose |
| :--- | :--- |
| **Home (الرئيسية)** | متابعة آخر لوحة قيد التلوين، مكتبة الرسومات المختارة، واقتباس اليوم |
| **Color (التلوين)** | مساحة العمل الأساسية (اللوحة، الفرش، الألوان، مشغل الصوتيات، والاقتباس اليومي) |
| **Meditate (التأمل)** | تمارين تنفس واسترخاء بصرية مؤقتة |
| **Sound (الأصوات)** | مكتبة مقاطع الاسترخاء ومازج طبقات الطبيعة المخصّص |
| **Profile (ملفي)** | معرض اللوحات المحفوظة، الاقتباسات المفضلة، تبديل اللغة، وإعدادات الاستيراد |

---

## هيكل المستودع | Repository Structure

```text
Serenity-Glow/
├── app/                                         # كود تطبيق الأندرويد (Kotlin) والموارد والواجهات
│   └── src/main/
│       ├── AndroidManifest.xml                  # صلاحيات التطبيق وإعدادات التشغيل
│       ├── assets/index.html                    # تطبيق الويب الكامل (HTML5 Canvas + Web Audio)
│       ├── java/com/serenityglow/app/
│       │   └── MainActivity.kt                  # WebView + File Chooser + MediaStore PNG Export
│       └── res/                                 # الموارد والأيقونات والنصوص العربية والإنجليزية
├── gradle/                                      # إعدادات Gradle Wrapper
├── public/assets/aistudio/                      # أصول وملفات المشروع
├── Gemini_Generated_Image_sjvxtqsjvxtqsjvx.jpeg # الصورة الإعلانية الرئيسية للتطبيق
├── .env.example                                 # نموذج متغيرات البيئة (إن وُجدت)
├── .gitignore
├── build.gradle.kts                             # إعدادات البناء الرئيسية (Kotlin DSL)
├── gradle.properties                            # خصائص Gradle
├── gradlew                                      # أداة البناء عبر الطرفية (macOS / Linux)
├── metadata.json                                # بيانات تعريف المشروع
├── README.md                                    # دليل المشروع الكامل
└── settings.gradle.kts                          # إعدادات الوحدات والمستودعات
```

---

## دليل التشغيل والبناء الكامل | Setup & Build Guide

### المتطلبات | Prerequisites
- **Android Studio** (الإصدار الأحدث)
- **JDK 17**
- متصفح حديث (لتجربة نسخة الويب مباشرة)

---

### 1. استنساخ المستودع | Clone the Repository
```bash
git clone [https://github.com/salehelatawy/Serenity-Glow.git](https://github.com/salehelatawy/Serenity-Glow.git)
cd Serenity-Glow
```

### 2. التشغيل والبناء عبر Android Studio | Run & Build in Android Studio
1. افتح **Android Studio** واختر `File > Open` ثم حدد مجلد `Serenity-Glow`.
2. انتظر اكتمال **Gradle Sync** تلقائياً.
3. لتجربة التطبيق على هاتفك أو المحاكي: اضغط **Run (▶)**.
4. لاستخراج ملف **APK** للتثبيت على هواتف أندرويد:
   - `Build > Build Bundle(s) / APK(s) > Build APK(s)`
5. لاستخراج حزمة **AAB** للنشر على متجر **Google Play**:
   - عدّل `applicationId` في ملف إعدادات التطبيق إلى معرّفك الخاص.
   - اختر `Build > Generate Signed Bundle / APK > Android App Bundle`.

### 3. البناء عبر الطرفية (macOS / Linux) | Build via CLI
```bash
# إعطاء صلاحية التنفيذ لملف gradlew
chmod +x gradlew

# بناء نسخة تجريبية (Debug APK)
./gradlew assembleDebug

# بناء نسخة إصدار (Release APK)
./gradlew assembleRelease

# بناء حزمة Google Play (AAB)
./gradlew bundleRelease
```

مسار ملف الـ APK الناتج بعد البناء:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### 4. تشغيل نسخة الويب محلياً | Run Web Version Locally
```bash
# فتح الملف مباشرة أو تشغيل خادم محلي بسيط عبر Python
cd app/src/main/assets
python3 -m http.server 8080
```
ثم افتح المتصفح على الرابط:
```text
http://localhost:8080
```

---

## دليل تجهيز الرسومات الخارجية | External Artwork Guidelines

لضمان عمل ميزة **القفل داخل الحدود (`Stay-in-Lines`)** و**الملء بلمسة (`Tap-to-Fill`)** بدقة 100%:
- **صيغة SVG (الخيار الأفضل):** تسمح بالتكبير اللانهائي دون تشويش، مع خطوط داكنة واضحة ومسارات مغلقة بالكامل.
- **صيغة PNG بخلفية شفافة:** يجب أن تكون الخطوط سوداء/داكنة ومغلقة تماماً دون فجوات لمنع تسرب اللون (`Color Bleeding`) بين المساحات.

---

## التقنيات المستخدمة | Tech Stack

- **Android:** Kotlin, AndroidX AppCompat, WebView, Activity Result API (Native PNG/SVG File Picker), Android MediaStore API.
- **Web Core:** HTML5 Multi-layer Canvas Engine, Vanilla JavaScript, Tailwind CSS, Web Audio API.
- **Fonts:** Cairo (Arabic), Inter (English), Playfair Display (Display Serif).

---

## المساهمة والترخيص | Contributing & License

المساهمات والاقتراحات مرحّب بها دائماً عبر فتح **Issue** أو إرسال **Pull Request** على مستودع [salehelatawy/Serenity-Glow](https://github.com/salehelatawy/Serenity-Glow).

هذا المشروع مفتوح المصدر ومتاح تحت رخصة **MIT**.
