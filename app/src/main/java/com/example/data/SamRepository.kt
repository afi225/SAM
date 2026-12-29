package com.example.data

import com.example.security.CryptoUtils
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed interface AuthResult {
    data class Success(val member: MemberEntity) : AuthResult
    data class Error(val key: String) : AuthResult
}

sealed interface OpResult {
    data object Success : OpResult
    data class Error(val key: String) : OpResult
}

class SamRepository(
    private val dao: SamClubDao,
    val sessionStore: SessionStore
) {
    val members: Flow<List<MemberEntity>> = dao.observeMembers()
    val announcements: Flow<List<AnnouncementEntity>> = dao.observeAnnouncements()
    val events: Flow<List<EventEntity>> = dao.observeEvents()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
    val mythBusters: Flow<List<MythBusterEntity>> = dao.observeAllMythBusters()
    val doubts: Flow<List<DoubtEntity>> = dao.observeDoubts()
    val doubtAnswers: Flow<List<DoubtAnswerEntity>> = dao.observeDoubtAnswers()
    val reports: Flow<List<WeekendReportEntity>> = dao.observeReports()
    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val portalSettings: Flow<PortalSettingEntity?> = dao.observePortalSettings()

    suspend fun getMemberById(id: Int): MemberEntity? = dao.getMemberById(id)

    suspend fun authenticate(rawLoginId: String, password: String): AuthResult {
        val trimmedId = rawLoginId.trim()
        if (trimmedId.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("err_empty_credentials")
        }
        val member = dao.getMemberByLoginId(trimmedId.lowercase(Locale.ROOT))
            ?: return AuthResult.Error("err_invalid_credentials")
        if (!member.isActive) {
            return AuthResult.Error("err_account_deactivated")
        }
        // Case-sensitive password verification using PBKDF2 + constant-time comparison
        val ok = CryptoUtils.verifyPassword(password, member.passwordSalt, member.passwordHash)
        if (!ok) {
            return AuthResult.Error("err_invalid_credentials")
        }
        sessionStore.setActiveMemberId(member.id)
        return AuthResult.Success(member)
    }

    suspend fun logout() {
        sessionStore.setActiveMemberId(null)
    }

    suspend fun createMember(
        loginId: String,
        fullName: String,
        role: String,
        designation: String,
        password: String
    ): OpResult {
        val cleanId = loginId.trim()
        val cleanName = fullName.trim()
        if (cleanId.length < 3 || cleanName.length < 2 || password.length < 6) {
            return OpResult.Error("err_invalid_member_input")
        }
        val normalizedRole = if (role.equals("ADMIN", ignoreCase = true)) "ADMIN" else "STUDENT"
        val existing = dao.getMemberByLoginId(cleanId.lowercase(Locale.ROOT))
        if (existing != null) {
            return OpResult.Error("err_duplicate_login_id")
        }
        val salt = CryptoUtils.generateSaltHex()
        val hash = CryptoUtils.hashPassword(password, salt)
        dao.insertMember(
            MemberEntity(
                loginId = cleanId,
                loginIdLower = cleanId.lowercase(Locale.ROOT),
                fullName = cleanName,
                role = normalizedRole,
                designation = designation.trim().ifEmpty {
                    if (normalizedRole == "ADMIN") "Research Administrator" else "Student Researcher"
                },
                passwordHash = hash,
                passwordSalt = salt,
                isActive = true,
                isCoreAccount = false
            )
        )
        return OpResult.Success
    }

    suspend fun updateMember(
        member: MemberEntity,
        newLoginId: String,
        newFullName: String,
        newRole: String,
        newDesignation: String,
        newPasswordOptional: String
    ): OpResult {
        val cleanId = newLoginId.trim()
        val cleanName = newFullName.trim()
        if (cleanId.length < 3 || cleanName.length < 2) {
            return OpResult.Error("err_invalid_member_input")
        }
        val existing = dao.getMemberByLoginId(cleanId.lowercase(Locale.ROOT))
        if (existing != null && existing.id != member.id) {
            return OpResult.Error("err_duplicate_login_id")
        }
        if (newPasswordOptional.isNotEmpty() && newPasswordOptional.length < 6) {
            return OpResult.Error("err_password_short")
        }
        val (salt, hash) = if (newPasswordOptional.isNotEmpty()) {
            val s = CryptoUtils.generateSaltHex()
            s to CryptoUtils.hashPassword(newPasswordOptional, s)
        } else {
            member.passwordSalt to member.passwordHash
        }
        val roleToSave = if (member.isCoreAccount) "ADMIN" else {
            if (newRole.equals("ADMIN", ignoreCase = true)) "ADMIN" else "STUDENT"
        }
        dao.updateMember(
            member.copy(
                loginId = cleanId,
                loginIdLower = cleanId.lowercase(Locale.ROOT),
                fullName = cleanName,
                role = roleToSave,
                designation = newDesignation.trim().ifEmpty { member.designation },
                passwordSalt = salt,
                passwordHash = hash
            )
        )
        return OpResult.Success
    }

    suspend fun toggleMemberActive(member: MemberEntity): OpResult {
        if (member.isCoreAccount) return OpResult.Error("err_core_account_protected")
        dao.updateMember(member.copy(isActive = !member.isActive))
        return OpResult.Success
    }

    suspend fun publishReport(
        actor: MemberEntity,
        title: String,
        summary: String,
        content: String,
        category: String
    ): OpResult {
        if (actor.role != "ADMIN") return OpResult.Error("err_admin_only")
        if (title.trim().length < 4 || summary.trim().length < 10 || content.trim().length < 20) {
            return OpResult.Error("err_invalid_report")
        }
        val now = System.currentTimeMillis()
        val count = dao.countReports() + 1
        val dateCode = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }.format(Date(now))
        val archiveCode = "SAM-WR-$dateCode-${"%03d".format(count)}"
        val canonicalPayload = listOf(
            archiveCode,
            title.trim(),
            summary.trim(),
            content.trim(),
            actor.fullName,
            category.trim(),
            now.toString()
        ).joinToString("|")
        val hash = CryptoUtils.sha256Hex(canonicalPayload)

        dao.insertReport(
            WeekendReportEntity(
                archiveCode = archiveCode,
                title = title.trim(),
                summary = summary.trim(),
                content = content.trim(),
                authorName = actor.fullName,
                authorRole = actor.designation,
                category = category.trim(),
                publishedAt = now,
                sha256Hash = hash,
                isLocked = true
            )
        )
        return OpResult.Success
    }

    fun verifyReportIntegrity(report: WeekendReportEntity): Boolean {
        val canonicalPayload = listOf(
            report.archiveCode,
            report.title,
            report.summary,
            report.content,
            report.authorName,
            report.category,
            report.publishedAt.toString()
        ).joinToString("|")
        return CryptoUtils.sha256Hex(canonicalPayload) == report.sha256Hash
    }

    suspend fun addAnnouncement(
        actor: MemberEntity,
        titleEn: String,
        titleTa: String,
        bodyEn: String,
        bodyTa: String,
        category: String
    ): OpResult {
        if (actor.role != "ADMIN") return OpResult.Error("err_admin_only")
        if (titleEn.trim().length < 3 || bodyEn.trim().length < 6) {
            return OpResult.Error("err_fill_required")
        }
        dao.insertAnnouncement(
            AnnouncementEntity(
                titleEn = titleEn.trim(),
                titleTa = titleTa.trim().ifEmpty { titleEn.trim() },
                bodyEn = bodyEn.trim(),
                bodyTa = bodyTa.trim().ifEmpty { bodyEn.trim() },
                category = category.trim(),
                authorName = actor.fullName
            )
        )
        return OpResult.Success
    }

    suspend fun deleteAnnouncement(actor: MemberEntity, id: Int): OpResult {
        if (actor.role != "ADMIN") return OpResult.Error("err_admin_only")
        dao.deleteAnnouncement(id)
        return OpResult.Success
    }

    suspend fun addEvent(
        actor: MemberEntity,
        titleEn: String,
        titleTa: String,
        descEn: String,
        descTa: String,
        category: String,
        month: Int,
        day: Int,
        durationDays: Int
    ): OpResult {
        if (actor.role != "ADMIN") return OpResult.Error("err_admin_only")
        if (titleEn.trim().length < 3 || month !in 1..12 || day !in 1..31) {
            return OpResult.Error("err_fill_required")
        }
        dao.insertEvent(
            EventEntity(
                titleEn = titleEn.trim(),
                titleTa = titleTa.trim().ifEmpty { titleEn.trim() },
                descriptionEn = descEn.trim(),
                descriptionTa = descTa.trim().ifEmpty { descEn.trim() },
                category = category.trim(),
                month = month,
                dayOfMonth = day,
                durationDays = durationDays.coerceIn(1, 30),
                isRecurringAnnual = true
            )
        )
        return OpResult.Success
    }

    suspend fun recordQuizAttempt(
        member: MemberEntity,
        category: String,
        difficulty: String,
        score: Int,
        total: Int,
        elapsedSeconds: Int
    ) {
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                memberId = member.id,
                memberName = member.fullName,
                category = category,
                difficulty = difficulty,
                score = score,
                totalQuestions = total,
                elapsedSeconds = elapsedSeconds
            )
        )
    }

    suspend fun submitMythBuster(
        actor: MemberEntity,
        category: String,
        mythEn: String,
        mythTa: String,
        factEn: String,
        factTa: String,
        explanationEn: String,
        explanationTa: String,
        reference: String
    ): OpResult {
        if (mythEn.trim().length < 8 || factEn.trim().length < 5 || explanationEn.trim().length < 10) {
            return OpResult.Error("err_fill_required")
        }
        dao.insertMythBuster(
            MythBusterEntity(
                category = category,
                mythEn = mythEn.trim(),
                mythTa = mythTa.trim().ifEmpty { mythEn.trim() },
                factEn = factEn.trim(),
                factTa = factTa.trim().ifEmpty { factEn.trim() },
                explanationEn = explanationEn.trim(),
                explanationTa = explanationTa.trim().ifEmpty { explanationEn.trim() },
                reference = reference.trim().ifEmpty { "Member Submission — Pending Verification" },
                submittedBy = actor.fullName,
                status = if (actor.role == "ADMIN") "APPROVED" else "PENDING"
            )
        )
        return OpResult.Success
    }

    suspend fun updateMythStatus(actor: MemberEntity, id: Int, status: String): OpResult {
        if (actor.role != "ADMIN") return OpResult.Error("err_admin_only")
        dao.updateMythBusterStatus(id, status)
        return OpResult.Success
    }

    suspend fun postDoubt(actor: MemberEntity, subject: String, question: String, existing: List<DoubtEntity>): OpResult {
        val clean = question.trim()
        if (clean.length < 8) return OpResult.Error("err_fill_required")
        val dup = existing.any { it.questionText.equals(clean, ignoreCase = true) }
        if (dup) return OpResult.Error("err_duplicate_doubt")
        dao.insertDoubt(
            DoubtEntity(
                subject = subject,
                questionText = clean,
                authorId = actor.id,
                authorName = actor.fullName
            )
        )
        return OpResult.Success
    }

    suspend fun upvoteDoubt(id: Int) = dao.upvoteDoubt(id)

    suspend fun postAnswer(actor: MemberEntity, doubtId: Int, text: String): OpResult {
        val clean = text.trim()
        if (clean.length < 3) return OpResult.Error("err_fill_required")
        dao.insertDoubtAnswer(
            DoubtAnswerEntity(
                doubtId = doubtId,
                answerText = clean,
                authorId = actor.id,
                authorName = actor.fullName,
                authorRole = actor.role,
                isVerified = actor.role == "ADMIN"
            )
        )
        return OpResult.Success
    }

    suspend fun toggleAnswerVerified(actor: MemberEntity, answerId: Int, verified: Boolean): OpResult {
        if (actor.role != "ADMIN") return OpResult.Error("err_admin_only")
        dao.setAnswerVerified(answerId, verified)
        return OpResult.Success
    }

    suspend fun submitProject(
        actor: MemberEntity,
        title: String,
        subject: String,
        description: String,
        objective: String,
        methodology: String,
        results: String,
        attachmentNote: String
    ): OpResult {
        if (title.trim().length < 4 || description.trim().length < 10 || objective.trim().length < 6) {
            return OpResult.Error("err_fill_required")
        }
        dao.insertProject(
            ProjectEntity(
                title = title.trim(),
                studentName = actor.fullName,
                studentId = actor.id,
                subject = subject,
                description = description.trim(),
                objective = objective.trim(),
                methodology = methodology.trim().ifEmpty { "Standard experimental/analytical procedure." },
                results = results.trim().ifEmpty { "Preliminary results recorded." },
                attachmentNote = attachmentNote.trim(),
                status = if (actor.role == "ADMIN") "APPROVED" else "PENDING"
            )
        )
        return OpResult.Success
    }

    suspend fun updateProjectStatus(actor: MemberEntity, id: Int, status: String): OpResult {
        if (actor.role != "ADMIN") return OpResult.Error("err_admin_only")
        dao.updateProjectStatus(id, status)
        return OpResult.Success
    }

    suspend fun savePortalSettings(
        actor: MemberEntity,
        headerTitle: String,
        defaultLanguage: String,
        glowIntensity: Float,
        reducedMotion: Boolean
    ): OpResult {
        if (actor.role != "ADMIN") return OpResult.Error("err_admin_only")
        val cleanTitle = headerTitle.trim().ifEmpty { "SAM AND RESEARCH" }
        dao.upsertPortalSettings(
            PortalSettingEntity(
                id = 1,
                headerTitle = cleanTitle,
                defaultLanguage = if (defaultLanguage == "TA") "TA" else "EN",
                glowIntensity = glowIntensity.coerceIn(0f, 1f),
                reducedMotion = reducedMotion,
                archiveLockEnforced = true,
                updatedAt = System.currentTimeMillis()
            )
        )
        sessionStore.setLanguage(if (defaultLanguage == "TA") "TA" else "EN")
        sessionStore.setGlowIntensity(glowIntensity)
        sessionStore.setReducedMotion(reducedMotion)
        return OpResult.Success
    }
}
