package com.s1lverarch.noor.data.local

import com.s1lverarch.noor.domain.model.AyahItem
import com.s1lverarch.noor.domain.model.CityPreset
import com.s1lverarch.noor.domain.model.DailyVerse
import com.s1lverarch.noor.domain.model.DhikrPreset
import com.s1lverarch.noor.domain.model.LiveChannel
import com.s1lverarch.noor.domain.model.QuranReciter
import com.s1lverarch.noor.domain.model.SurahInfo

object QuranSeedData {

  val reciters: List<QuranReciter> =
    listOf(
      QuranReciter(
        id = "afasy",
        name = "Mishary Rashid Alafasy",
        nameArabic = "مشاري راشد العفاسي",
        mp3QuranBaseUrl = "https://server8.mp3quran.net/afs/",
        everyAyahFolder = "Alafasy_128kbps",
      ),
      QuranReciter(
        id = "maher",
        name = "Maher Al-Muaiqly",
        nameArabic = "ماهر المعيقلي",
        mp3QuranBaseUrl = "https://server12.mp3quran.net/maher/",
        everyAyahFolder = "MaherAlMuaiqly128kbps",
      ),
      QuranReciter(
        id = "sudais",
        name = "Abdul Rahman Al-Sudais",
        nameArabic = "عبدالرحمن السديس",
        mp3QuranBaseUrl = "https://server11.mp3quran.net/sds/",
        everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
      ),
      QuranReciter(
        id = "ghamdi",
        name = "Saad Al-Ghamdi",
        nameArabic = "سعد الغامدي",
        mp3QuranBaseUrl = "https://server7.mp3quran.net/s_gmd/",
        everyAyahFolder = "Ghamadi_40kbps",
      ),
      QuranReciter(
        id = "basit",
        name = "Abdul Basit Abdus Samad",
        nameArabic = "عبدالباسط عبدالصمد",
        mp3QuranBaseUrl = "https://server7.mp3quran.net/basit/",
        everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
      ),
    )

