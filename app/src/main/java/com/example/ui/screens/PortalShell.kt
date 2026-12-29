package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MemberEntity
import com.example.i18n.SamStrings
import com.example.ui.components.SamClubLogo
import com.example.ui.components.StarfieldBackground
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite
import com.example.viewmodel.PortalRoute
import kotlinx.coroutines.launch

fun routeIcon(route: PortalRoute): ImageVector = when (route) {
    PortalRoute.DASHBOARD -> Icons.Rounded.Dashboard
    PortalRoute.NIGHT_SKY -> Icons.Rounded.Explore
    PortalRoute.QUIZ_ARENA -> Icons.Rounded.Quiz
    PortalRoute.DUEL -> Icons.Rounded.SportsEsports
    PortalRoute.MATH_SOLVER -> Icons.Rounded.Functions
    PortalRoute.MYTH_BUSTERS -> Icons.Rounded.FactCheck
    PortalRoute.DOUBT_WALL -> Icons.Rounded.Forum
    PortalRoute.WEEKEND_REPORTS -> Icons.Rounded.Description
    PortalRoute.SCIENCE_LAB -> Icons.Rounded.Science
    PortalRoute.THEORY_LIBRARY -> Icons.Rounded.MenuBook
    PortalRoute.PROJECT_GALLERY -> Icons.Rounded.RocketLaunch
    PortalRoute.CALENDAR -> Icons.Rounded.CalendarMonth
    PortalRoute.ADMIN_CENTER -> Icons.Rounded.AdminPanelSettings
    PortalRoute.ADMIN_SETTINGS -> Icons.Rounded.Settings
}

