package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.NebulaBlue
import com.example.ui.theme.NebulaIndigo
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.CrimsonAlert

data class DisciplineInfo(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val tagEn: String,
    val tagTa: String,
    val accent: Color
)

data class DiscoveryItem(
    val titleEn: String,
    val titleTa: String,
    val summaryEn: String,
    val summaryTa: String,
    val year: String,
    val source: String,
    val field: String
)

data class StarNode(
    val id: String,
    val name: String,
    val tamilName: String,
    val x: Float, // normalized 0..1 inside constellation view
    val y: Float,
    val magnitude: Float, // smaller = brighter
    val distanceLy: String,
    val spectralClass: String,
    val noteEn: String,
    val noteTa: String
)

data class ConstellationInfo(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val category: String,
    val seasonEn: String,
    val seasonTa: String,
    val loreEn: String,
    val loreTa: String,
    val stars: List<StarNode>,
    val edges: List<Pair<String, String>>
)

data class QuizQuestion(
    val id: Int,
    val category: String,
    val difficulty: String,
    val promptEn: String,
    val promptTa: String,
    val optionsEn: List<String>,
    val optionsTa: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationTa: String
)

data class PlanetInfo(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val orbitRadiusRatio: Float, // illustrative
    val visualRadiusDp: Float,   // illustrative
    val orbitalPeriodDays: Double,
    val angularSpeedFactor: Float,
    val color: Color,
    val distanceKm: String,
    val diameterKm: String,
    val tempC: String,
    val moons: String,
    val factEn: String,
    val factTa: String
)

data class PhSubstance(
    val nameEn: String,
    val nameTa: String,
    val ph: Double,
    val formula: String,
    val descEn: String,
    val descTa: String
)

data class TheoryEntry(
    val id: String,
    val category: String,
    val titleEn: String,
    val titleTa: String,
    val formula: String,
    val summaryEn: String,
    val summaryTa: String,
    val notesEn: String,
    val notesTa: String,
    val reference: String
)

data class ScienceQuote(
    val textEn: String,
    val textTa: String,
    val author: String
)

object ScientificCatalog {

    val quotes = listOf(
        ScienceQuote(
            "Somewhere, something incredible is waiting to be known.",
            "எங்கோ ஓரிடத்தில், நம்பமுடியாத ஒன்று அறியப்படக் காத்திருக்கிறது.",
            "Carl Sagan"
        ),
        ScienceQuote(
            "An equation means nothing to me unless it expresses a thought of God.",
            "ஒரு சமன்பாடு இறைவனின் சிந்தனையை வெளிப்படுத்தாதவரை எனக்குப் பொருளற்றது.",
            "Srinivasa Ramanujan"
        ),
        ScienceQuote(
            "The essence of science is independent thinking, hard work, and not equipment.",
            "அறிவியலின் சாரம் சுயாதீன சிந்தனையும் கடின உழைப்புமே, கருவிகள் அல்ல.",
            "Sir C. V. Raman"
        ),
        ScienceQuote(
            "Dream, dream, dream. Dreams transform into thoughts and thoughts result in action.",
            "கனவு காணுங்கள்; கனவுகள் எண்ணங்களாக மாறிச் செயலாக வெளிப்படும்.",
            "Dr. A. P. J. Abdul Kalam"
        )
    )

    val disciplines = listOf(
        DisciplineInfo("sci", "Science", "அறிவியல்", "Inquiry", "ஆராய்ச்சி", CyanPrimary),
        DisciplineInfo("ast", "Astronomy", "வானியல்", "Cosmos", "அண்டம்", CyanSecondary),
        DisciplineInfo("mat", "Mathematics", "கணிதம்", "Proofs", "நிரூபணம்", NebulaIndigo),
        DisciplineInfo("phy", "Physics", "இயற்பியல்", "Forces", "விசைகள்", NebulaBlue),
        DisciplineInfo("che", "Chemistry", "வேதியியல்", "Matter", "பருப்பொருள்", EmeraldVerified),
        DisciplineInfo("bio", "Biology", "உயிரியல்", "Life", "உயிர்", SolarAmber),
        DisciplineInfo("tec", "Technology", "தொழில்நுட்பம்", "Systems", "அமைப்புகள்", NebulaViolet),
        DisciplineInfo("res", "Research", "ஆய்வு", "Evidence", "ஆதாரம்", CrimsonAlert)
    )

    val discoveries = listOf(
        DiscoveryItem(
            "Chandrayaan-3 South Pole Measurements",
            "சந்திரயான்-3 தென் துருவ அளவீடுகள்",
            "ISRO's Vikram lander and Pragyan rover confirmed sulfur and recorded sharp lunar topsoil temperature gradients near 69.37° S.",
            "இஸ்ரோவின் விக்ரம் லேண்டர் மற்றும் பிரக்யான் ரோவர் 69.37° S பகுதியில் சல்பர் இருப்பதையும் வெப்பநிலை வேறுபாட்டையும் உறுதிப்படுத்தின.",
            "2023",
            "ISRO / Nature Geoscience",
            "Space Science"
        ),
        DiscoveryItem(
            "JWST Early Galaxy Spectroscopy",
            "ஜேம்ஸ் வெப் தொடக்கக்கால விண்மீன் திரள்கள்",
            "Webb revealed luminous, compact galaxies formed within ~300 million years after the Big Bang, refining early structure formation models.",
            "பெருவெடிப்பிற்கு சுமார் 30 கோடி ஆண்டுகளுக்குள்ளேயே உருவான ஒளிமிகுந்த விண்மீன் திரள்களை JWST கண்டறிந்தது.",
            "2024",
            "NASA / ESA / CSA — STScI",
            "Astronomy"
        ),
        DiscoveryItem(
            "Euclid First Deep-Field Cosmic Map",
            "யூக்ளிட் விண்வெளி வரைபடம்",
            "ESA's Euclid mission released sweeping mosaic maps to probe dark matter distribution and cosmic acceleration across billions of light-years.",
            "கரும்பொருள் மற்றும் பிரபஞ்ச விரிவாக்கத்தை அளவிட யூக்ளிட் தொலைநோக்கி முதல் விரிவான விண்வெளி வரைபடத்தை வெளியிட்டது.",
            "2024",
            "European Space Agency (ESA)",
            "Astrophysics"
        )
    )

