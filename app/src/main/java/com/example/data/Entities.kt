package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "members",
    indices = [Index(value = ["loginIdLower"], unique = true)]
)
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val loginId: String,
    val loginIdLower: String,
    val fullName: String,
    val role: String, // "ADMIN" or "STUDENT"
    val designation: String,
    val passwordHash: String,
    val passwordSalt: String,
    val isActive: Boolean = true,
    val isCoreAccount: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleEn: String,
    val titleTa: String,
    val bodyEn: String,
    val bodyTa: String,
    val category: String,
    val authorName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val category: String,
    val month: Int, // 1..12
    val dayOfMonth: Int,
    val durationDays: Int = 1,
    val isRecurringAnnual: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int,
    val memberName: String,
    val category: String,
    val difficulty: String,
    val score: Int,
    val totalQuestions: Int,
    val elapsedSeconds: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "myth_busters")
data class MythBusterEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // Astronomy, Physics, Mathematics
    val mythEn: String,
    val mythTa: String,
    val factEn: String,
    val factTa: String,
    val explanationEn: String,
    val explanationTa: String,
    val reference: String,
    val submittedBy: String,
    val status: String = "APPROVED", // PENDING, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "doubts")
data class DoubtEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val questionText: String,
    val authorId: Int,
    val authorName: String,
    val stars: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "doubt_answers",
    foreignKeys = [
        ForeignKey(
            entity = DoubtEntity::class,
            parentColumns = ["id"],
            childColumns = ["doubtId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("doubtId")]
)
data class DoubtAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val doubtId: Int,
    val answerText: String,
    val authorId: Int,
    val authorName: String,
    val authorRole: String,
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "research_reports",
    indices = [Index(value = ["archiveCode"], unique = true)]
)
data class WeekendReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val archiveCode: String,
    val title: String,
    val summary: String,
    val content: String,
    val authorName: String,
    val authorRole: String,
    val category: String,
    val publishedAt: Long = System.currentTimeMillis(),
    val sha256Hash: String,
    val isLocked: Boolean = true
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val studentName: String,
    val studentId: Int,
    val subject: String,
    val description: String,
    val objective: String,
    val methodology: String,
    val results: String,
    val attachmentNote: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "portal_settings")
data class PortalSettingEntity(
    @PrimaryKey val id: Int = 1,
    val headerTitle: String = "SAM AND RESEARCH",
    val defaultLanguage: String = "EN",
    val glowIntensity: Float = 0.85f,
    val reducedMotion: Boolean = false,
    val archiveLockEnforced: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)
