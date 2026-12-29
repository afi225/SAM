package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnnouncementEntity
import com.example.data.AuthResult
import com.example.data.DoubtAnswerEntity
import com.example.data.DoubtEntity
import com.example.data.EventEntity
import com.example.data.MemberEntity
import com.example.data.MythBusterEntity
import com.example.data.OpResult
import com.example.data.PortalSettingEntity
import com.example.data.ProjectEntity
import com.example.data.QuizAttemptEntity
import com.example.data.SamClubDatabase
import com.example.data.SamRepository
import com.example.data.SessionPrefs
import com.example.data.SessionStore
import com.example.data.WeekendReportEntity
import com.example.i18n.SamStrings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PortalRoute(val titleKey: String, val adminOnly: Boolean = false) {
    DASHBOARD("nav_dashboard"),
    NIGHT_SKY("nav_night_sky"),
    QUIZ_ARENA("nav_quiz"),
    DUEL("nav_duel"),
    MATH_SOLVER("nav_math"),
    MYTH_BUSTERS("nav_myths"),
    DOUBT_WALL("nav_doubts"),
    WEEKEND_REPORTS("nav_reports"),
    SCIENCE_LAB("nav_lab"),
    THEORY_LIBRARY("nav_library"),
    PROJECT_GALLERY("nav_gallery"),
    CALENDAR("nav_calendar"),
    ADMIN_CENTER("nav_admin", adminOnly = true),
    ADMIN_SETTINGS("nav_settings", adminOnly = true)
}

class SamViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SamClubDatabase.getInstance(application)
    private val sessionStore = SessionStore(application)
    private val repo = SamRepository(db.dao(), sessionStore)

    val sessionPrefs: StateFlow<SessionPrefs> = sessionStore.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionPrefs())

    private val _currentUser = MutableStateFlow<MemberEntity?>(null)
    val currentUser: StateFlow<MemberEntity?> = _currentUser.asStateFlow()

    private val _isSessionReady = MutableStateFlow(false)
    val isSessionReady: StateFlow<Boolean> = _isSessionReady.asStateFlow()

    private val _authErrorKey = MutableStateFlow<String?>(null)
    val authErrorKey: StateFlow<String?> = _authErrorKey.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _currentRoute = MutableStateFlow(PortalRoute.DASHBOARD)
    val currentRoute: StateFlow<PortalRoute> = _currentRoute.asStateFlow()

    private val _globalSearch = MutableStateFlow("")
    val globalSearch: StateFlow<String> = _globalSearch.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val members: StateFlow<List<MemberEntity>> = repo.members
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repo.announcements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<EventEntity>> = repo.events
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = repo.quizAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mythBusters: StateFlow<List<MythBusterEntity>> = repo.mythBusters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doubts: StateFlow<List<DoubtEntity>> = repo.doubts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doubtAnswers: StateFlow<List<DoubtAnswerEntity>> = repo.doubtAnswers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<WeekendReportEntity>> = repo.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects: StateFlow<List<ProjectEntity>> = repo.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val portalSettings: StateFlow<PortalSettingEntity?> = repo.portalSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PortalSettingEntity())

    init {
        viewModelScope.launch {
            val prefs = sessionStore.prefsFlow.first()
            prefs.activeMemberId?.let { id ->
                val user = repo.getMemberById(id)
                if (user != null && user.isActive) {
                    _currentUser.value = user
                } else {
                    sessionStore.setActiveMemberId(null)
                }
            }
            _isSessionReady.value = true
        }
        // Keep active member synced if edited or deactivated by admin
        viewModelScope.launch {
            repo.members.collect { list ->
                val active = _currentUser.value ?: return@collect
                val updated = list.find { it.id == active.id }
                if (updated == null || !updated.isActive) {
                    _currentUser.value = null
                    sessionStore.setActiveMemberId(null)
                    _currentRoute.value = PortalRoute.DASHBOARD
                } else {
                    _currentUser.value = updated
                    if (updated.role != "ADMIN" && _currentRoute.value.adminOnly) {
                        _currentRoute.value = PortalRoute.DASHBOARD
                    }
                }
            }
        }
    }

    private fun isTamil(): Boolean = sessionPrefs.value.language == "TA"
    private fun showMsg(keyOrText: String, isKey: Boolean = true) {
        _toastMessage.value = if (isKey) SamStrings.get(keyOrText, isTamil()) else keyOrText
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearAuthError() {
        _authErrorKey.value = null
    }

    fun navigate(route: PortalRoute) {
        val user = _currentUser.value ?: return
        if (route.adminOnly && user.role != "ADMIN") {
            showMsg("err_admin_only")
            return
        }
        _currentRoute.value = route
    }

    fun updateSearch(query: String) {
        _globalSearch.value = query
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (sessionPrefs.value.language == "TA") "EN" else "TA"
            sessionStore.setLanguage(next)
        }
    }

    fun toggleGlow() {
        viewModelScope.launch {
            val current = sessionPrefs.value.glowIntensity
            val next = when {
                current > 0.6f -> 0.35f
                current > 0.1f -> 0f
                else -> 0.9f
            }
            sessionStore.setGlowIntensity(next)
        }
    }

    fun setGlowIntensity(value: Float) {
        viewModelScope.launch { sessionStore.setGlowIntensity(value) }
    }

    fun setReducedMotion(value: Boolean) {
        viewModelScope.launch { sessionStore.setReducedMotion(value) }
    }

    fun login(loginId: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authErrorKey.value = null
            when (val res = repo.authenticate(loginId, password)) {
                is AuthResult.Success -> {
                    _currentUser.value = res.member
                    _currentRoute.value = PortalRoute.DASHBOARD
                }
                is AuthResult.Error -> {
                    _authErrorKey.value = res.key
                }
            }
            _authBusy.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _currentUser.value = null
            _authErrorKey.value = null
            _currentRoute.value = PortalRoute.DASHBOARD
            _globalSearch.value = ""
        }
    }

    fun verifyReportIntegrity(report: WeekendReportEntity): Boolean = repo.verifyReportIntegrity(report)

    // Member Management (Admin only)
    fun createMember(
        loginId: String,
        fullName: String,
        role: String,
        designation: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        val actor = _currentUser.value ?: return
        if (actor.role != "ADMIN") { showMsg("err_admin_only"); return }
        viewModelScope.launch {
            when (val res = repo.createMember(loginId, fullName, role, designation, password)) {
                OpResult.Success -> {
                    showMsg(if (isTamil()) "உறுப்பினர் உருவாக்கப்பட்டார்." else "Member account created.", isKey = false)
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    fun updateMember(
        member: MemberEntity,
        newLoginId: String,
        newFullName: String,
        newRole: String,
        newDesignation: String,
        newPasswordOptional: String,
        onSuccess: () -> Unit
    ) {
        val actor = _currentUser.value ?: return
        if (actor.role != "ADMIN") { showMsg("err_admin_only"); return }
        viewModelScope.launch {
            when (val res = repo.updateMember(member, newLoginId, newFullName, newRole, newDesignation, newPasswordOptional)) {
                OpResult.Success -> {
                    showMsg(if (isTamil()) "உறுப்பினர் விவரம் புதுப்பிக்கப்பட்டது." else "Member updated.", isKey = false)
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    fun toggleMemberActive(member: MemberEntity) {
        val actor = _currentUser.value ?: return
        if (actor.role != "ADMIN") { showMsg("err_admin_only"); return }
        viewModelScope.launch {
            when (val res = repo.toggleMemberActive(member)) {
                OpResult.Success -> {
                    showMsg(
                        if (isTamil()) "கணக்கு நிலை மாற்றப்பட்டது." else "Account status updated.",
                        isKey = false
                    )
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    // Announcements & Events
    fun addAnnouncement(titleEn: String, titleTa: String, bodyEn: String, bodyTa: String, category: String, onSuccess: () -> Unit) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.addAnnouncement(actor, titleEn, titleTa, bodyEn, bodyTa, category)) {
                OpResult.Success -> {
                    showMsg(if (isTamil()) "அறிவிப்பு வெளியிடப்பட்டது." else "Bulletin published.", isKey = false)
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    fun deleteAnnouncement(id: Int) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repo.deleteAnnouncement(actor, id)
        }
    }

    fun addEvent(titleEn: String, titleTa: String, descEn: String, descTa: String, category: String, month: Int, day: Int, durationDays: Int, onSuccess: () -> Unit) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.addEvent(actor, titleEn, titleTa, descEn, descTa, category, month, day, durationDays)) {
                OpResult.Success -> {
                    showMsg(if (isTamil()) "நிகழ்வு சேர்க்கப்பட்டது." else "Event scheduled.", isKey = false)
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    // Quiz
    fun recordQuizAttempt(category: String, difficulty: String, score: Int, total: Int, elapsedSeconds: Int) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repo.recordQuizAttempt(actor, category, difficulty, score, total, elapsedSeconds)
        }
    }

    // Myth Busters
    fun submitMyth(
        category: String,
        mythEn: String,
        mythTa: String,
        factEn: String,
        factTa: String,
        explanationEn: String,
        explanationTa: String,
        reference: String,
        onSuccess: () -> Unit
    ) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.submitMythBuster(actor, category, mythEn, mythTa, factEn, factTa, explanationEn, explanationTa, reference)) {
                OpResult.Success -> {
                    showMsg(
                        if (actor.role == "ADMIN")
                            (if (isTamil()) "வெளியிடப்பட்டது." else "Myth buster published.")
                        else
                            (if (isTamil()) "நிர்வாகி ஒப்புதலுக்காக அனுப்பப்பட்டது." else "Submitted for admin approval."),
                        isKey = false
                    )
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    fun updateMythStatus(id: Int, status: String) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.updateMythStatus(actor, id, status)) {
                OpResult.Success -> showMsg(if (isTamil()) "நிலை மாற்றப்பட்டது." else "Status updated.", isKey = false)
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    // Doubts
    fun postDoubt(subject: String, question: String, onSuccess: () -> Unit) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.postDoubt(actor, subject, question, doubts.value)) {
                OpResult.Success -> {
                    showMsg(if (isTamil()) "கேள்வி பதிவு செய்யப்பட்டது." else "Question posted.", isKey = false)
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    fun upvoteDoubt(id: Int) {
        viewModelScope.launch { repo.upvoteDoubt(id) }
    }

    fun postAnswer(doubtId: Int, text: String, onSuccess: () -> Unit) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.postAnswer(actor, doubtId, text)) {
                OpResult.Success -> {
                    showMsg(if (isTamil()) "பதில் சேர்க்கப்பட்டது." else "Answer posted.", isKey = false)
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    fun toggleAnswerVerified(answerId: Int, verified: Boolean) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.toggleAnswerVerified(actor, answerId, verified)) {
                OpResult.Success -> showMsg(if (isTamil()) "சரிபார்ப்பு நிலை மாற்றப்பட்டது." else "Verification updated.", isKey = false)
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    // Weekend Reports (Strictly NO delete action)
    fun publishReport(title: String, summary: String, content: String, category: String, onSuccess: () -> Unit) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.publishReport(actor, title, summary, content, category)) {
                OpResult.Success -> {
                    showMsg("report_published")
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    // Projects
    fun submitProject(
        title: String,
        subject: String,
        description: String,
        objective: String,
        methodology: String,
        results: String,
        attachmentNote: String,
        onSuccess: () -> Unit
    ) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.submitProject(actor, title, subject, description, objective, methodology, results, attachmentNote)) {
                OpResult.Success -> {
                    showMsg(
                        if (actor.role == "ADMIN")
                            (if (isTamil()) "திட்டம் வெளியிடப்பட்டது." else "Project published.")
                        else
                            (if (isTamil()) "ஒப்புதலுக்காக அனுப்பப்பட்டது." else "Project submitted for review."),
                        isKey = false
                    )
                    onSuccess()
                }
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    fun updateProjectStatus(id: Int, status: String) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.updateProjectStatus(actor, id, status)) {
                OpResult.Success -> showMsg(if (isTamil()) "திட்ட நிலை மாற்றப்பட்டது." else "Project status updated.", isKey = false)
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }

    // Admin Settings
    fun savePortalSettings(headerTitle: String, defaultLanguage: String, glowIntensity: Float, reducedMotion: Boolean) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repo.savePortalSettings(actor, headerTitle, defaultLanguage, glowIntensity, reducedMotion)) {
                OpResult.Success -> showMsg("settings_saved")
                is OpResult.Error -> showMsg(res.key)
            }
        }
    }
}
