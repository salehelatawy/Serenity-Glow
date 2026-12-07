package com.example.data

import com.example.model.AppLang
import com.example.model.ArtworkItem
import com.example.model.BilingualText
import com.example.model.BreathPattern
import com.example.model.BreathPhase
import com.example.model.BreathStep
import com.example.model.ColorPalette
import com.example.model.MixerChannel
import com.example.model.QuoteItem
import com.example.model.SoundMixLevels
import com.example.model.SoundTrack

data class SerenityStrings(
    val headerSubtitle: String,
    val langBtn: String,
    val tabHome: String,
    val tabColor: String,
    val tabMeditate: String,
    val tabSound: String,
    val tabProfile: String,
    val focusEnter: String,
    val focusExit: String,
    val paletteLabel: String,
    val modeStay: String,
    val modeFill: String,
    val modeFree: String,
    val modePan: String,
    val modeEyedropper: String,
    val brushPencil: String,
    val brushWatercolor: String,
    val brushOil: String,
    val brushMarker: String,
    val brushEraser: String,
    val lblSize: String,
    val lblOpacity: String,
    val lblWater: String,
    val lblSmudge: String,
    val paperTexture: String,
    val clearCanvas: String,
    val importBtn: String,
    val ambientHeading: String,
    val calmFlow: String,
    val quoteHeading: String,
    val homeContinueTitle: String,
    val homeContinueBadge: String,
    val homeResumeBtn: String,
    val homeLibraryTitle: String,
    val homeImportLink: String,
    val homeQuoteHeading: String,
    val medTitle: String,
    val medSubtitle: String,
    val breathStart: String,
    val breathStop: String,
    val breathReady: String,
    val breathInhale: String,
    val breathHold: String,
    val breathExhale: String,
    val minSuffix: String,
    val soundLibTitle: String,
    val soundLibSub: String,
    val soundStopAll: String,
    val mixerHeading: String,
    val mixerSub: String,
    val profileGalleryTitle: String,
    val profileGalleryEmpty: String,
    val profileFavQuotesTitle: String,
    val profileFavQuotesEmpty: String,
    val profileSettingsTitle: String,
    val lblSettingLang: String,
    val profileLangToggle: String,
    val importGuideTitle: String,
    val importGuideBody: String,
    val importGuideBtn: String,
    val toastSaved: String,
    val toastExported: String,
    val toastExportErr: String,
    val toastCleared: String,
    val toastImported: String,
    val toastImportErr: String,
    val toastEyedropper: String,
    val toastFavAdded: String,
    val toastFavRemoved: String,
    val btnOpen: String,
    val btnDownload: String,
    val btnDelete: String,
    val regionsLabel: String,
    val customArtwork: String,
    val colorPickerTitle: String,
    val colorPickerApply: String,
    val colorPickerCancel: String,
    val hueLabel: String,
    val satLabel: String,
    val valLabel: String
)

object SerenityCatalog {