    val constellations = listOf(
        ConstellationInfo(
            id = "orion",
            nameEn = "Orion (The Hunter)",
            nameTa = "ஓரியன் (மிருகசீரிஷம் / வேடன்)",
            category = "Equatorial",
            seasonEn = "Dec – Mar evenings from Muthupettai (10.40° N)",
            seasonTa = "டிசம்பர் – மார்ச் மாலை வேளைகளில் முத்துப்பேட்டையில் தெளிவாகத் தெரியும்",
            loreEn = "Prominently visible across Tamil Nadu winter skies. Its three-star belt points southeast toward Sirius, the brightest night-sky star.",
            loreTa = "தமிழ்நாட்டின் குளிர்கால இரவு வானில் மிகத் தெளிவாகத் தெரியும். இதன் இடுப்புப் பகுதி மூன்று நட்சத்திரங்கள் சிரியஸ் விண்மீனைக் காட்டுகின்றன.",
            stars = listOf(
                StarNode("betelgeuse", "Betelgeuse", "திருவாதிரை", 0.30f, 0.20f, 0.5f, "~550 ly", "M1–2 Ia-ab", "Red supergiant nearing the end of core fuel fusion.", "சிவப்பு மீப்பெரு விண்மீன்; அதிக ஒளிர்வு கொண்டது."),
                StarNode("bellatrix", "Bellatrix", "பெல்லாட்ரிக்ஸ்", 0.68f, 0.24f, 1.6f, "~250 ly", "B2 III", "Hot blue-white giant forming Orion's western shoulder.", "வெப்பமான நீல-வெள்ளை பெரு விண்மீன்."),
                StarNode("alnitak", "Alnitak", "அல்னிடாக்", 0.40f, 0.50f, 1.7f, "~1,260 ly", "O9.5 Ib", "Eastern star of Orion's Belt near the Horsehead Nebula.", "ஓரியன் இடுப்புப் பகுதியின் கிழக்கு நட்சத்திரம்."),
                StarNode("alnilam", "Alnilam", "அல்நிலாம்", 0.50f, 0.51f, 1.7f, "~2,000 ly", "B0 Ia", "Massive blue supergiant at the center of Orion's Belt.", "இடுப்புப் பகுதியின் மைய நீல மீப்பெரு விண்மீன்."),
                StarNode("mintaka", "Mintaka", "மிண்டாகா", 0.60f, 0.52f, 2.2f, "~1,200 ly", "O9.5 II", "Lies almost directly on the celestial equator.", "வானியல் பூமத்திய ரேகைக்கு மிக அருகில் அமைந்துள்ளது."),
                StarNode("saiph", "Saiph", "சைஃப்", 0.34f, 0.80f, 2.1f, "~650 ly", "B0.5 Ia", "Blue supergiant marking the eastern knee.", "கிழக்கு முழங்காலைக் குறிக்கும் நீல மீப்பெரு விண்மீன்."),
                StarNode("rigel", "Rigel", "ரைஜெல்", 0.67f, 0.77f, 0.1f, "~860 ly", "B8 Ia", "Brightest star in Orion; blue supergiant ~120,000× Solar luminosity.", "ஓரியனின் மிகப் பிரகாசமான நீல மீப்பெரு விண்மீன்.")
            ),
            edges = listOf(
                "betelgeuse" to "bellatrix",
                "betelgeuse" to "alnitak",
                "bellatrix" to "mintaka",
                "alnitak" to "alnilam",
                "alnilam" to "mintaka",
                "alnitak" to "saiph",
                "mintaka" to "rigel",
                "saiph" to "rigel"
            )
        ),
        ConstellationInfo(
            id = "ursa_major",
            nameEn = "Ursa Major / Saptarishi",
            nameTa = "சப்தரிஷி மண்டலம் (பெரும் கரடி)",
            category = "Northern",
            seasonEn = "Mar – Jul evenings (low near northern horizon at 10.40° N)",
            seasonTa = "மார்ச் – ஜூலை மாலை வேளைகளில் வடக்கு அடிவானத்திற்கு மேல் தெரியும்",
            loreEn = "Known in Indian astronomy as Saptarishi Mandala (Seven Sages). Merak and Dubhe act as pointer stars toward Polaris (Dhruva).",
            loreTa = "இந்திய வானியலில் சப்தரிஷி மண்டலம் என அழைக்கப்படுகிறது. மேராக் மற்றும் துபே நட்சத்திரங்கள் துருவ நட்சத்திரத்தைக் காட்டுகின்றன.",
            stars = listOf(
                StarNode("dubhe", "Dubhe", "கிரது", 0.24f, 0.30f, 1.8f, "~123 ly", "K0 III", "Northern pointer star toward Polaris.", "துருவ நட்சத்திரத்தைக் காட்டும் வடக்கு முனை விண்மீன்."),
                StarNode("merak", "Merak", "புலஹர்", 0.27f, 0.50f, 2.4f, "~79 ly", "A1 V", "Southern pointer star paired with Dubhe.", "துபேயுடன் இணைந்து துருவத்தைக் காட்டும் விண்மீன்."),
                StarNode("phecda", "Phecda", "புலஸ்தியர்", 0.44f, 0.55f, 2.4f, "~83 ly", "A0 Ve", "Lower inner bowl star.", "கிண்ணப் பகுதியின் கீழ் உள் நட்சத்திரம்."),
                StarNode("megrez", "Megrez", "அத்ரி", 0.46f, 0.36f, 3.3f, "~81 ly", "A3 V", "Faintest of the seven Saptarishi stars.", "ஏழு விண்மீன்களில் ஒளி குறைந்தது."),
                StarNode("alioth", "Alioth", "ஆங்கிரஸ்", 0.60f, 0.34f, 1.8f, "~83 ly", "A1 III-IV", "Brightest star in Ursa Major.", "சப்தரிஷி குழுவின் மிகப் பிரகாசமான விண்மீன்."),
                StarNode("mizar", "Mizar", "வசிஷ்டர் (அருந்ததி)", 0.72f, 0.37f, 2.2f, "~83 ly", "A2 V", "Famous naked-eye visual double with Alcor (Arundhati).", "அல்கோர் (அருந்ததி) உடன் கூடிய பிரபல இரட்டை விண்மீன்."),
                StarNode("alkaid", "Alkaid", "மரீசி", 0.85f, 0.50f, 1.9f, "~104 ly", "B3 V", "Hot blue star marking the handle tip.", "கைப்பிடி முனையில் உள்ள வெப்பமான நீல விண்மீன்.")
            ),
            edges = listOf(
                "dubhe" to "merak",
                "merak" to "phecda",
                "phecda" to "megrez",
                "megrez" to "dubhe",
                "megrez" to "alioth",
                "alioth" to "mizar",
                "mizar" to "alkaid"
            )
        ),
        ConstellationInfo(
            id = "scorpius",
            nameEn = "Scorpius (The Scorpion)",
            nameTa = "விருச்சிகம் (தேள் விண்மீன் குழு)",
            category = "Southern",
            seasonEn = "May – Aug evenings (high overhead from Muthupettai)",
            seasonTa = "மே – ஆகஸ்ட் மாலை வேளைகளில் முத்துப்பேட்டையில் தலைக்கு மேல் உயரமாகத் தெரியும்",
            loreEn = "Its curving tail stands majestically above coastal Tamil Nadu in summer, anchored by the fiery red supergiant Antares (Kettai).",
            loreTa = "கோடை இரவுகளில் கடலோரத் தமிழ்நாட்டில் வளைந்த வால் வடிவுடன் அழகாகத் தெரியும். இதன் இதயம் கேட்டை (Antares) சிவப்பு மீப்பெரு விண்மீன்.",
            stars = listOf(
                StarNode("acrab", "Acrab", "அக்ராப்", 0.25f, 0.22f, 2.6f, "~400 ly", "B1 V", "Northern claw star system.", "வடக்குக் கொடுக்கு விண்மீன்."),
                StarNode("dschubba", "Dschubba", "அனுஷம்", 0.22f, 0.34f, 2.3f, "~440 ly", "B0.3 IV", "Bright blue subgiant at Scorpius' crown.", "விருச்சிகத் தலையில் உள்ள நீல விண்மீன்."),
                StarNode("antares", "Antares", "கேட்டை", 0.40f, 0.42f, 1.0f, "~550 ly", "M1.5 Iab", "Red supergiant meaning 'rival of Mars'.", "செவ்வாய்க்கு நிகரான சிவப்பு நிறம் கொண்ட மீப்பெரு விண்மீன்."),
                StarNode("epsilon_sco", "Larawag", "லாராவாக்", 0.56f, 0.60f, 2.3f, "~64 ly", "K1 III", "Orange giant marking the curving body.", "வளைந்த உடற்பகுதியில் உள்ள ஆரஞ்சு விண்மீன்."),
                StarNode("sargas", "Sargas", "சர்காஸ்", 0.64f, 0.78f, 1.9f, "~300 ly", "F0 II", "Luminous yellow-white bright giant.", "ஒளிமிகுந்த மஞ்சள்-வெள்ளை பெரு விண்மீன்."),
                StarNode("shaula", "Shaula", "மூலம் (ஷௌலா)", 0.79f, 0.74f, 1.6f, "~570 ly", "B1.5 IV", "Stinger star at the tip of the scorpion tail.", "தேளின் வால் நுனியில் உள்ள பிரகாசமான விண்மீன்.")
            ),
            edges = listOf(
                "acrab" to "dschubba",
                "dschubba" to "antares",
                "antares" to "epsilon_sco",
                "epsilon_sco" to "sargas",
                "sargas" to "shaula"
            )
        )
    )

