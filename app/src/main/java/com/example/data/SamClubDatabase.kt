package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.security.CryptoUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        MemberEntity::class,
        AnnouncementEntity::class,
        EventEntity::class,
        QuizAttemptEntity::class,
        MythBusterEntity::class,
        DoubtEntity::class,
        DoubtAnswerEntity::class,
        WeekendReportEntity::class,
        ProjectEntity::class,
        PortalSettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SamClubDatabase : RoomDatabase() {
    abstract fun dao(): SamClubDao

    companion object {
        @Volatile
        private var INSTANCE: SamClubDatabase? = null
        private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        private const val REPORT_NO_DELETE_TRIGGER = """
            CREATE TRIGGER IF NOT EXISTS trg_block_report_delete
            BEFORE DELETE ON research_reports
            BEGIN
                SELECT RAISE(ABORT, 'Weekend research reports are permanently archived and cannot be deleted.');
            END;
        """

        private const val REPORT_NO_UPDATE_TRIGGER = """
            CREATE TRIGGER IF NOT EXISTS trg_block_report_update
            BEFORE UPDATE ON research_reports
            BEGIN
                SELECT RAISE(ABORT, 'Weekend research reports are locked and immutable after publication.');
            END;
        """

        fun getInstance(context: Context): SamClubDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SamClubDatabase::class.java,
                    "sam_club_portal.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.execSQL(REPORT_NO_DELETE_TRIGGER)
                            db.execSQL(REPORT_NO_UPDATE_TRIGGER)
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            db.execSQL(REPORT_NO_DELETE_TRIGGER)
                            db.execSQL(REPORT_NO_UPDATE_TRIGGER)
                            INSTANCE?.let { instance ->
                                dbScope.launch { seedIfNeeded(instance.dao()) }
                            }
                        }
                    })
                    .build()
                    .also { db ->
                        INSTANCE = db
                        dbScope.launch { seedIfNeeded(db.dao()) }
                    }
            }
        }

        private suspend fun seedIfNeeded(dao: SamClubDao) {
            // Seed only the confirmed initial admin account.
            // Second seed slot intentionally left disabled/unseeded per specification.
            if (dao.countMembers() == 0) {
                val salt = CryptoUtils.generateSaltHex()
                val adminPassword = charArrayOf('s', 'a', 'm', '@', '0', '0').concatToString()
                val passwordHash = CryptoUtils.hashPassword(adminPassword, salt)
                dao.insertMember(
                    MemberEntity(
                        loginId = "Maddy",
                        loginIdLower = "maddy",
                        fullName = "P. DHILIPAN",
                        role = "ADMIN",
                        designation = "Lead Administrator & Astrophysics Coordinator",
                        passwordHash = passwordHash,
                        passwordSalt = salt,
                        isActive = true,
                        isCoreAccount = true
                    )
                )
            }

            if (dao.countEvents() == 0) {
                dao.insertEvents(
                    listOf(
                        EventEntity(
                            titleEn = "National Mathematics Day",
                            titleTa = "தேசிய கணித தினம்",
                            descriptionEn = "Annual celebration honoring Srinivasa Ramanujan (born 22 December 1887). Special problem-solving colloquium and analytical puzzles.",
                            descriptionTa = "ஸ்ரீனிவாச ராமானுஜன் (டிசம்பர் 22, 1887) பிறந்தநாள் நினைவு. சிறப்பு கணித வினாடிவினா மற்றும் ஆய்வுக் கருத்தரங்கு.",
                            category = "Mathematics",
                            month = 12,
                            dayOfMonth = 22,
                            durationDays = 1,
                            isRecurringAnnual = true
                        ),
                        EventEntity(
                            titleEn = "National Science Day",
                            titleTa = "தேசிய அறிவியல் தினம்",
                            descriptionEn = "Commemorating Sir C. V. Raman's discovery of the Raman Effect (28 February 1928). Lab demonstrations and research poster sessions.",
                            descriptionTa = "சர் சி.வி. ராமன் அவர்களின் ராமன் விளைவு கண்டுபிடிப்பை (பிப்ரவரி 28, 1928) நினைவுகூரும் அறிவியல் கண்காட்சி.",
                            category = "Science",
                            month = 2,
                            dayOfMonth = 28,
                            durationDays = 1,
                            isRecurringAnnual = true
                        ),
                        EventEntity(
                            titleEn = "National Space Day (India)",
                            titleTa = "தேசிய விண்வெளி தினம் (இந்தியா)",
                            descriptionEn = "Celebrating Chandrayaan-3's historic lunar south-pole landing on 23 August 2023. Orbital mechanics briefing and sky-watch orientation.",
                            descriptionTa = "சந்திரயான்-3 நிலவின் தென் துருவத்தில் தரையிறங்கிய வரலாற்றுச் சாதனையை (ஆகஸ்ட் 23, 2023) கொண்டாடும் நாள்.",
                            category = "Astronomy",
                            month = 8,
                            dayOfMonth = 23,
                            durationDays = 1,
                            isRecurringAnnual = true
                        ),
                        EventEntity(
                            titleEn = "World Space Week",
                            titleTa = "உலக விண்வெளி வாரம்",
                            descriptionEn = "UN-declared global celebration of space science and technology observed annually from 4 October to 10 October.",
                            descriptionTa = "அக்டோபர் 4 முதல் அக்டோபர் 10 வரை ஆண்டுதோறும் உலகளவில் கொண்டாடப்படும் விண்வெளி அறிவியல் வாரம்.",
                            category = "Space Science",
                            month = 10,
                            dayOfMonth = 4,
                            durationDays = 7,
                            isRecurringAnnual = true
                        )
                    )
                )
            }

            if (dao.countMythBusters() == 0) {
                dao.insertMythBusters(
                    listOf(
                        MythBusterEntity(
                            category = "Astronomy",
                            mythEn = "The Great Wall of China is easily visible from the Moon with the naked eye.",
                            mythTa = "சீனப் பெருஞ்சுவரை நிலவில் இருந்து வெறும் கண்ணால் எளிதில் பார்க்க முடியும்.",
                            factEn = "False — Even from low Earth orbit, it is barely distinguishable without optical magnification.",
                            factTa = "தவறு — தாழ்வான பூமி சுற்றுப்பாதையில் இருந்தே உருப்பெருக்கி இன்றி அதைக் காண்பது மிகவும் கடினம்.",
                            explanationEn = "The wall is very long, but only ~5–10 m wide and shares the color of surrounding terrain. From 384,400 km away on the Moon, resolving it requires extreme telescope optics.",
                            explanationTa = "பெருஞ்சுவர் நீளமாக இருந்தாலும் 5–10 மீ அகலமே கொண்டது; நிலவின் 384,400 கி.மீ தொலைவிலிருந்து அதைக் காண சக்திவாய்ந்த தொலைநோக்கி தேவை.",
                            reference = "NASA Earth Observatory / Apollo Astronaut Reports",
                            submittedBy = "SAM Research Desk",
                            status = "APPROVED"
                        ),
                        MythBusterEntity(
                            category = "Astronomy",
                            mythEn = "Earth's seasons happen because Earth is closer to the Sun in summer.",
                            mythTa = "கோடைகாலத்தில் பூமி சூரியனுக்கு மிக அருகில் இருப்பதால்தான் பருவக்காலங்கள் உருவாகின்றன.",
                            factEn = "False — Seasons are caused by Earth's 23.44° axial tilt.",
                            factTa = "தவறு — பூமியின் அச்சு 23.44° சாய்ந்திருப்பதே பருவக்காலங்களுக்குக் காரணம்.",
                            explanationEn = "Earth actually reaches perihelion (closest point to the Sun) in early January during Northern Hemisphere winter. Axial tilt changes solar incidence angle and daylight length.",
                            explanationTa = "பூமி ஜனவரி தொடக்கத்திலேயே சூரியனுக்கு அருகில் (Perihelion) வருகிறது. அச்சுச் சாய்வின் காரணமாகவே சூரிய ஒளிக் கோணமும் பகல் நேர அளவும் மாறுகின்றன.",
                            reference = "NASA Space Place — What Causes the Seasons?",
                            submittedBy = "SAM Research Desk",
                            status = "APPROVED"
                        ),
                        MythBusterEntity(
                            category = "Physics",
                            mythEn = "Heavier objects always fall faster than lighter objects in a vacuum.",
                            mythTa = "வெற்றிடத்தில் கனமான பொருட்கள் லேசான பொருட்களைவிட எப்போதும் வேகமாக விழும்.",
                            factEn = "False — In a vacuum, all objects fall with identical gravitational acceleration (g ≈ 9.81 m/s²).",
                            factTa = "தவறு — வெற்றிடத்தில் அனைத்துப் பொருட்களும் ஒரே ஈர்ப்பு முடுக்கத்துடன் (g ≈ 9.81 m/s²) விழும்.",
                            explanationEn = "Air resistance slows lighter/broader shapes like feathers. Apollo 15 astronaut David Scott dropped a hammer and a falcon feather on the airless Moon and both struck simultaneously.",
                            explanationTa = "காற்றின் தடையே இறகுகளை மெதுவாக்குகிறது. காற்றில்லாத நிலவில் அப்போலோ 15 ஆய்வில் சுத்தியலும் இறகும் ஒரே நேரத்தில் தரையைத் தொட்டன.",
                            reference = "NASA Apollo 15 Hammer-Feather Experiment (1971)",
                            submittedBy = "SAM Research Desk",
                            status = "APPROVED"
                        ),
                        MythBusterEntity(
                            category = "Mathematics",
                            mythEn = "Division by zero equals infinity.",
                            mythTa = "பூஜ்ஜியத்தால் வகுத்தால் அதன் விடை முடிவிலி (∞) ஆகும்.",
                            factEn = "False — In standard real arithmetic, division by zero is undefined.",
                            factTa = "தவறு — சாதாரண மெய்யெண் கணிதத்தில் பூஜ்ஜியத்தால் வகுத்தல் வரையறுக்கப்படாதது.",
                            explanationEn = "If x/0 = k held, then 0 × k = x would have to be true for nonzero x, contradicting 0 × k = 0. Limits approaching 0 can diverge to +∞ or −∞ from opposite sides.",
                            explanationTa = "x/0 = k எனில் 0 × k = x என்று வரவேண்டும்; ஆனால் 0 × k எப்போதும் 0 என்பதால் முரண்பாடு ஏற்படுகிறது. இரு பக்க எல்லைகளும் வெவ்வேறு மதிப்புகளைத் தரும்.",
                            reference = "MIT OpenCourseWare — Single Variable Calculus",
                            submittedBy = "SAM Research Desk",
                            status = "APPROVED"
                        )
                    )
                )
            }

            dao.upsertPortalSettings(PortalSettingEntity())
        }
    }
}
