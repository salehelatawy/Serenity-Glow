[readme (1).md](https://github.com/user-attachments/files/35981663/readme.1.md)
&lt;div align=&quot;center&quot;&gt;

# Serenity Glow — تطبيق الاسترخاء والتلوين للكبار

**Color. Breathe. Unwind. | لوّن، تنفّس، واسترخِ.**

[](https://github.com/salehelatawy/Serenity-Glow)
[](https://github.com/salehelatawy/Serenity-Glow)
[](#)
[](#license)

&lt;br /&gt;

&lt;img src=&quot;./Gemini_Generated_Image_sjvxtqsjvxtqsjvx.jpeg&quot; alt=&quot;Serenity Glow — Adult Relaxation &amp; Coloring App&quot; width=&quot;460&quot; /&gt;

&lt;/div&gt;

---

## نبذة عن المشروع | Overview

**Serenity Glow** هو تطبيق مفتوح المصدر للاسترخاء والتلوين الرقمي للكبار، يجمع بين **التلوين الرقمي بفرش وخامات واقعية**، **مشغل أصوات الطبيعة الهادئة المدمج**، **الاقتباسات اليومية الملهمة**، و**تمارين التنفس الموجّهة** في واجهة واحدة هادئة بألوان الباستيل.

**Serenity Glow** is an open-source bilingual (Arabic RTL & English LTR) adult relaxation and digital coloring Android application built with **Kotlin** and **Gradle Kotlin DSL**. It brings together realistic brush textures, an integrated ambient soundscape player, daily motivational quotes, and guided breathing sessions in a calm, distraction-free pastel interface.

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
  - حفظ الأعمال في الملف الشخصي وتصدير اللوحات بدقة عالية بصيغة `PNG`.

### 2. الأصوات الهادئة ومازج الطبيعة | Ambient Sounds & Mixer
- مشغل صوتيات مدمج مباشرة أسفل لوحة التلوين دون مغادرة الرسمة، مع عرض الموجة الصوتية الحية والتحكم في مستوى الصوت.
- أصوات طبيعة وموسيقى هادئة (*مطر لطيف، عصافير الغابة، أمواج هادئة، أجراس التأمل، نغمة دافئة*) مع مازج طبقات مخصّص.

### 3. التأمل والاقتباسات اليومية | Meditate & Daily Quotes
- **بطاقة الاقتباس اليومي (`Inspiring Daily Quote`):** اقتباسات يومية إيجابية مع إمكانية التبديل وحفظ المفضلات.
- **تبويب التأمل (`Meditate`):** تمارين تنفس موجّهة بأنماط (*4-7-8 Relax*, *4-4-4-4 Box*, *5-5 Balance*).

### 4. استيراد الرسومات الخارجية | External Artwork Import
- دعم استيراد رسوماتك الخارجية بصيغة **SVG** أو **PNG** مباشرة من جهازك.

---

## هيكل التنقل | App Navigation

| التبويب / Tab | الوظيفة / Purpose |
| :--- | :--- |
| **Home (الرئيسية)** | متابعة آخر لوحة قيد التلوين، مكتبة الرسومات المختارة، واقتباس اليوم |
| **Color (التلوين)** | مساحة العمل الأساسية (اللوحة، الفرش، الألوان، مشغل الصوتيات، والاقتباس اليومي) |
| **Meditate (التأمل)** | تمارين تنفس واسترخاء بصرية مؤقتة |
| **Sound (الأصوات)** | مكتبة مقاطع الاسترخاء ومازج طبقات الطبيعة |
| **Profile (ملفي)** | معرض اللوحات المحفوظة، الاقتباسات المفضلة، تبديل اللغة، وإعدادات الاستيراد |

---

## هيكل المستودع | Repository Structure

```text
Serenity-Glow/
├── app/                                       # كود تطبيق الأندرويد (Kotlin) والموارد والواجهات
├── gradle/                                    # إعدادات Gradle Wrapper
├── public/assets/aistudio/                    # أصول وملفات المشروع
├── Gemini_Generated_Image_sjvxtqsjvxtqsjvx.jpeg # الصورة الإعلانية الرئيسية للتطبيق
├── .env.example                               # نموذج متغيرات البيئة (إن وُجدت)
├── .gitignore
├── build.gradle.kts                           # إعدادات البناء الرئيسية (Kotlin DSL)
├── gradle.properties                          # خصائص Gradle
├── gradlew                                    # أداة البناء عبر الطرفية (macOS / Linux)
├── metadata.json                              # بيانات تعريف المشروع
├── README.md                                  # ملف التعريف بالمستودع
└── settings.gradle.kts                        # إعدادات الوحدات والمستودعات
```

---

## التشغيل وبناء التطبيق | Getting Started

**المتطلبات | Prerequisites:**
- **Android Studio** (الإصدار الأحدث) + **JDK 17**

### 1. استنساخ المستودع | Clone the Repository
```bash
git clone https://github.com/salehelatawy/Serenity-Glow.git
cd Serenity-Glow
```

### 2. الفتح والبناء عبر Android Studio | Build with Android Studio
1. افتح **Android Studio** واختر `File > Open` ثم حدد مجلد `Serenity-Glow`.
2. انتظر اكتمال **Gradle Sync**.
3. لتشغيل التطبيق على هاتفك أو المحاكي، اضغط **Run (▶)**.
4. لاستخراج ملف **APK**:
   - `Build > Build Bundle(s) / APK(s) > Build APK(s)`
5. لاستخراج حزمة النشر **AAB** لمتجر Google Play:
   - `Build > Generate Signed Bundle / APK > Android App Bundle`

### 3. البناء عبر الطرفية | Build via Command Line (macOS / Linux)
```bash
chmod +x gradlew
./gradlew assembleDebug
```
ستجد ملف الـ APK الناتج في:
```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## دليل تجهيز الرسومات الخارجية | External Artwork Guidelines

لضمان عمل ميزة **القفل داخل الحدود (`Stay-in-Lines`)** و**الملء بلمسة (`Tap-to-Fill`)** بدقة:
- **صيغة SVG (الأفضل):** تكبير لا نهائي دون تشويش مع حدود مسارات واضحة ومغلقة 100%.
- **صيغة PNG بخلفية شفافة:** خطوط سوداء مغلقة تماماً دون فجوات لمنع تسرب اللون (`Color Bleeding`).

---

## المساهمة والترخيص | Contributing & License

المساهمات والاقتراحات مرحّب بها دائماً عبر فتح **Issue** أو إرسال **Pull Request** على [salehelatawy/Serenity-Glow](https://github.com/salehelatawy/Serenity-Glow).

هذا المشروع مفتوح المصدر ومتاح تحت رخصة **MIT**.