    val quizBank = listOf(
        // Astronomy
        QuizQuestion(1, "Astronomy", "Easy",
            "Which planet has the largest volcano (Olympus Mons) in the Solar System?",
            "சூரியக் குடும்பத்தின் மிகப் பெரிய எரிமலை (ஒலிம்பஸ் மான்ஸ்) எந்தக் கோளில் உள்ளது?",
            listOf("Venus", "Mars", "Jupiter", "Mercury"),
            listOf("வெள்ளி", "செவ்வாய்", "வியாழன்", "புதன்"),
            1,
            "Olympus Mons on Mars rises ~22 km high, nearly 2.5 times Mount Everest.",
            "செவ்வாய் கோளில் உள்ள ஒலிம்பஸ் மான்ஸ் சுமார் 22 கி.மீ உயரம் கொண்டது."
        ),
        QuizQuestion(2, "Astronomy", "Easy",
            "Where did India's Chandrayaan-3 Vikram lander touch down?",
            "இந்தியாவின் சந்திரயான்-3 விக்ரம் லேண்டர் எங்கு தரையிறங்கியது?",
            listOf("Lunar Equator", "Lunar South Polar Region", "Dark Side Equator", "Sea of Tranquility"),
            listOf("நிலவின் நடுக்கோடு", "நிலவின் தென் துருவப் பகுதி", "வட துருவம்", "அமைதிக் கடல்"),
            1,
            "On 23 August 2023, Chandrayaan-3 successfully landed near the lunar south polar region (69.37° S).",
            "ஆகஸ்ட் 23, 2023 அன்று நிலவின் தென் துருவப் பகுதியில் வெற்றிகரமாகத் தரையிறங்கியது."
        ),
        QuizQuestion(3, "Astronomy", "Medium",
            "Approximately how long does sunlight take to travel from the Sun to Earth?",
            "சூரிய ஒளி பூமியை வந்தடைய தோராயமாக எவ்வளவு நேரம் ஆகும்?",
            listOf("1 min 20 sec", "8 min 20 sec", "15 min 10 sec", "24 min 00 sec"),
            listOf("1 நி 20 வி", "8 நி 20 வி", "15 நி 10 வி", "24 நி 00 வி"),
            1,
            "1 AU ≈ 149.6 million km; divided by c ≈ 299,792 km/s gives ~499 s (8 min 19–20 sec).",
            "1 AU தொலைவை ஒளியின் வேகத்தால் வகுக்க சுமார் 499 வினாடிகள் (8 நி 20 வி) கிடைக்கும்."
        ),
        QuizQuestion(4, "Astronomy", "Hard",
            "What determines the main-sequence lifetime of a star most strongly?",
            "ஒரு விண்மீனின் முதன்மை வரிசை ஆயுட்காலத்தை மிக அதிகமாகத் தீர்மானிப்பது எது?",
            listOf("Orbital speed", "Stellar mass", "Distance from Earth", "Number of planets"),
            listOf("சுற்று வேகம்", "விண்மீனின் நிறை", "பூமியிலிருந்து தொலைவு", "கோள்களின் எண்ணிக்கை"),
            1,
            "More massive stars burn core hydrogen far faster (lifetime ∝ M / L ≈ M⁻²·⁵).",
            "நிறை அதிகமுள்ள விண்மீன்கள் எரிபொருளை வேகமாக எரிப்பதால் ஆயுட்காலம் குறைவாக இருக்கும்."
        ),
        // Mathematics
        QuizQuestion(5, "Mathematics", "Easy",
            "What is the discriminant of x² − 6x + 9 = 0?",
            "x² − 6x + 9 = 0 சமன்பாட்டின் தன்மைகாட்டி (Δ) என்ன?",
            listOf("−36", "0", "9", "36"),
            listOf("−36", "0", "9", "36"),
            1,
            "Δ = b² − 4ac = (−6)² − 4(1)(9) = 36 − 36 = 0, indicating one repeated real root (x = 3).",
            "Δ = (−6)² − 4(1)(9) = 0; எனவே இரு சமமான மெய் மூலங்கள் (x = 3) கிடைக்கும்."
        ),
        QuizQuestion(6, "Mathematics", "Easy",
            "What is the sum of interior angles of a regular hexagon?",
            "ஒரு ஒழுங்கு அறுகோணத்தின் உட்கோணங்களின் கூடுதல் என்ன?",
            listOf("540°", "600°", "720°", "900°"),
            listOf("540°", "600°", "720°", "900°"),
            2,
            "(n − 2) × 180° = (6 − 2) × 180° = 720°.",
            "(n − 2) × 180° = (6 − 2) × 180° = 720°."
        ),
        QuizQuestion(7, "Mathematics", "Medium",
            "Evaluate the derivative d/dx (3x⁴ − 2x).",
            "d/dx (3x⁴ − 2x) வகைக்கெழுவைக் காண்க.",
            listOf("12x³ − 2", "12x³ − 2x", "3x³ − 2", "4x³ − 2"),
            listOf("12x³ − 2", "12x³ − 2x", "3x³ − 2", "4x³ − 2"),
            0,
            "Using the power rule d/dx(xⁿ) = n·xⁿ⁻¹ gives 12x³ − 2.",
            "அடுக்கு விதிப்படி 12x³ − 2 கிடைக்கிறது."
        ),
        QuizQuestion(8, "Mathematics", "Hard",
            "What is the value of Euler's identity e^(iπ) + 1?",
            "ஆய்லர் சமன்பாட்டின்படி e^(iπ) + 1 மதிப்பு என்ன?",
            listOf("−1", "0", "1", "i"),
            listOf("−1", "0", "1", "i"),
            1,
            "Since e^(iπ) = cos(π) + i·sin(π) = −1, adding 1 gives exactly 0.",
            "e^(iπ) = −1 என்பதால், −1 + 1 = 0 ஆகும்."
        ),
        // Physics
        QuizQuestion(9, "Physics", "Easy",
            "What is the SI unit of electric resistance?",
            "மின்தடையின் SI அலகு என்ன?",
            listOf("Volt", "Ampere", "Ohm", "Watt"),
            listOf("வோல்ட்", "ஆம்பியர்", "ஓம்", "வாட்"),
            2,
            "Resistance R = V/I is measured in Ohms (Ω).",
            "மின்தடை R = V/I ஓம் (Ω) அலகால் அளக்கப்படுகிறது."
        ),
        QuizQuestion(10, "Physics", "Medium",
            "If the length of a simple pendulum is quadrupled (4×), how does its period T change?",
            "தனி ஊசலின் நீளத்தை 4 மடங்காக்கினால் அதன் அலைவு நேரம் (T) எவ்வாறு மாறும்?",
            listOf("Halves", "Doubles (2×)", "Quadruples (4×)", "Stays constant"),
            listOf("பாதியாகும்", "இருமடங்காகும் (2×)", "நான்கு மடங்காகும் (4×)", "மாறாது"),
            1,
            "T = 2π√(L/g). Replacing L with 4L gives √4 = 2 times the original period.",
            "T = 2π√(L/g) என்பதால் √4 = 2 மடங்காகும்."
        ),
        QuizQuestion(11, "Physics", "Medium",
            "Which phenomenon causes the sky to appear blue during daytime?",
            "பகலில் வானம் நீல நிறமாகத் தோன்றக் காரணமான நிகழ்வு எது?",
            listOf("Total internal reflection", "Rayleigh scattering", "Diffraction", "Doppler shift"),
            listOf("முழு அக எதிரொளிப்பு", "ராலே சிதறல்", "விளிம்பு விளைவு", "டாப்ளர் விளைவு"),
            1,
            "Shorter blue wavelengths scatter far more strongly (~1/λ⁴) from atmospheric molecules.",
            "வளிமண்டல மூலக்கூறுகளால் குறுகிய நீல அலைநீளம் அதிகம் சிதறடிக்கப்படுகிறது."
        ),
        QuizQuestion(12, "Physics", "Hard",
            "What is the escape velocity from Earth's surface (approximately)?",
            "பூமியின் மேற்பரப்பிலிருந்து விடுபடும் திசைவேகம் (தோராயமாக) என்ன?",
            listOf("7.9 km/s", "9.8 km/s", "11.2 km/s", "16.5 km/s"),
            listOf("7.9 கி.மீ/வி", "9.8 கி.மீ/வி", "11.2 கி.மீ/வி", "16.5 கி.மீ/வி"),
            2,
            "v_e = √(2GM/R) ≈ 11.19 km/s (~11.2 km/s).",
            "v_e = √(2GM/R) ≈ 11.2 கி.மீ/வி."
        )
    )