  val cityPresets: List<CityPreset> =
    listOf(
      CityPreset("Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
      CityPreset("Madinah", "Saudi Arabia", 24.4672, 39.6112, "Asia/Riyadh"),
      CityPreset("Riyadh", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
      CityPreset("Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
      CityPreset("Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
      CityPreset("Istanbul", "Türkiye", 41.0082, 28.9784, "Europe/Istanbul"),
      CityPreset("Casablanca", "Morocco", 33.5731, -7.5898, "Africa/Casablanca"),
      CityPreset("London", "United Kingdom", 51.5074, -0.1278, "Europe/London"),
      CityPreset("Paris", "France", 48.8566, 2.3522, "Europe/Paris"),
      CityPreset("Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
      CityPreset("New York", "USA", 40.7128, -74.0060, "America/New_York"),
      CityPreset("Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
      CityPreset("Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
      CityPreset("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
      CityPreset("Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
    )

  val liveChannels: List<LiveChannel> =
    listOf(
      LiveChannel(
        id = "saudi_quran",
        title = "Saudi Quran TV",
        subtitle = "Masjid al-Haram • Makkah",
        city = "Makkah Al-Mukarramah",
        hlsStreamUrl = "https://cdn-globecast.akamaized.net/live/eds/saudi_quran/hls_roku/index.m3u8",
        youtubeEmbedUrl = "https://www.youtube.com/@SaudiQuranTv/live",
        youtubeWatchUrl = "https://www.youtube.com/@SaudiQuranTv/live",
        isMakkah = true,
      ),
      LiveChannel(
        id = "saudi_sunnah",
        title = "Saudi Sunnah TV",
        subtitle = "Al-Masjid an-Nabawi • Madinah",
        city = "Al-Madinah Al-Munawwarah",
        hlsStreamUrl = "https://cdn-globecast.akamaized.net/live/eds/saudi_sunnah/hls_roku/index.m3u8",
        youtubeEmbedUrl = "https://www.youtube.com/@SaudiSunnahTv/live",
        youtubeWatchUrl = "https://www.youtube.com/@SaudiSunnahTv/live",
        isMakkah = false,
      ),
    )

  val dhikrPresets: List<DhikrPreset> =
    listOf(
      DhikrPreset("subhanallah", "سُبْحَانَ اللَّهِ", "SubhanAllah", 33),
      DhikrPreset("alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", 33),
      DhikrPreset("allahuakbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", 34),
      DhikrPreset("astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", 100),
      DhikrPreset("tahlil", "لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illallah", 100),
      DhikrPreset("salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Allahumma salli 'ala Muhammad", 100),
    )

  val dailyVerses: List<DailyVerse> =
    listOf(
      DailyVerse(
        surahNumber = 94,
        ayahNumber = 6,
        surahName = "Ash-Sharh",
        arabicText = "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
        translations =
          mapOf(
            "en" to "Indeed, with hardship will be ease.",
            "ar" to "إن مع الشدة والضيق فرجًا وسعةً قريبة.",
            "fr" to "Certes, avec la difficulté vient la facilité.",
            "tr" to "Şüphesiz güçlükle beraber bir kolaylık vardır.",
            "ur" to "بیشک مشکل کے ساتھ آسانی ہے۔",
            "in" to "Sesungguhnya sesudah kesulitan itu ada kemudahan.",
          ),
      ),
      DailyVerse(
        surahNumber = 2,
        ayahNumber = 152,
        surahName = "Al-Baqarah",
        arabicText = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
        translations =
          mapOf(
            "en" to "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
            "ar" to "اذكروني بالطاعة أذكركم بالمغفرة والرحمة، واشكروا لي نعمي.",
            "fr" to "Souvenez-vous de Moi donc, Je Me souviendrai de vous. Remerciez-Moi et ne soyez pas ingrats.",
            "tr" to "Öyleyse siz beni anın ki ben de sizi anayım. Bana şükredin, nankörlük etmeyin.",
            "ur" to "پس تم مجھے یاد کرو میں تمہیں یاد کروں گا اور میرا شکر ادا کرو۔",
            "in" to "Karena itu, ingatlah kamu kepada-Ku niscaya Aku ingat pula kepadamu.",
          ),
      ),
      DailyVerse(
        surahNumber = 13,
        ayahNumber = 28,
        surahName = "Ar-Ra'd",
        arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
        translations =
          mapOf(
            "en" to "Unquestionably, by the remembrance of Allah hearts are assured.",
            "ar" to "ألا بذكر الله تسكن القلوب وتطمئن وتنعم بالسكينة.",
            "fr" to "N'est-ce point par l'évocation d'Allah que se tranquillisent les cœurs ?",
            "tr" to "Biliniz ki, kalpler ancak Allah'ı anmakla huzur bulur.",
            "ur" to "سن لو! اللہ کی یاد ہی سے دلوں کو اطمینان حاصل ہوتا ہے۔",
            "in" to "Ingatlah, hanya dengan mengingat Allah hati menjadi tenteram.",
          ),
      ),
      DailyVerse(
        surahNumber = 24,
        ayahNumber = 35,
        surahName = "An-Nur",
        arabicText = "اللَّهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ",
        translations =
          mapOf(
            "en" to "Allah is the Light of the heavens and the earth.",
            "ar" to "الله هادي أهل السماوات والأرض ونوره يضيء الوجود.",
            "fr" to "Allah est la Lumière des cieux et de la terre.",
            "tr" to "Allah, göklerin ve yerin nurudur.",
            "ur" to "اللہ آسمانوں اور زمین کا نور ہے۔",
            "in" to "Allah adalah cahaya langit dan bumi.",
          ),
      ),
      DailyVerse(
        surahNumber = 65,
        ayahNumber = 3,
        surahName = "At-Talaq",
        arabicText = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
        translations =
          mapOf(
            "en" to "And whoever relies upon Allah — then He is sufficient for him.",
            "ar" to "ومن يعتمد على الله ويفوض أمره إليه فهو كافيه.",
            "fr" to "Et quiconque place sa confiance en Allah, Il lui suffit.",
            "tr" to "Kim Allah'a tevekkül ederse, O kendisine yeter.",
            "ur" to "اور جو اللہ پر بھروسہ کرے تو وہ اس کے لیے کافی ہے۔",
            "in" to "Dan barangsiapa yang bertawakkal kepada Allah niscaya Allah akan mencukupkannya.",
          ),
      ),
    )

  val allSurahs: List<SurahInfo> =
    listOf(
      SurahInfo(1, "الفاتحة", "Al-Fatihah", "The Opening", 7, true),
      SurahInfo(2, "البقرة", "Al-Baqarah", "The Cow", 286, false),
      SurahInfo(3, "آل عمران", "Aali Imran", "Family of Imran", 200, false),
      SurahInfo(4, "النساء", "An-Nisa", "The Women", 176, false),
      SurahInfo(5, "المائدة", "Al-Ma'idah", "The Table Spread", 120, false),
      SurahInfo(6, "الأنعام", "Al-An'am", "The Cattle", 165, true),
      SurahInfo(7, "الأعراف", "Al-A'raf", "The Heights", 206, true),
      SurahInfo(8, "الأنفال", "Al-Anfal", "The Spoils of War", 75, false),
      SurahInfo(9, "التوبة", "At-Tawbah", "The Repentance", 129, false),
      SurahInfo(10, "يونس", "Yunus", "Jonah", 109, true),
      SurahInfo(11, "هود", "Hud", "Hud", 123, true),
      SurahInfo(12, "يوسف", "Yusuf", "Joseph", 111, true),
      SurahInfo(13, "الرعد", "Ar-Ra'd", "The Thunder", 43, false),
      SurahInfo(14, "إبراهيم", "Ibrahim", "Abraham", 52, true),
      SurahInfo(15, "الحجر", "Al-Hijr", "The Rocky Tract", 99, true),
      SurahInfo(16, "النحل", "An-Nahl", "The Bee", 128, true),
      SurahInfo(17, "الإسراء", "Al-Isra", "The Night Journey", 111, true),
      SurahInfo(18, "الكهف", "Al-Kahf", "The Cave", 110, true),
      SurahInfo(19, "مريم", "Maryam", "Mary", 98, true),
      SurahInfo(20, "طه", "Ta-Ha", "Ta-Ha", 135, true),
      SurahInfo(21, "الأنبياء", "Al-Anbiya", "The Prophets", 112, true),
      SurahInfo(22, "الحج", "Al-Hajj", "The Pilgrimage", 78, false),
      SurahInfo(23, "المؤمنون", "Al-Mu'minun", "The Believers", 118, true),
      SurahInfo(24, "النور", "An-Nur", "The Light", 64, false),
      SurahInfo(25, "الفرقان", "Al-Furqan", "The Criterion", 77, true),
      SurahInfo(26, "الشعراء", "Ash-Shu'ara", "The Poets", 227, true),
      SurahInfo(27, "النمل", "An-Naml", "The Ant", 93, true),
      SurahInfo(28, "القصص", "Al-Qasas", "The Stories", 88, true),
      SurahInfo(29, "العنكبوت", "Al-Ankabut", "The Spider", 69, true),
      SurahInfo(30, "الروم", "Ar-Rum", "The Romans", 60, true),
      SurahInfo(31, "لقمان", "Luqman", "Luqman", 34, true),
      SurahInfo(32, "السجدة", "As-Sajdah", "The Prostration", 30, true),
      SurahInfo(33, "الأحزاب", "Al-Ahzab", "The Combined Forces", 73, false),
      SurahInfo(34, "سبإ", "Saba", "Sheba", 54, true),
      SurahInfo(35, "فاطر", "Fatir", "Originator", 45, true),
      SurahInfo(36, "يس", "Ya-Sin", "Ya Sin", 83, true),
      SurahInfo(37, "الصافات", "As-Saffat", "Those Who Set the Ranks", 182, true),
      SurahInfo(38, "ص", "Sad", "The Letter Sad", 88, true),
      SurahInfo(39, "الزمر", "Az-Zumar", "The Troops", 75, true),
      SurahInfo(40, "غافر", "Ghafir", "The Forgiver", 85, true),
      SurahInfo(41, "فصلت", "Fussilat", "Explained in Detail", 54, true),
      SurahInfo(42, "الشورى", "Ash-Shuraa", "The Consultation", 53, true),
      SurahInfo(43, "الزخرف", "Az-Zukhruf", "The Ornaments of Gold", 89, true),
      SurahInfo(44, "الدخان", "Ad-Dukhan", "The Smoke", 59, true),
      SurahInfo(45, "الجاثية", "Al-Jathiyah", "The Crouching", 37, true),
      SurahInfo(46, "الأحقاف", "Al-Ahqaf", "The Wind-Curved Sandhills", 35, true),
      SurahInfo(47, "محمد", "Muhammad", "Muhammad", 38, false),
      SurahInfo(48, "الفتح", "Al-Fath", "The Victory", 29, false),
      SurahInfo(49, "الحجرات", "Al-Hujurat", "The Rooms", 18, false),
      SurahInfo(50, "ق", "Qaf", "The Letter Qaf", 45, true),
      SurahInfo(51, "الذاريات", "Adh-Dhariyat", "The Winnowing Winds", 60, true),
      SurahInfo(52, "الطور", "At-Tur", "The Mount", 49, true),
      SurahInfo(53, "النجم", "An-Najm", "The Star", 62, true),
      SurahInfo(54, "القمر", "Al-Qamar", "The Moon", 55, true),
      SurahInfo(55, "الرحمن", "Ar-Rahman", "The Beneficent", 78, false),
      SurahInfo(56, "الواقعة", "Al-Waqi'ah", "The Inevitable", 96, true),
      SurahInfo(57, "الحديد", "Al-Hadid", "The Iron", 29, false),
      SurahInfo(58, "المجادلة", "Al-Mujadila", "The Pleading Woman", 22, false),
      SurahInfo(59, "الحشر", "Al-Hashr", "The Exile", 24, false),
      SurahInfo(60, "الممتحنة", "Al-Mumtahanah", "She That Is to Be Examined", 13, false),
      SurahInfo(61, "الصف", "As-Saf", "The Ranks", 14, false),
      SurahInfo(62, "الجمعة", "Al-Jumu'ah", "The Congregation", 11, false),
      SurahInfo(63, "المنافقون", "Al-Munafiqun", "The Hypocrites", 11, false),
      SurahInfo(64, "التغابن", "At-Taghabun", "The Mutual Disillusion", 18, false),
      SurahInfo(65, "الطلاق", "At-Talaq", "The Divorce", 12, false),
      SurahInfo(66, "التحريم", "At-Tahrim", "The Prohibition", 12, false),
      SurahInfo(67, "الملك", "Al-Mulk", "The Sovereignty", 30, true),
      SurahInfo(68, "القلم", "Al-Qalam", "The Pen", 52, true),
      SurahInfo(69, "الحاقة", "Al-Haqqah", "The Reality", 52, true),
      SurahInfo(70, "المعارج", "Al-Ma'arij", "The Ascending Stairways", 44, true),
      SurahInfo(71, "نوح", "Nuh", "Noah", 28, true),
      SurahInfo(72, "الجن", "Al-Jinn", "The Jinn", 28, true),
      SurahInfo(73, "المزمل", "Al-Muzzammil", "The Enshrouded One", 20, true),
      SurahInfo(74, "المدثر", "Al-Muddaththir", "The Cloaked One", 56, true),
      SurahInfo(75, "القيامة", "Al-Qiyamah", "The Resurrection", 40, true),
      SurahInfo(76, "الإنسان", "Al-Insan", "The Man", 31, false),
      SurahInfo(77, "المرسلات", "Al-Mursalat", "The Emissaries", 50, true),
      SurahInfo(78, "النبأ", "An-Naba", "The Tidings", 40, true),
      SurahInfo(79, "النازعات", "An-Nazi'at", "Those Who Drag Forth", 46, true),
      SurahInfo(80, "عبس", "Abasa", "He Frowned", 42, true),
      SurahInfo(81, "التكوير", "At-Takwir", "The Overthrowing", 29, true),
      SurahInfo(82, "الانفطار", "Al-Infitar", "The Cleaving", 19, true),
      SurahInfo(83, "المطففين", "Al-Mutaffifin", "The Defrauding", 36, true),
      SurahInfo(84, "الانشقاق", "Al-Inshiqaq", "The Sundering", 25, true),
      SurahInfo(85, "البروج", "Al-Buruj", "The Mansions of the Stars", 22, true),
      SurahInfo(86, "الطارق", "At-Tariq", "The Nightcomer", 17, true),
      SurahInfo(87, "الأعلى", "Al-A'la", "The Most High", 19, true),
      SurahInfo(88, "الغاشية", "Al-Ghashiyah", "The Overwhelming", 26, true),
      SurahInfo(89, "الفجر", "Al-Fajr", "The Dawn", 30, true),
      SurahInfo(90, "البلد", "Al-Balad", "The City", 20, true),
      SurahInfo(91, "الشمس", "Ash-Shams", "The Sun", 15, true),
      SurahInfo(92, "الليل", "Al-Layl", "The Night", 21, true),
      SurahInfo(93, "الضحى", "Ad-Duhaa", "The Morning Hours", 11, true),
      SurahInfo(94, "الشرح", "Ash-Sharh", "The Relief", 8, true),
      SurahInfo(95, "التين", "At-Tin", "The Fig", 8, true),
      SurahInfo(96, "العلق", "Al-Alaq", "The Clot", 19, true),
      SurahInfo(97, "القدر", "Al-Qadr", "The Power", 5, true),
      SurahInfo(98, "البينة", "Al-Bayyinah", "The Clear Proof", 8, false),
      SurahInfo(99, "الزلزلة", "Az-Zalzalah", "The Earthquake", 8, false),
      SurahInfo(100, "العاديات", "Al-Adiyat", "The Courser", 11, true),
      SurahInfo(101, "القارعة", "Al-Qari'ah", "The Calamity", 11, true),
      SurahInfo(102, "التكاثر", "At-Takathur", "The Rivalry in World Increase", 8, true),
      SurahInfo(103, "العصر", "Al-Asr", "The Declining Day", 3, true),
      SurahInfo(104, "الهمزة", "Al-Humazah", "The Traducer", 9, true),
      SurahInfo(105, "الفيل", "Al-Fil", "The Elephant", 5, true),
      SurahInfo(106, "قريش", "Quraysh", "Quraysh", 4, true),
      SurahInfo(107, "الماعون", "Al-Ma'un", "The Small Kindnesses", 7, true),
      SurahInfo(108, "الكوثر", "Al-Kawthar", "The Abundance", 3, true),
      SurahInfo(109, "الكافرون", "Al-Kafirun", "The Disbelievers", 6, true),
      SurahInfo(110, "النصر", "An-Nasr", "The Divine Support", 3, false),
      SurahInfo(111, "المسد", "Al-Masad", "The Palm Fiber", 5, true),
      SurahInfo(112, "الإخلاص", "Al-Ikhlas", "The Sincerity", 4, true),
      SurahInfo(113, "الفلق", "Al-Falaq", "The Daybreak", 5, true),
      SurahInfo(114, "الناس", "An-Nas", "Mankind", 6, true),
    )

  fun offlineFallbackAyahs(surahNumber: Int, reciter: QuranReciter): List<AyahItem> {
    return when (surahNumber) {
      1 -> listOf(
        AyahItem(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", 1, reciter.ayahMp3Url(1, 1)),
        AyahItem(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "[All] praise is [due] to Allah, Lord of the worlds -", 1, reciter.ayahMp3Url(1, 2)),
        AyahItem(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "The Entirely Merciful, the Especially Merciful,", 1, reciter.ayahMp3Url(1, 3)),
        AyahItem(1, 4, "مَالِكِ يَوْمِ الدِّينِ", "Sovereign of the Day of Recompense.", 1, reciter.ayahMp3Url(1, 4)),
        AyahItem(1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", 1, reciter.ayahMp3Url(1, 5)),
        AyahItem(1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path -", 1, reciter.ayahMp3Url(1, 6)),
        AyahItem(1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", 1, reciter.ayahMp3Url(1, 7)),
      )
      112 -> listOf(
        AyahItem(112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, \"He is Allah, [who is] One,", 30, reciter.ayahMp3Url(112, 1)),
        AyahItem(112, 2, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge.", 30, reciter.ayahMp3Url(112, 2)),
        AyahItem(112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", 30, reciter.ayahMp3Url(112, 3)),
        AyahItem(112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.\"", 30, reciter.ayahMp3Url(112, 4)),
      )
      113 -> listOf(
        AyahItem(113, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, \"I seek refuge in the Lord of daybreak", 30, reciter.ayahMp3Url(113, 1)),
        AyahItem(113, 2, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", 30, reciter.ayahMp3Url(113, 2)),
        AyahItem(113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", 30, reciter.ayahMp3Url(113, 3)),
        AyahItem(113, 4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots", 30, reciter.ayahMp3Url(113, 4)),
        AyahItem(113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.\"", 30, reciter.ayahMp3Url(113, 5)),
      )
      114 -> listOf(
        AyahItem(114, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, \"I seek refuge in the Lord of mankind,", 30, reciter.ayahMp3Url(114, 1)),
        AyahItem(114, 2, "مَلِكِ النَّاسِ", "The Sovereign of mankind.", 30, reciter.ayahMp3Url(114, 2)),
        AyahItem(114, 3, "إِلَٰهِ النَّاسِ", "The God of mankind,", 30, reciter.ayahMp3Url(114, 3)),
        AyahItem(114, 4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer -", 30, reciter.ayahMp3Url(114, 4)),
        AyahItem(114, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil] into the breasts of mankind -", 30, reciter.ayahMp3Url(114, 5)),
        AyahItem(114, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.\"", 30, reciter.ayahMp3Url(114, 6)),
      )
      else -> emptyList()
    }
  }
}
