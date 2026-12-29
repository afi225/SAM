package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SamClubDao {

    // Members
    @Query("SELECT * FROM members ORDER BY CASE WHEN role = 'ADMIN' THEN 0 ELSE 1 END, fullName ASC")
    fun observeMembers(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members WHERE loginIdLower = :loginIdLower LIMIT 1")
    suspend fun getMemberByLoginId(loginIdLower: String): MemberEntity?

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: Int): MemberEntity?

    @Query("SELECT COUNT(*) FROM members")
    suspend fun countMembers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMember(member: MemberEntity): Long

    @Update
    suspend fun updateMember(member: MemberEntity)

    // Announcements
    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncement(id: Int)

    // Events
    @Query("SELECT * FROM events ORDER BY month ASC, dayOfMonth ASC")
    fun observeEvents(): Flow<List<EventEntity>>

    @Query("SELECT COUNT(*) FROM events")
    suspend fun countEvents(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    // Quiz Attempts
    @Query("SELECT * FROM quiz_attempts ORDER BY createdAt DESC LIMIT 50")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    // Myth Busters
    @Query("SELECT * FROM myth_busters ORDER BY createdAt DESC")
    fun observeAllMythBusters(): Flow<List<MythBusterEntity>>

    @Query("SELECT COUNT(*) FROM myth_busters")
    suspend fun countMythBusters(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMythBuster(item: MythBusterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMythBusters(items: List<MythBusterEntity>)

    @Query("UPDATE myth_busters SET status = :status WHERE id = :id")
    suspend fun updateMythBusterStatus(id: Int, status: String)

    // Doubts & Answers
    @Query("SELECT * FROM doubts ORDER BY createdAt DESC")
    fun observeDoubts(): Flow<List<DoubtEntity>>

    @Query("SELECT * FROM doubt_answers ORDER BY isVerified DESC, createdAt ASC")
    fun observeDoubtAnswers(): Flow<List<DoubtAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubt(doubt: DoubtEntity): Long

    @Query("UPDATE doubts SET stars = stars + 1 WHERE id = :id")
    suspend fun upvoteDoubt(id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubtAnswer(answer: DoubtAnswerEntity)

    @Query("UPDATE doubt_answers SET isVerified = :verified WHERE id = :id")
    suspend fun setAnswerVerified(id: Int, verified: Boolean)

    // Permanent Weekend Research Reports (STRICTLY NO DELETE METHOD)
    @Query("SELECT * FROM research_reports ORDER BY publishedAt DESC")
    fun observeReports(): Flow<List<WeekendReportEntity>>

    @Query("SELECT COUNT(*) FROM research_reports")
    suspend fun countReports(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReport(report: WeekendReportEntity): Long

    // Projects
    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity)

    @Query("UPDATE projects SET status = :status WHERE id = :id")
    suspend fun updateProjectStatus(id: Int, status: String)

    // Portal Settings
    @Query("SELECT * FROM portal_settings WHERE id = 1 LIMIT 1")
    fun observePortalSettings(): Flow<PortalSettingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPortalSettings(settings: PortalSettingEntity)
}