    val planets = listOf(
        PlanetInfo("sun", "Sun", "சூரியன்", 0f, 28f, 0.0, 0f, SolarAmber,
            "0 AU (Center)", "1,392,700 km", "~5,500 °C (surface)", "0",
            "G-type main-sequence star holding ~99.86% of total Solar System mass.",
            "சூரியக் குடும்பத்தின் மொத்த நிறையில் 99.86% கொண்டுள்ள விண்மீன்."),
        PlanetInfo("mercury", "Mercury", "புதன்", 0.25f, 6f, 88.0, 3.2f, Color(0xFF94A3B8),
            "57.9M km (0.39 AU)", "4,879 km", "−180 to 430 °C", "0",
            "Fastest orbiting planet with extreme day-night temperature swings.",
            "மிக வேகமாகச் சுற்றும் கோள்; பகல்-இரவு வெப்பநிலை வேறுபாடு மிக அதிகம்."),
        PlanetInfo("earth", "Earth", "பூமி", 0.45f, 9f, 365.25, 1.8f, CyanSecondary,
            "149.6M km (1.00 AU)", "12,742 km", "~15 °C avg", "1 (Moon)",
            "Dense liquid-water world shielded by a dipolar magnetosphere.",
            "திரவ நீரும் காந்தப்புலப் பாதுகாப்பும் கொண்ட ஒரே அறியப்பட்ட உயிர்க் கோள்."),
        PlanetInfo("mars", "Mars", "செவ்வாய்", 0.65f, 7.5f, 687.0, 1.2f, Color(0xFFEF4444),
            "227.9M km (1.52 AU)", "6,779 km", "−65 °C avg", "2 (Phobos, Deimos)",
            "Home to Olympus Mons and Valles Marineris canyon system.",
            "ஒலிம்பஸ் மான்ஸ் எரிமலை மற்றும் வாலிஸ் மரினெரிஸ் பள்ளத்தாக்கு கொண்ட கோள்."),
        PlanetInfo("jupiter", "Jupiter", "வியாழன்", 0.88f, 15f, 4333.0, 0.55f, Color(0xFFD97706),
            "778.5M km (5.20 AU)", "139,820 km", "−110 °C cloud top", "95 confirmed",
            "Largest gas giant; more massive than all other planets combined.",
            "மிகப் பெரிய வாயுக் கோள்; மற்ற அனைத்துக் கோள்களின் கூட்டு நிறையைவிடப் பெரியது.")
    )