    val stringsAr = SerenityStrings(
        headerSubtitle = "مساحة هادئة للتلوين والاسترخاء",
        langBtn = "EN",
        tabHome = "الرئيسية",
        tabColor = "التلوين",
        tabMeditate = "التأمل",
        tabSound = "الأصوات",
        tabProfile = "ملفي",
        focusEnter = "وضع التركيز",
        focusExit = "عرض الكل",
        paletteLabel = "اللوحة:",
        modeStay = "داخل الحدود",
        modeFill = "ملء بلمسة",
        modeFree = "تلوين حر",
        modePan = "تحريك وتكبير",
        modeEyedropper = "قطارة اللون",
        brushPencil = "خشب",
        brushWatercolor = "مائي",
        brushOil = "زيتي",
        brushMarker = "ماركر",
        brushEraser = "ممحاة",
        lblSize = "الحجم",
        lblOpacity = "الشفافية",
        lblWater = "الماء",
        lblSmudge = "المزج",
        paperTexture = "ملمس الورق الطبيعي",
        clearCanvas = "مسح اللوحة",
        importBtn = "استيراد PNG / SVG",
        ambientHeading = "الأصوات الهادئة",
        calmFlow = "تدفق هادئ",
        quoteHeading = "اقتباس اليوم الملهم",
        homeContinueTitle = "تابع لوحتك الأخيرة",
        homeContinueBadge = "قيد التلوين",
        homeResumeBtn = "متابعة التلوين",
        homeLibraryTitle = "مكتبة الرسومات المختارة",
        homeImportLink = "+ أضف رسمة خارجية",
        homeQuoteHeading = "رسالة هدوء لليوم",
        medTitle = "جلسة تنفس واسترخاء",
        medSubtitle = "خذ دقائق قصيرة لتهدئة الذهن قبل أو أثناء التلوين",
        breathStart = "ابدأ الجلسة",
        breathStop = "إيقاف",
        breathReady = "استعد",
        breathInhale = "شهيق",
        breathHold = "حبس",
        breathExhale = "زفير",
        minSuffix = "دقيقة",
        soundLibTitle = "مكتبة الأصوات الهادئة",
        soundLibSub = "أصوات طبيعة وموسيقى مولّدة فورياً دون انقطاع",
        soundStopAll = "إيقاف الصوت",
        mixerHeading = "مازج الأصوات المخصص",
        mixerSub = "امزج طبقات الطبيعة حسب راحتك أثناء التلوين",
        profileGalleryTitle = "لوحاتي المحفوظة",
        profileGalleryEmpty = "لم تحفظ أي لوحة بعد. اضغط على أيقونة الحفظ في شاشة التلوين لإضافة عملك هنا.",
        profileFavQuotesTitle = "الاقتباسات المفضلة",
        profileFavQuotesEmpty = "اضغط على القلب في بطاقة الاقتباس لحفظ الجمل التي تلهمك.",
        profileSettingsTitle = "الإعدادات والرسومات الخارجية",
        lblSettingLang = "لغة التطبيق (عربي / إنجليزي)",
        profileLangToggle = "التبديل إلى English",
        importGuideTitle = "شرط تجهيز الرسومات الخارجية",
        importGuideBody = "يدعم التطبيق استيراد رسوماتك بصيغة SVG (الأفضل للتكبير اللانهائي ودقة الحدود 100%) أو PNG بخلفية شفافة وخطوط سوداء مغلقة تماماً لتجنب تسرب الألوان.",
        importGuideBtn = "اختيار ملف رسمة (PNG / SVG)",
        toastSaved = "تم حفظ اللوحة في ملفك الشخصي",
        toastExported = "تم تصدير الصورة بدقة عالية (PNG)",
        toastExportErr = "تعذر تصدير الصورة، حاول مرة أخرى",
        toastCleared = "تم مسح الألوان بنجاح",
        toastImported = "تم استيراد الرسمة وتجهيز الحدود الذكية",
        toastImportErr = "يرجى اختيار ملف PNG أو SVG صالح",
        toastEyedropper = "تم سحب اللون بنجاح",
        toastFavAdded = "أُضيف الاقتباس إلى المفضلة",
        toastFavRemoved = "أُزيل الاقتباس من المفضلة",
        btnOpen = "فتح",
        btnDownload = "تصدير",
        btnDelete = "حذف",
        regionsLabel = "لوحة فيكتور مغلقة الحدود",
        customArtwork = "رسمة مستوردة",
        colorPickerTitle = "اختيار لون مخصص",
        colorPickerApply = "تطبيق اللون",
        colorPickerCancel = "إلغاء",
        hueLabel = "الدرجة",
        satLabel = "التشبع",
        valLabel = "الإضاءة"
    )

    val stringsEn = SerenityStrings(
        headerSubtitle = "A calm space to color & unwind",
        langBtn = "عربي",
        tabHome = "Home",
        tabColor = "Color",
        tabMeditate = "Meditate",
        tabSound = "Sound",
        tabProfile = "Profile",
        focusEnter = "Start Coloring",
        focusExit = "Show All",
        paletteLabel = "Palette:",
        modeStay = "Stay-in-Lines",
        modeFill = "Tap-to-Fill",
        modeFree = "Freehand",
        modePan = "Pan & Zoom",
        modeEyedropper = "Eyedropper",
        brushPencil = "Pencil",
        brushWatercolor = "Water",
        brushOil = "Oil",
        brushMarker = "Marker",
        brushEraser = "Eraser",
        lblSize = "Size",
        lblOpacity = "Opacity",
        lblWater = "Water",
        lblSmudge = "Smudge",
        paperTexture = "Natural Paper Grain",
        clearCanvas = "Clear",
        importBtn = "Import PNG / SVG",
        ambientHeading = "Ambient Sounds",
        calmFlow = "Calm Flow",
        quoteHeading = "Inspiring Daily Quote",
        homeContinueTitle = "Continue Last Artwork",
        homeContinueBadge = "In Progress",
        homeResumeBtn = "Resume Coloring",
        homeLibraryTitle = "Curated Coloring Library",
        homeImportLink = "+ Import External Art",
        homeQuoteHeading = "Daily Calm Reflection",
        medTitle = "Guided Breathing Session",
        medSubtitle = "Take a few quiet minutes to slow down before or during coloring",
        breathStart = "Start Session",
        breathStop = "Stop",
        breathReady = "Ready",
        breathInhale = "Inhale",
        breathHold = "Hold",
        breathExhale = "Exhale",
        minSuffix = "min",
        soundLibTitle = "Ambient Sound Library",
        soundLibSub = "Real-time synthesized nature & calming soundscapes",
        soundStopAll = "Mute All",
        mixerHeading = "Custom Soundscape Mixer",
        mixerSub = "Blend gentle nature layers while you color",
        profileGalleryTitle = "My Saved Artworks",
        profileGalleryEmpty = "No saved artworks yet. Tap the save icon on the coloring canvas to keep your finished pieces here.",
        profileFavQuotesTitle = "Favorite Quotes",
        profileFavQuotesEmpty = "Tap the heart icon on any daily quote to save it here.",
        profileSettingsTitle = "Settings & External Artwork",
        lblSettingLang = "App Language (Arabic / English)",
        profileLangToggle = "Switch to العربية",
        importGuideTitle = "External Artwork Format Guide",
        importGuideBody = "Import your own drawings as SVG vectors (best for crisp region boundaries) or transparent-background PNG with fully closed black outlines to prevent color bleeding.",
        importGuideBtn = "Choose Artwork File (PNG / SVG)",
        toastSaved = "Artwork saved to your Profile",
        toastExported = "Exported high-resolution PNG to Gallery",
        toastExportErr = "Could not export PNG, please try again",
        toastCleared = "Canvas colors cleared",
        toastImported = "Artwork imported with smart boundary detection",
        toastImportErr = "Please choose a valid PNG or SVG file",
        toastEyedropper = "Color picked from canvas",
        toastFavAdded = "Quote added to favorites",
        toastFavRemoved = "Quote removed from favorites",
        btnOpen = "Open",
        btnDownload = "Export",
        btnDelete = "Delete",
        regionsLabel = "Closed-boundary vector art",
        customArtwork = "Imported Artwork",
        colorPickerTitle = "Custom Color",
        colorPickerApply = "Apply Color",
        colorPickerCancel = "Cancel",
        hueLabel = "Hue",
        satLabel = "Saturation",
        valLabel = "Brightness"
    )