@Composable
fun PortalShell(
    user: MemberEntity,
    headerTitle: String,
    isTamil: Boolean,
    glowIntensity: Float,
    currentRoute: PortalRoute,
    searchQuery: String,
    toastMessage: String?,
    onClearToast: () -> Unit,
    onNavigate: (PortalRoute) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleGlow: () -> Unit,
    onLogout: () -> Unit,
    content: @Composable (PortalRoute) -> Unit
) {
    val isAdmin = user.role == "ADMIN"
    val visibleRoutes = remember(isAdmin) {
        PortalRoute.entries.filter { !it.adminOnly || isAdmin }
    }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSearch by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        if (!toastMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMessage)
            onClearToast()
        }
    }

    // Back handler returns to Dashboard from any secondary screen
    BackHandler(enabled = currentRoute != PortalRoute.DASHBOARD || drawerState.isOpen) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            onNavigate(PortalRoute.DASHBOARD)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp
        val isMedium = maxWidth in 600.dp..839.dp
        val isCompact = maxWidth < 600.dp

        val sidebarContent: @Composable (Boolean) -> Unit = { inDrawer ->
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(if (inDrawer) 292.dp else 248.dp)
                    .background(CosmicNavy.copy(alpha = 0.96f))
                    .statusBarsPadding()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    SamClubLogo(size = 44.dp, showSymbols = false)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyanPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = SamStrings.get("club_short", isTamil),
                            style = MaterialTheme.typography.labelSmall,
                            color = StarlightMuted
                        )
                    }
                    if (inDrawer) {
                        IconButton(onClick = { scope.launch { drawerState.close() } }) {
                            Icon(Icons.Rounded.Close, contentDescription = SamStrings.get("close", isTamil), tint = StarlightSlate)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Active member badge card
                Surface(
                    color = CosmicSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (isAdmin) NebulaViolet.copy(alpha = 0.25f) else CyanPrimary.copy(alpha = 0.16f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = if (isAdmin) NebulaViolet else CyanPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.labelLarge,
                                color = StarlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = SamStrings.get(if (isAdmin) "admin" else "student", isTamil),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAdmin) NebulaViolet else CyanPrimary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = CosmicBorder.copy(alpha = 0.7f))
                Spacer(Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    visibleRoutes.forEach { route ->
                        val selected = route == currentRoute
                        val accent = if (route.adminOnly) NebulaViolet else CyanPrimary
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onNavigate(route)
                                    if (inDrawer) scope.launch { drawerState.close() }
                                }
                                .testTag("nav_${route.name.lowercase()}"),
                            color = if (selected) accent.copy(alpha = 0.14f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.55f)) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = routeIcon(route),
                                    contentDescription = null,
                                    tint = if (selected) accent else StarlightMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = SamStrings.get(route.titleKey, isTamil),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) StarlightWhite else StarlightSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = CosmicBorder.copy(alpha = 0.7f))
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onLogout() }
                            .testTag("switch_user_btn"),
                        color = CosmicSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CosmicBorder)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SwitchAccount, contentDescription = null, tint = CyanSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = SamStrings.get("switch_user", isTamil),
                                style = MaterialTheme.typography.labelSmall,
                                color = StarlightSlate,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onLogout() }
                            .testTag("logout_btn"),
                        color = CrimsonAlert.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.4f))
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = SamStrings.get("logout", isTamil),
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonAlert,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        val shellBody: @Composable () -> Unit = {
            Box(modifier = Modifier.fillMaxSize()) {
                StarfieldBackground()
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Surface(
                            color = CosmicNavy.copy(alpha = 0.90f),
                            border = BorderStroke(0.5.dp, CyanPrimary.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.statusBarsPadding()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!isExpanded) {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("menu_drawer_btn")
                                        ) {
                                            Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = CyanPrimary)
                                        }
                                    }
                                    SamClubLogo(size = 34.dp, showSymbols = false)
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = SamStrings.get(currentRoute.titleKey, isTamil),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = StarlightWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = headerTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanPrimary.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = { showSearch = !showSearch },
                                        modifier = Modifier.testTag("global_search_toggle")
                                    ) {
                                        Icon(
                                            if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                                            contentDescription = "Search",
                                            tint = if (showSearch) CyanPrimary else StarlightSlate
                                        )
                                    }
                                    IconButton(
                                        onClick = onToggleGlow,
                                        modifier = Modifier.testTag("glow_toggle_btn")
                                    ) {
                                        Icon(
                                            if (glowIntensity > 0.2f) Icons.Rounded.AutoAwesome else Icons.Rounded.LightMode,
                                            contentDescription = SamStrings.get("glow", isTamil),
                                            tint = if (glowIntensity > 0.2f) CyanPrimary else StarlightMuted
                                        )
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onToggleLanguage() }
                                            .testTag("topbar_lang_toggle"),
                                        color = Color.Transparent
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = CyanSecondary, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = if (isTamil) "EN" else "த",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = CyanPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = showSearch) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = searchQuery,
                                            onValueChange = onSearchChange,
                                            placeholder = { Text(SamStrings.get("search_placeholder", isTamil)) },
                                            singleLine = true,
                                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CyanPrimary) },
                                            trailingIcon = {
                                                if (searchQuery.isNotEmpty()) {
                                                    IconButton(onClick = { onSearchChange("") }) {
                                                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = StarlightMuted)
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = CyanPrimary,
                                                unfocusedBorderColor = CosmicBorder,
                                                focusedTextColor = StarlightWhite,
                                                unfocusedTextColor = StarlightSlate,
                                                focusedContainerColor = CosmicVoid.copy(alpha = 0.8f),
                                                unfocusedContainerColor = CosmicVoid.copy(alpha = 0.7f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("global_search_input")
                                        )
                                        if (searchQuery.trim().isNotEmpty()) {
                                            Spacer(Modifier.height(6.dp))
                                            val matches = visibleRoutes.filter {
                                                SamStrings.get(it.titleKey, false).contains(searchQuery, ignoreCase = true) ||
                                                    SamStrings.get(it.titleKey, true).contains(searchQuery, ignoreCase = true)
                                            }
                                            if (matches.isNotEmpty()) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    matches.take(3).forEach { m ->
                                                        Surface(
                                                            color = CyanPrimary.copy(alpha = 0.14f),
                                                            shape = RoundedCornerShape(50),
                                                            border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.4f)),
                                                            modifier = Modifier.clickable {
                                                                onNavigate(m)
                                                                showSearch = false
                                                            }
                                                        ) {
                                                            Text(
                                                                text = SamStrings.get(m.titleKey, isTamil),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = CyanPrimary,
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
                    },
                    bottomBar = {
                        if (isCompact) {
                            val quickTabs = listOf(
                                PortalRoute.DASHBOARD,
                                PortalRoute.NIGHT_SKY,
                                PortalRoute.SCIENCE_LAB,
                                PortalRoute.MATH_SOLVER,
                                PortalRoute.WEEKEND_REPORTS
                            )
                            NavigationBar(
                                containerColor = CosmicNavy.copy(alpha = 0.94f),
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                quickTabs.forEach { tab ->
                                    val selected = currentRoute == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { onNavigate(tab) },
                                        icon = {
                                            Icon(
                                                routeIcon(tab),
                                                contentDescription = SamStrings.get(tab.titleKey, isTamil),
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = SamStrings.get(tab.titleKey, isTamil).split(" ").first(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CosmicVoid,
                                            selectedTextColor = CyanPrimary,
                                            indicatorColor = CyanPrimary,
                                            unselectedIconColor = StarlightMuted,
                                            unselectedTextColor = StarlightMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        content(currentRoute)
                    }
                }
            }
        }

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                sidebarContent(false)
                Box(modifier = Modifier.weight(1f)) {
                    shellBody()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = CosmicNavy,
                        drawerContentColor = StarlightWhite
                    ) {
                        sidebarContent(true)
                    }
                }
            ) {
                if (isMedium) {
                    val railTabs = listOf(
                        PortalRoute.DASHBOARD,
                        PortalRoute.NIGHT_SKY,
                        PortalRoute.QUIZ_ARENA,
                        PortalRoute.MATH_SOLVER,
                        PortalRoute.SCIENCE_LAB,
                        PortalRoute.WEEKEND_REPORTS,
                        PortalRoute.CALENDAR
                    )
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = CosmicNavy.copy(alpha = 0.96f),
                            windowInsets = WindowInsets.navigationBars,
                            header = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.statusBarsPadding()
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = "All Modules", tint = CyanPrimary)
                                }
                            }
                        ) {
                            railTabs.forEach { tab ->
                                val selected = currentRoute == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { onNavigate(tab) },
                                    icon = {
                                        Icon(
                                            routeIcon(tab),
                                            contentDescription = SamStrings.get(tab.titleKey, isTamil),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = SamStrings.get(tab.titleKey, isTamil).split(" ").first(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CosmicVoid,
                                        selectedTextColor = CyanPrimary,
                                        indicatorColor = CyanPrimary,
                                        unselectedIconColor = StarlightMuted,
                                        unselectedTextColor = StarlightMuted
                                    )
                                )
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            shellBody()
                        }
                    }
                } else {
                    shellBody()
                }
            }
        }
    }
}