    val phSubstances = listOf(
        PhSubstance("Battery Acid", "மின்கல அமிலம்", 1.0, "H₂SO₄", "Strongly acidic industrial electrolyte.", "மிகவும் வலிமையான அமிலக் கரைசல்."),
        PhSubstance("Lemon Juice", "எலுமிச்சை சாறு", 2.2, "C₆H₈O₇", "Citric acid gives sharp sourness.", "சிட்ரிக் அமிலம் கொண்ட இயற்கை அமிலம்."),
        PhSubstance("Vinegar", "வினிகர்", 3.0, "CH₃COOH", "Dilute acetic acid solution.", "அசிட்டிக் அமிலத்தின் நீர்த்த கரைசல்."),
        PhSubstance("Black Coffee", "கருப்பு காபி", 5.0, "Organic acids", "Mildly acidic beverage.", "மென்மையான அமிலத்தன்மை கொண்டது."),
        PhSubstance("Pure Water", "தூய நீர்", 7.0, "H₂O", "Exact balance of [H⁺] and [OH⁻] at 25 °C.", "25°C-இல் [H⁺] மற்றும் [OH⁻] சமநிலையில் இருக்கும்."),
        PhSubstance("Sea Water", "கடல் நீர்", 8.1, "Dissolved ions", "Slightly alkaline ocean water.", "லேசான காரத்தன்மை கொண்ட கடல் நீர்."),
        PhSubstance("Baking Soda", "சமையல் சோடா", 8.4, "NaHCO₃", "Mild alkaline buffer.", "மென்மையான காரக் கரைசல்."),
        PhSubstance("Soapy Water", "சோப்பு நீர்", 10.5, "RCOO⁻Na⁺", "Alkaline cleaning solution.", "காரத்தன்மை கொண்ட சுத்திகரிப்புக் கரைசல்."),
        PhSubstance("Drain Cleaner", "வடிகால் சுத்திகரிப்பான்", 13.5, "NaOH", "Highly caustic strong base.", "மிகவும் வலிமையான காரக் கரைசல்.")
    )

