package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.ActivityCalendarScreen
import com.example.ui.screens.AdminCommandCenterScreen
import com.example.ui.screens.AdminSettingsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DoubtWallScreen
import com.example.ui.screens.DuelScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MathSolverScreen
import com.example.ui.screens.MythBustersScreen
import com.example.ui.screens.NightSkyScreen
import com.example.ui.screens.PortalShell
import com.example.ui.screens.ProjectGalleryScreen
import com.example.ui.screens.QuizArenaScreen
import com.example.ui.screens.ScienceLabScreen
import com.example.ui.screens.TheoryLibraryScreen
import com.example.ui.screens.WeekendReportsScreen
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.SamClubTheme
import com.example.viewmodel.PortalRoute
import com.example.viewmodel.SamViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: SamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by viewModel.sessionPrefs.collectAsStateWithLifecycle()
            val user by viewModel.currentUser.collectAsStateWithLifecycle()
            val ready by viewModel.isSessionReady.collectAsStateWithLifecycle()
            val authError by viewModel.authErrorKey.collectAsStateWithLifecycle()
            val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
            val route by viewModel.currentRoute.collectAsStateWithLifecycle()
            val search by viewModel.globalSearch.collectAsStateWithLifecycle()
            val toast by viewModel.toastMessage.collectAsStateWithLifecycle()

            val members by viewModel.members.collectAsStateWithLifecycle()
            val announcements by viewModel.announcements.collectAsStateWithLifecycle()
            val events by viewModel.events.collectAsStateWithLifecycle()
            val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
            val myths by viewModel.mythBusters.collectAsStateWithLifecycle()
            val doubts by viewModel.doubts.collectAsStateWithLifecycle()
            val doubtAnswers by viewModel.doubtAnswers.collectAsStateWithLifecycle()
            val reports by viewModel.reports.collectAsStateWithLifecycle()
            val projects by viewModel.projects.collectAsStateWithLifecycle()
            val portalSettings by viewModel.portalSettings.collectAsStateWithLifecycle()

            val isTamil = prefs.language == "TA"
            val headerTitle = portalSettings?.headerTitle ?: "SAM AND RESEARCH"

            SamClubTheme(
                isTamil = isTamil,
                glowIntensity = prefs.glowIntensity,
                reducedMotion = prefs.reducedMotion
            ) {
                when {
                    !ready -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(CosmicVoid),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CyanPrimary)
                        }
                    }

                    user == null -> {
                        LoginScreen(
                            isTamil = isTamil,
                            errorKey = authError,
                            isBusy = authBusy,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onClearError = viewModel::clearAuthError,
                            onLogin = viewModel::login
                        )
                    }

                    else -> {
                        val activeUser = user!!
                        val isAdmin = activeUser.role == "ADMIN"

                        PortalShell(
                            user = activeUser,
                            headerTitle = headerTitle,
                            isTamil = isTamil,
                            glowIntensity = prefs.glowIntensity,
                            currentRoute = route,
                            searchQuery = search,
                            toastMessage = toast,
                            onClearToast = viewModel::clearToast,
                            onNavigate = viewModel::navigate,
                            onSearchChange = viewModel::updateSearch,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onToggleGlow = viewModel::toggleGlow,
                            onLogout = viewModel::logout
                        ) { activeRoute ->
                            when (activeRoute) {
                                PortalRoute.DASHBOARD -> DashboardScreen(
                                    user = activeUser,
                                    isTamil = isTamil,
                                    announcements = announcements,
                                    events = events,
                                    reportsCount = reports.size,
                                    doubtsCount = doubts.size,
                                    approvedProjectsCount = projects.count { it.status == "APPROVED" },
                                    quizAttemptsCount = quizAttempts.size,
                                    onNavigate = viewModel::navigate
                                )
                                PortalRoute.NIGHT_SKY -> NightSkyScreen(isTamil = isTamil)
                                PortalRoute.QUIZ_ARENA -> QuizArenaScreen(
                                    isTamil = isTamil,
                                    attempts = quizAttempts,
                                    onFinishAttempt = viewModel::recordQuizAttempt
                                )
                                PortalRoute.DUEL -> DuelScreen(isTamil = isTamil)
                                PortalRoute.MATH_SOLVER -> MathSolverScreen(isTamil = isTamil)
                                PortalRoute.MYTH_BUSTERS -> MythBustersScreen(
                                    isTamil = isTamil,
                                    allMyths = myths,
                                    onSubmitMyth = viewModel::submitMyth
                                )
                                PortalRoute.DOUBT_WALL -> DoubtWallScreen(
                                    isTamil = isTamil,
                                    isAdmin = isAdmin,
                                    doubts = doubts,
                                    answers = doubtAnswers,
                                    onPostDoubt = viewModel::postDoubt,
                                    onUpvote = viewModel::upvoteDoubt,
                                    onPostAnswer = viewModel::postAnswer,
                                    onToggleVerify = viewModel::toggleAnswerVerified
                                )
                                PortalRoute.WEEKEND_REPORTS -> WeekendReportsScreen(
                                    isTamil = isTamil,
                                    isAdmin = isAdmin,
                                    reports = reports,
                                    verifyIntegrity = viewModel::verifyReportIntegrity,
                                    onPublishReport = viewModel::publishReport
                                )
                                PortalRoute.SCIENCE_LAB -> ScienceLabScreen(isTamil = isTamil)
                                PortalRoute.THEORY_LIBRARY -> TheoryLibraryScreen(isTamil = isTamil)
                                PortalRoute.PROJECT_GALLERY -> ProjectGalleryScreen(
                                    isTamil = isTamil,
                                    allProjects = projects,
                                    onSubmitProject = viewModel::submitProject
                                )
                                PortalRoute.CALENDAR -> ActivityCalendarScreen(
                                    isTamil = isTamil,
                                    isAdmin = isAdmin,
                                    events = events,
                                    onAddEvent = viewModel::addEvent
                                )
                                PortalRoute.ADMIN_CENTER -> if (isAdmin) {
                                    AdminCommandCenterScreen(
                                        isTamil = isTamil,
                                        members = members,
                                        myths = myths,
                                        projects = projects,
                                        announcements = announcements,
                                        reportsCount = reports.size,
                                        onCreateMember = viewModel::createMember,
                                        onUpdateMember = viewModel::updateMember,
                                        onToggleMemberActive = viewModel::toggleMemberActive,
                                        onMythStatus = viewModel::updateMythStatus,
                                        onProjectStatus = viewModel::updateProjectStatus,
                                        onAddAnnouncement = viewModel::addAnnouncement,
                                        onDeleteAnnouncement = viewModel::deleteAnnouncement
                                    )
                                }
                                PortalRoute.ADMIN_SETTINGS -> if (isAdmin) {
                                    AdminSettingsScreen(
                                        isTamil = isTamil,
                                        settings = portalSettings,
                                        membersCount = members.size,
                                        activeMembersCount = members.count { it.isActive },
                                        reportsCount = reports.size,
                                        onSave = viewModel::savePortalSettings
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