    fun strings(lang: AppLang): SerenityStrings = if (lang == AppLang.AR) stringsAr else stringsEn

    val palettes: List<ColorPalette> = listOf(
        ColorPalette(
            id = "pastel",
            name = BilingualText("باستيل هادئ", "Serenity Pastel"),
            colors = listOf(
                0xFFB8AEDBL, 0xFF9DC4A8L, 0xFFA7D3D9L, 0xFF99BEE0L, 0xFFF3DEA6L,
                0xFFF1C1A0L, 0xFFE8B4BCL, 0xFFD4C5B9L, 0xFF7D9EC0L, 0xFF6E9A7EL
            )
        ),
        ColorPalette(
            id = "meadow",
            name = BilingualText("ألوان الطبيعة", "Meadow Nature"),
            colors = listOf(
                0xFF5F8D6BL, 0xFF88B486L, 0xFFBDD6A7L, 0xFFE6D690L, 0xFFD9A760L,
                0xFFA47551L, 0xFF7FA9B8L, 0xFF527885L, 0xFFD68C7EL, 0xFFF4E9CDL
            )
        ),
        ColorPalette(
            id = "warm",
            name = BilingualText("درجات دافئة", "Warm Sunset"),
            colors = listOf(
                0xFFD97D6AL, 0xFFE8A283L, 0xFFF2C59BL, 0xFFF6DFB0L, 0xFFC9899CL,
                0xFF9E6F88L, 0xFF8C5B6EL, 0xFFB56B55L, 0xFFE0B589L, 0xFF755B69L
            )
        ),
        ColorPalette(
            id = "twilight",
            name = BilingualText("أمسية هادئة", "Twilight Calm"),
            colors = listOf(
                0xFF5C6F91L, 0xFF7E91B8L, 0xFFA3B4D6L, 0xFFC8D4EAL, 0xFF8C7AA9L,
                0xFFB39DDBL, 0xFF78A6A1L, 0xFFA6CFCBL, 0xFFD9B8C4L, 0xFF4A5770L
            )
        )
    )