    val theoryLibrary = listOf(
        TheoryEntry("phy_1", "Physics", "Newton's Law of Universal Gravitation", "நியூட்டனின் பொது ஈர்ப்பு விதி",
            "F = G · (m₁m₂) / r²",
            "Every point mass attracts every other point mass proportional to product of masses and inversely proportional to square of distance.",
            "இரு நிறைகள் ஒன்றையொன்று அவற்றின் பெருக்கற்பலனுக்கு நேர்விகிதத்திலும் தொலைவின் வர்க்கத்திற்கு எதிர்விகிதத்திலும் ஈர்க்கின்றன.",
            "G = 6.6743 × 10⁻¹¹ N·m²/kg². Governs orbital trajectories from satellites to galaxies.",
            "G = 6.6743 × 10⁻¹¹ N·m²/kg². செயற்கைக்கோள் முதல் விண்மீன் திரள்கள் வரை சுற்றுப்பாதையை விளக்குகிறது.",
            "MIT OCW 8.01 Classical Mechanics"
        ),
        TheoryEntry("phy_2", "Physics", "Simple Pendulum Period", "தனி ஊசல் அலைவு நேரம்",
            "T = 2π √(L / g)",
            "For small angular displacements (θ < ~15°), the period of an ideal simple pendulum depends only on length L and gravitational acceleration g.",
            "சிறிய கோணங்களில் (θ < ~15°) ஊசலின் அலைவு நேரம் நீளம் L மற்றும் ஈர்ப்பு முடுக்கம் g மட்டுமே சார்ந்தது.",
            "Independent of bob mass. Frequency f = 1/T Hz.",
            "குண்டின் நிறையைச் சார்ந்ததல்ல. அதிர்வெண் f = 1/T Hz.",
            "Halliday & Resnick — Fundamentals of Physics"
        ),
        TheoryEntry("ast_1", "Astronomy", "Kepler's Third Law", "கெப்ளரின் மூன்றாம் விதி",
            "T² = (4π² / GM) · a³",
            "The square of a planet's orbital period is proportional to the cube of its semi-major axis around the central star.",
            "ஒரு கோளின் சுற்றுக்காலத்தின் வர்க்கம் அதன் அரை-பெரிய அச்சின் கனத்திற்கு நேர்விகிதத்தில் இருக்கும்.",
            "In Solar System units (years and AU), T² ≈ a³.",
            "சூரியக் குடும்ப அலகுகளில் (ஆண்டு மற்றும் AU), T² ≈ a³.",
            "NASA Solar System Exploration"
        ),
        TheoryEntry("mat_1", "Mathematics", "Quadratic Formula & Discriminant", "இருபடிச் சூத்திரம் & தன்மைகாட்டி",
            "x = (−b ± √(b² − 4ac)) / (2a)",
            "Solves ax² + bx + c = 0 for a ≠ 0. Δ = b² − 4ac determines whether roots are real distinct, repeated, or complex conjugates.",
            "a ≠ 0 எனில் ax² + bx + c = 0 சமன்பாட்டிற்கான தீர்வு. Δ = b² − 4ac மூலங்களின் தன்மையைக் காட்டுகிறது.",
            "Vertex sits at x = −b/(2a), the axis of symmetry.",
            "உச்சி மற்றும் சமச்சீர் அச்சு x = −b/(2a) இல் அமையும்.",
            "NCERT Class 10 / 11 Mathematics"
        ),
        TheoryEntry("che_1", "Chemistry", "pH Logarithmic Scale", "pH மடக்கை அளவுகோல்",
            "pH = −log₁₀[H⁺]",
            "Quantifies acidity or alkalinity as the negative base-10 logarithm of hydrogen ion activity in mol/L.",
            "ஹைட்ரஜன் அயனிச் செறிவின் எதிர்மறை பத்து அடிமான மடக்கையே pH எனப்படும்.",
            "Each unit drop increases [H⁺] concentration by a factor of 10×.",
            "ஒவ்வொரு 1 அலகு குறைவும் [H⁺] செறிவை 10 மடங்கு அதிகரிக்கும்.",
            "IUPAC Gold Book — Definition of pH"
        ),
        TheoryEntry("spc_1", "Space Science", "Tsiolkovsky Rocket Equation", "சியோல்கோவ்ஸ்கி ராக்கெட் சமன்பாடு",
            "Δv = vₑ · ln(m₀ / m_f)",
            "Calculates maximum velocity change of a rocket expelling propellant at exhaust velocity vₑ from initial mass m₀ to final dry mass m_f.",
            "எரிபொருள் வெளியேறும் வேகம் vₑ கொண்டு ராக்கெட்டின் அதிகபட்ச வேக மாற்றத்தைக் கணக்கிடுகிறது.",
            "Explains why multi-stage rockets shed empty tanks to reach orbit efficiently.",
            "பல நிலை ராக்கெட்டுகள் காலியான தொட்டிகளை ஏன் கழற்றி விடுகின்றன என்பதை விளக்குகிறது.",
            "NASA Glenn Research Center — Ideal Rocket Equation"
        ),
        TheoryEntry("res_1", "Research Methodology", "Scientific Method & Reproducibility", "அறிவியல் முறை மற்றும் மீள்தன்மை",
            "Observe → Hypothesize → Test → Analyze → Peer Review",
            "Structured evidence-driven cycle requiring falsifiable hypotheses, controlled variables, uncertainty analysis, and transparent citations.",
            "சோதிக்கக்கூடிய கருதுகோள், கட்டுப்படுத்தப்பட்ட மாறிகள் மற்றும் ஆதாரப்பூர்வமான தரவுப் பகுப்பாய்வு கொண்ட ஆய்வுச் சுழற்சி.",
            "Always distinguish correlation from causation and archive raw data checksums.",
            "தொடர்பையும் காரணத்தையும் வேறுபடுத்திக் காண்பதும் மூலத் தரவுகளைப் பாதுகாப்பதும் அவசியம்.",
            "National Academies — Responsible Conduct of Research"
        )
    )