    val quotes: List<QuoteItem> = listOf(
        QuoteItem(
            id = "q1",
            text = BilingualText(
                "«تَنفّس السلام، وأطلق التوتر؛ دع كل لحظة تتفتح برفق.»",
                "\"Breathe in peace, exhale tension. Let each moment unfold gently.\""
            ),
            author = BilingualText("سيرينيتي جلو", "Anonymous")
        ),
        QuoteItem(
            id = "q2",
            text = BilingualText(
                "«الهدوء ليس غياب العاصفة، بل أن تجد السكينة في تفاصيل صغيرة ملونة.»",
                "\"Calm is not the absence of noise, but finding stillness in gentle strokes.\""
            ),
            author = BilingualText("حكمة يومية", "Daily Reflection")
        ),
        QuoteItem(
            id = "q3",
            text = BilingualText(
                "«لا تستعجل الإنجاز؛ الطبيعة لا تتعجل ومع ذلك يكتمل كل شيء في وقته.»",
                "\"Nature does not hurry, yet everything is accomplished in its own time.\""
            ),
            author = BilingualText("لاو تزو", "Lao Tzu")
        ),
        QuoteItem(
            id = "q4",
            text = BilingualText(
                "«امنح ذهنك استراحة لطيفة اليوم؛ الألوان الهادئة تعيد ترتيب ما أرهقه الضجيج.»",
                "\"Give your mind a gentle pause today; soft colors restore what busyness wears down.\""
            ),
            author = BilingualText("سيرينيتي جلو", "Serenity Glow")
        ),
        QuoteItem(
            id = "q5",
            text = BilingualText(
                "«في كل لون تختاره مساحة صغيرة من الامتنان والصفاء.»",
                "\"Within every color you choose lives a quiet moment of gratitude and clarity.\""
            ),
            author = BilingualText("تأمل يومي", "Mindful Note")
        )
    )

    val soundTracks: List<SoundTrack> = listOf(
        SoundTrack(
            id = "rain_birds",
            title = BilingualText("مطر لطيف وعصافير الغابة", "Gentle Rain & Forest Birds"),
            durationLabel = "15:42",
            durationSec = 942,
            mix = SoundMixLevels(rain = 0.72f, birds = 0.55f, ocean = 0f, chimes = 0.15f, drone = 0.25f)
        ),
        SoundTrack(
            id = "ocean_dusk",
            title = BilingualText("أمواج المحيط عند الغروب", "Ocean Waves at Dusk"),
            durationLabel = "20:00",
            durationSec = 1200,
            mix = SoundMixLevels(rain = 0.10f, birds = 0f, ocean = 0.80f, chimes = 0.20f, drone = 0.35f)
        ),
        SoundTrack(
            id = "zen_chimes",
            title = BilingualText("أجراس زن ونسيم الحديقة", "Zen Chimes & Meadow Breeze"),
            durationLabel = "12:30",
            durationSec = 750,
            mix = SoundMixLevels(rain = 0.18f, birds = 0.35f, ocean = 0f, chimes = 0.78f, drone = 0.45f)
        ),
        SoundTrack(
            id = "deep_serenity",
            title = BilingualText("سكينة المساء الهادئة", "Deep Evening Serenity"),
            durationLabel = "18:15",
            durationSec = 1095,
            mix = SoundMixLevels(rain = 0.45f, birds = 0f, ocean = 0.35f, chimes = 0.30f, drone = 0.65f)
        )
    )

    val mixerChannels: List<MixerChannel> = listOf(
        MixerChannel("rain", BilingualText("مطر لطيف", "Soft Rain")),
        MixerChannel("birds", BilingualText("عصافير الغابة", "Forest Birds")),
        MixerChannel("ocean", BilingualText("أمواج هادئة", "Ocean Surf")),
        MixerChannel("chimes", BilingualText("أجراس التأمل", "Zen Chimes")),
        MixerChannel("drone", BilingualText("نغمة دافئة", "Warm Ambient Pad"))
    )

    val breathPatterns: List<BreathPattern> = listOf(
        BreathPattern(
            id = "relax",
            name = BilingualText("تهدئة 4-7-8", "4-7-8 Relax"),
            steps = listOf(
                BreathStep(BreathPhase.INHALE, 4),
                BreathStep(BreathPhase.HOLD, 7),
                BreathStep(BreathPhase.EXHALE, 8)
            )
        ),
        BreathPattern(
            id = "box",
            name = BilingualText("مربع 4-4-4-4", "4-4-4-4 Box"),
            steps = listOf(
                BreathStep(BreathPhase.INHALE, 4),
                BreathStep(BreathPhase.HOLD, 4),
                BreathStep(BreathPhase.EXHALE, 4),
                BreathStep(BreathPhase.HOLD, 4)
            )
        ),
        BreathPattern(
            id = "calm",
            name = BilingualText("توازن 5-5", "5-5 Balance"),
            steps = listOf(
                BreathStep(BreathPhase.INHALE, 5),
                BreathStep(BreathPhase.EXHALE, 5)
            )
        )
    )

    val builtInArtworks: List<ArtworkItem> = listOf(
        ArtworkItem(
            id = "morning_meadow",
            title = BilingualText("إشراقة المرج الصباحي", "Morning Meadow Bloom")
        ),
        ArtworkItem(
            id = "lotus_sanctuary",
            title = BilingualText("ملاذ زهرة اللوتس", "Lotus Sanctuary")
        ),
        ArtworkItem(
            id = "celestial_garden",
            title = BilingualText("حديقة النجوم الهندسية", "Celestial Mandala")
        )
    )
}