    val supabaseSchemaSql = """
-- SAM CLUB Official Members Portal — Production Supabase Schema
-- Run inside Supabase SQL Editor (PostgreSQL 15+)

create extension if not exists pgcrypto;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  login_id text unique not null,
  full_name text not null,
  role text not null check (role in ('ADMIN','STUDENT')) default 'STUDENT',
  designation text default 'Student Researcher',
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.announcements (
  id bigint generated always as identity primary key,
  title_en text not null,
  title_ta text not null,
  body_en text not null,
  body_ta text not null,
  category text not null,
  author_id uuid references public.profiles(id),
  created_at timestamptz not null default now()
);

create table if not exists public.events (
  id bigint generated always as identity primary key,
  title_en text not null,
  title_ta text not null,
  description_en text not null,
  description_ta text not null,
  category text not null,
  event_month int not null check (event_month between 1 and 12),
  event_day int not null check (event_day between 1 and 31),
  duration_days int not null default 1,
  is_recurring_annual boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.quiz_attempts (
  id bigint generated always as identity primary key,
  member_id uuid references public.profiles(id) on delete cascade,
  category text not null,
  difficulty text not null,
  score int not null,
  total_questions int not null,
  elapsed_seconds int not null,
  created_at timestamptz not null default now()
);

create table if not exists public.myth_busters (
  id bigint generated always as identity primary key,
  category text not null,
  myth_en text not null,
  myth_ta text not null,
  fact_en text not null,
  fact_ta text not null,
  explanation_en text not null,
  explanation_ta text not null,
  reference_source text not null,
  submitted_by uuid references public.profiles(id),
  status text not null check (status in ('PENDING','APPROVED','REJECTED')) default 'PENDING',
  created_at timestamptz not null default now()
);

create table if not exists public.doubts (
  id bigint generated always as identity primary key,
  subject text not null,
  question_text text not null,
  author_id uuid references public.profiles(id) on delete set null,
  stars int not null default 0,
  created_at timestamptz not null default now()
);

create table if not exists public.doubt_answers (
  id bigint generated always as identity primary key,
  doubt_id bigint not null references public.doubts(id) on delete cascade,
  answer_text text not null,
  author_id uuid references public.profiles(id) on delete set null,
  is_verified boolean not null default false,
  created_at timestamptz not null default now()
);

create table if not exists public.projects (
  id bigint generated always as identity primary key,
  title text not null,
  student_id uuid references public.profiles(id) on delete set null,
  subject text not null,
  description text not null,
  objective text not null,
  methodology text not null,
  results text not null,
  status text not null check (status in ('PENDING','APPROVED','REJECTED')) default 'PENDING',
  created_at timestamptz not null default now()
);

create table if not exists public.portal_settings (
  id int primary key default 1 check (id = 1),
  header_title text not null default 'SAM AND RESEARCH',
  default_language text not null default 'EN',
  glow_intensity real not null default 0.85,
  reduced_motion boolean not null default false,
  updated_at timestamptz not null default now()
);

-- PERMANENT WEEKEND RESEARCH REPORTS ARCHIVE
create table if not exists public.research_reports (
  id bigint generated always as identity primary key,
  archive_code text unique not null,
  title text not null,
  summary text not null,
  content text not null,
  author_id uuid references public.profiles(id),
  category text not null,
  sha256_hash text not null,
  published_at timestamptz not null default now()
);

-- Immutability Trigger: blocks DELETE and UPDATE for all authenticated/anon roles.
-- Note: A privileged PostgreSQL superuser/owner can still alter triggers directly.
create or replace function public.block_report_mutation()
returns trigger language plpgsql as $$
begin
  raise exception 'Weekend research reports are permanently archived and immutable.';
end;
$$;

drop trigger if exists trg_block_report_delete on public.research_reports;
create trigger trg_block_report_delete
  before delete on public.research_reports
  for each row execute function public.block_report_mutation();

drop trigger if exists trg_block_report_update on public.research_reports;
create trigger trg_block_report_update
  before update on public.research_reports
  for each row execute function public.block_report_mutation();

-- Helper function for RLS role checks
create or replace function public.is_admin()
returns boolean language sql stable security definer as $$
  select exists (
    select 1 from public.profiles
    where id = auth.uid() and role = 'ADMIN' and is_active = true
  );
$$;

-- Enable Row Level Security
alter table public.profiles enable row level security;
alter table public.research_reports enable row level security;
alter table public.announcements enable row level security;
alter table public.events enable row level security;
alter table public.myth_busters enable row level security;
alter table public.projects enable row level security;
alter table public.doubts enable row level security;
alter table public.doubt_answers enable row level security;
alter table public.portal_settings enable row level security;

create policy "reports_read_members" on public.research_reports
  for select to authenticated using (true);
create policy "reports_insert_admin" on public.research_reports
  for insert to authenticated with check (public.is_admin());
-- Explicitly NO delete/update policy granted.
    """.trimIndent()

    val edgeFunctionTs = """
// supabase/functions/create-member/index.ts
import { createClient } from 'https://esm.sh/@supabase/supabase-js@2'

const corsHeaders = {
  'Access-Control-Allow-Origin': Deno.env.get('ALLOWED_ORIGIN') ?? '',
  'Access-Control-Allow-Headers': 'authorization, x-client-info, apikey, content-type',
}

Deno.serve(async (req) => {
  if (req.method === 'OPTIONS') return new Response('ok', { headers: corsHeaders })

  try {
    const authHeader = req.headers.get('Authorization')
    if (!authHeader) return new Response(JSON.stringify({ error: 'Unauthorized' }), { status: 401, headers: corsHeaders })

    const supabaseUrl = Deno.env.get('SUPABASE_URL')!
    const serviceKey = Deno.env.get('SUPABASE_SERVICE_ROLE_KEY')!
    const anonKey = Deno.env.get('SUPABASE_ANON_KEY')!

    const callerClient = createClient(supabaseUrl, anonKey, { global: { headers: { Authorization: authHeader } } })
    const { data: { user } } = await callerClient.auth.getUser()
    if (!user) return new Response(JSON.stringify({ error: 'Invalid session' }), { status: 401, headers: corsHeaders })

    const adminClient = createClient(supabaseUrl, serviceKey)
    const { data: callerProfile } = await adminClient.from('profiles').select('role,is_active').eq('id', user.id).single()
    if (!callerProfile?.is_active || callerProfile.role !== 'ADMIN') {
      return new Response(JSON.stringify({ error: 'Forbidden' }), { status: 403, headers: corsHeaders })
    }

    const { loginId, fullName, password, role, designation } = await req.json()
    const cleanId = String(loginId ?? '').trim().toLowerCase()
    if (cleanId.length < 3 || !password || String(password).length < 6) {
      return new Response(JSON.stringify({ error: 'Invalid input' }), { status: 400, headers: corsHeaders })
    }

    const { data: dup } = await adminClient.from('profiles').select('id').eq('login_id', cleanId).maybeSingle()
    if (dup) return new Response(JSON.stringify({ error: 'Duplicate login ID' }), { status: 409, headers: corsHeaders })

    const synthEmail = `${'$'}{cleanId}@samclub.rdgms.local`
    const { data: created, error: createErr } = await adminClient.auth.admin.createUser({
      email: synthEmail,
      password: String(password),
      email_confirm: true
    })
    if (createErr || !created.user) throw createErr

    await adminClient.from('profiles').insert({
      id: created.user.id,
      login_id: cleanId,
      full_name: String(fullName).trim(),
      role: role === 'ADMIN' ? 'ADMIN' : 'STUDENT',
      designation: String(designation ?? 'Student Researcher').trim(),
      is_active: true
    })

    return new Response(JSON.stringify({ ok: true, id: created.user.id }), { status: 201, headers: corsHeaders })
  } catch (err) {
    return new Response(JSON.stringify({ error: String(err) }), { status: 500, headers: corsHeaders })
  }
})
    """.trimIndent()

    val netlifyToml = """
[build]
  command = "npm run build"
  publish = "dist"

[[redirects]]
  from = "/*"
  to = "/index.html"
  status = 200

[[headers]]
  for = "/*"
  [headers.values]
    X-Content-Type-Options = "nosniff"
    Referrer-Policy = "strict-origin-when-cross-origin"
    X-Frame-Options = "DENY"
    """.trimIndent()
}
