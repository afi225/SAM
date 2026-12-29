package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AnnouncementEntity
import com.example.data.MemberEntity
import com.example.data.MythBusterEntity
import com.example.data.PortalSettingEntity
import com.example.data.ProjectEntity
import com.example.data.ScientificCatalog
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.components.CosmicTextField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite

@Composable
fun AdminCommandCenterScreen(
    isTamil: Boolean,
    members: List<MemberEntity>,
    myths: List<MythBusterEntity>,
    projects: List<ProjectEntity>,
    announcements: List<AnnouncementEntity>,
    reportsCount: Int,
    onCreateMember: (loginId: String, fullName: String, role: String, designation: String, password: String, onSuccess: () -> Unit) -> Unit,
    onUpdateMember: (MemberEntity, loginId: String, fullName: String, role: String, designation: String, passwordOptional: String, onSuccess: () -> Unit) -> Unit,
    onToggleMemberActive: (MemberEntity) -> Unit,
    onMythStatus: (Int, String) -> Unit,
    onProjectStatus: (Int, String) -> Unit,
    onAddAnnouncement: (titleEn: String, titleTa: String, bodyEn: String, bodyTa: String, category: String, onSuccess: () -> Unit) -> Unit,
    onDeleteAnnouncement: (Int) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        SamStrings.get("tab_members", isTamil),
        SamStrings.get("tab_approvals", isTamil),
        SamStrings.get("tab_content", isTamil),
        SamStrings.get("tab_blueprint", isTamil)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            SectionHeader(
                title = SamStrings.get("nav_admin", isTamil),
                subtitle = SamStrings.get("password_masked_note", isTamil),
                icon = Icons.Rounded.AdminPanelSettings
            )
        }
        TabRow(selectedTabIndex = tab, containerColor = CosmicNavy, contentColor = NebulaViolet) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    text = {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tab == idx) NebulaViolet else StarlightMuted,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (tab) {
            0 -> AdminMembersTab(isTamil, members, onCreateMember, onUpdateMember, onToggleMemberActive)
            1 -> AdminApprovalsTab(isTamil, myths, projects, onMythStatus, onProjectStatus)
            2 -> AdminContentTab(isTamil, announcements, reportsCount, onAddAnnouncement, onDeleteAnnouncement)
            else -> AdminBlueprintTab(isTamil)
        }
    }
}

@Composable
private fun AdminMembersTab(
    isTamil: Boolean,
    members: List<MemberEntity>,
    onCreateMember: (String, String, String, String, String, () -> Unit) -> Unit,
    onUpdateMember: (MemberEntity, String, String, String, String, String, () -> Unit) -> Unit,
    onToggleActive: (MemberEntity) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<MemberEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CosmicButton(
                text = SamStrings.get("create_member", isTamil),
                onClick = { showCreate = true },
                icon = Icons.Rounded.Add,
                accent = NebulaViolet,
                modifier = Modifier.testTag("admin_create_member_btn")
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = SamStrings.get("second_seed_note", isTamil),
                style = MaterialTheme.typography.labelSmall,
                color = SolarAmber
            )
        }

        items(members, key = { it.id }) { m ->
            CosmicCard(glowAccent = if (m.role == "ADMIN") NebulaViolet else CyanPrimary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.fullName, style = MaterialTheme.typography.titleMedium, color = StarlightWhite, fontWeight = FontWeight.Bold)
                        Text("ID: ${m.loginId} • Password: ••••••••", style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                        Text(m.designation, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusBadge(text = m.role, color = if (m.role == "ADMIN") NebulaViolet else CyanPrimary)
                        StatusBadge(
                            text = SamStrings.get(if (m.isActive) "active" else "inactive", isTamil),
                            color = if (m.isActive) EmeraldVerified else CrimsonAlert
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { editingMember = m },
                        border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = CyanPrimary)
                        Spacer(Modifier.width(4.dp))
                        Text(SamStrings.get("edit_member", isTamil), color = CyanPrimary)
                    }
                    if (!m.isCoreAccount) {
                        OutlinedButton(
                            onClick = { onToggleActive(m) },
                            border = BorderStroke(1.dp, if (m.isActive) CrimsonAlert else EmeraldVerified),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                if (m.isActive) Icons.Rounded.Block else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (m.isActive) CrimsonAlert else EmeraldVerified
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                SamStrings.get(if (m.isActive) "deactivate" else "activate", isTamil),
                                color = if (m.isActive) CrimsonAlert else EmeraldVerified
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var loginId by remember { mutableStateOf("") }
        var fullName by remember { mutableStateOf("") }
        var designation by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var showPwd by remember { mutableStateOf(false) }
        var role by remember { mutableStateOf("STUDENT") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = CosmicNavy,
            titleContentColor = NebulaViolet,
            title = { Text(SamStrings.get("create_member", isTamil)) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = role == "STUDENT", onClick = { role = "STUDENT" }, label = { Text("STUDENT") })
                            FilterChip(selected = role == "ADMIN", onClick = { role = "ADMIN" }, label = { Text("ADMIN") })
                        }
                    }
                    item { CosmicTextField(loginId, { loginId = it }, "Login ID (3+ chars)") }
                    item { CosmicTextField(fullName, { fullName = it }, "Full Name") }
                    item { CosmicTextField(designation, { designation = it }, "Designation (optional)") }
                    item {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Assign Password (6+ chars)") },
                            singleLine = true,
                            visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPwd = !showPwd }) {
                                    Icon(if (showPwd) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null, tint = StarlightSlate)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanPrimary, unfocusedBorderColor = CosmicBorder, focusedTextColor = StarlightWhite, unfocusedTextColor = StarlightSlate),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                CosmicButton(
                    text = SamStrings.get("save", isTamil),
                    accent = NebulaViolet,
                    onClick = {
                        onCreateMember(loginId, fullName, role, designation, password) { showCreate = false }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text(SamStrings.get("cancel", isTamil), color = StarlightMuted) }
            }
        )
    }

    editingMember?.let { member ->
        var loginId by remember(member.id) { mutableStateOf(member.loginId) }
        var fullName by remember(member.id) { mutableStateOf(member.fullName) }
        var designation by remember(member.id) { mutableStateOf(member.designation) }
        var role by remember(member.id) { mutableStateOf(member.role) }
        var newPassword by remember(member.id) { mutableStateOf("") }
        var showPwd by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { editingMember = null },
            containerColor = CosmicNavy,
            titleContentColor = CyanPrimary,
            title = { Text("${SamStrings.get("edit_member", isTamil)}: ${member.loginId}") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!member.isCoreAccount) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = role == "STUDENT", onClick = { role = "STUDENT" }, label = { Text("STUDENT") })
                                FilterChip(selected = role == "ADMIN", onClick = { role = "ADMIN" }, label = { Text("ADMIN") })
                            }
                        }
                    }
                    item { CosmicTextField(loginId, { loginId = it }, "Login ID") }
                    item { CosmicTextField(fullName, { fullName = it }, "Full Name") }
                    item { CosmicTextField(designation, { designation = it }, "Designation") }
                    item {
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("Reset Password (leave blank to keep)") },
                            singleLine = true,
                            visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPwd = !showPwd }) {
                                    Icon(if (showPwd) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null, tint = StarlightSlate)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanPrimary, unfocusedBorderColor = CosmicBorder, focusedTextColor = StarlightWhite, unfocusedTextColor = StarlightSlate),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                CosmicButton(
                    text = SamStrings.get("save", isTamil),
                    onClick = {
                        onUpdateMember(member, loginId, fullName, role, designation, newPassword) {
                            editingMember = null
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { editingMember = null }) { Text(SamStrings.get("cancel", isTamil), color = StarlightMuted) }
            }
        )
    }
}

@Composable
private fun AdminApprovalsTab(
    isTamil: Boolean,
    myths: List<MythBusterEntity>,
    projects: List<ProjectEntity>,
    onMythStatus: (Int, String) -> Unit,
    onProjectStatus: (Int, String) -> Unit
) {
    val pendingMyths = myths.filter { it.status == "PENDING" }
    val pendingProjects = projects.filter { it.status == "PENDING" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Pending Projects (${pendingProjects.size})", style = MaterialTheme.typography.titleLarge, color = CyanPrimary) }
        if (pendingProjects.isEmpty()) {
            item { Text("No pending student projects.", style = MaterialTheme.typography.bodySmall, color = StarlightMuted) }
        } else {
            items(pendingProjects, key = { "p_${it.id}" }) { p ->
                CosmicCard(glowAccent = SolarAmber) {
                    Text(p.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                    Text("${p.studentName} • ${p.subject}", style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                    Text(p.description, style = MaterialTheme.typography.bodySmall, color = StarlightSlate)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CosmicButton(SamStrings.get("approve", isTamil), { onProjectStatus(p.id, "APPROVED") }, accent = EmeraldVerified)
                        CosmicButton(SamStrings.get("reject", isTamil), { onProjectStatus(p.id, "REJECTED") }, accent = CrimsonAlert)
                    }
                }
            }
        }

        item { Text("Pending Myth Busters (${pendingMyths.size})", style = MaterialTheme.typography.titleLarge, color = CyanPrimary) }
        if (pendingMyths.isEmpty()) {
            item { Text("No pending myth-buster entries.", style = MaterialTheme.typography.bodySmall, color = StarlightMuted) }
        } else {
            items(pendingMyths, key = { "m_${it.id}" }) { m ->
                CosmicCard(glowAccent = SolarAmber) {
                    Text(m.mythEn, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                    Text("Correction: ${m.factEn}", style = MaterialTheme.typography.bodySmall, color = EmeraldVerified)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CosmicButton(SamStrings.get("approve", isTamil), { onMythStatus(m.id, "APPROVED") }, accent = EmeraldVerified)
                        CosmicButton(SamStrings.get("reject", isTamil), { onMythStatus(m.id, "REJECTED") }, accent = CrimsonAlert)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminContentTab(
    isTamil: Boolean,
    announcements: List<AnnouncementEntity>,
    reportsCount: Int,
    onAddAnnouncement: (String, String, String, String, String, () -> Unit) -> Unit,
    onDeleteAnnouncement: (Int) -> Unit
) {
    var titleEn by remember { mutableStateOf("") }
    var titleTa by remember { mutableStateOf("") }
    var bodyEn by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Bulletin") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CosmicCard(glowAccent = EmeraldVerified) {
                Text("Weekend Archive Lock Status", style = MaterialTheme.typography.titleMedium, color = EmeraldVerified)
                Text("Total archived reports: $reportsCount • SQLite BEFORE DELETE/UPDATE triggers active.", style = MaterialTheme.typography.bodySmall, color = StarlightSlate)
            }
        }
        item {
            CosmicCard(highlighted = true) {
                Text(SamStrings.get("publish_bulletin", isTamil), style = MaterialTheme.typography.titleLarge, color = CyanPrimary)
                Spacer(Modifier.height(8.dp))
                CosmicTextField(titleEn, { titleEn = it }, "Headline (English)")
                Spacer(Modifier.height(6.dp))
                CosmicTextField(titleTa, { titleTa = it }, "Headline (Tamil, optional)")
                Spacer(Modifier.height(6.dp))
                CosmicTextField(bodyEn, { bodyEn = it }, "Bulletin Message", singleLine = false, minLines = 2)
                Spacer(Modifier.height(6.dp))
                CosmicTextField(category, { category = it }, "Category")
                Spacer(Modifier.height(10.dp))
                CosmicButton(
                    text = SamStrings.get("publish_bulletin", isTamil),
                    onClick = {
                        onAddAnnouncement(titleEn, titleTa, bodyEn, bodyEn, category) {
                            titleEn = ""; titleTa = ""; bodyEn = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(announcements, key = { it.id }) { a ->
            CosmicCard(glowAccent = SolarAmber) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isTamil) a.titleTa else a.titleEn, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                        Text(if (isTamil) a.bodyTa else a.bodyEn, style = MaterialTheme.typography.bodySmall, color = StarlightSlate)
                    }
                    IconButton(onClick = { onDeleteAnnouncement(a.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete bulletin", tint = CrimsonAlert)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBlueprintTab(isTamil: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CosmicCard(glowAccent = CyanPrimary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Code, contentDescription = null, tint = CyanPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("supabase/migrations/schema.sql", style = MaterialTheme.typography.titleMedium, color = CyanPrimary)
                }
                Spacer(Modifier.height(8.dp))
                Surface(color = CosmicVoid, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = ScientificCatalog.supabaseSchemaSql,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = StarlightSlate,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
        item {
            CosmicCard(glowAccent = NebulaViolet) {
                Text("supabase/functions/create-member/index.ts", style = MaterialTheme.typography.titleMedium, color = NebulaViolet)
                Spacer(Modifier.height(8.dp))
                Surface(color = CosmicVoid, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = ScientificCatalog.edgeFunctionTs,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = StarlightSlate,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
        item {
            CosmicCard(glowAccent = EmeraldVerified) {
                Text("netlify.toml", style = MaterialTheme.typography.titleMedium, color = EmeraldVerified)
                Spacer(Modifier.height(8.dp))
                Surface(color = CosmicVoid, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = ScientificCatalog.netlifyToml,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = StarlightSlate,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AdminSettingsScreen(
    isTamil: Boolean,
    settings: PortalSettingEntity?,
    membersCount: Int,
    activeMembersCount: Int,
    reportsCount: Int,
    onSave: (headerTitle: String, defaultLanguage: String, glow: Float, reducedMotion: Boolean) -> Unit
) {
    val current = settings ?: PortalSettingEntity()
    var title by remember(current.headerTitle) { mutableStateOf(current.headerTitle) }
    var defaultLang by remember(current.defaultLanguage) { mutableStateOf(current.defaultLanguage) }
    var glow by remember(current.glowIntensity) { mutableFloatStateOf(current.glowIntensity) }
    var reducedMotion by remember(current.reducedMotion) { mutableStateOf(current.reducedMotion) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("nav_settings", isTamil),
                subtitle = "Administrator-only portal configuration",
                icon = Icons.Rounded.Settings
            )
        }

        item {
            CosmicCard(highlighted = true) {
                CosmicTextField(title, { title = it }, "Portal Header Title")
                Spacer(Modifier.height(12.dp))
                Text("Default Language", style = MaterialTheme.typography.labelMedium, color = CyanSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = defaultLang == "EN", onClick = { defaultLang = "EN" }, label = { Text("English (EN)") })
                    FilterChip(selected = defaultLang == "TA", onClick = { defaultLang = "TA" }, label = { Text("தமிழ் (TA)") })
                }
                Spacer(Modifier.height(12.dp))
                Text("${SamStrings.get("glow", isTamil)}: ${(glow * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = CyanPrimary)
                Slider(
                    value = glow,
                    onValueChange = { glow = it },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(SamStrings.get("reduced_motion", isTamil), color = StarlightWhite)
                    Switch(checked = reducedMotion, onCheckedChange = { reducedMotion = it })
                }
                Spacer(Modifier.height(14.dp))
                CosmicButton(
                    text = SamStrings.get("save", isTamil),
                    onClick = { onSave(title, defaultLang, glow, reducedMotion) },
                    modifier = Modifier.fillMaxWidth().testTag("save_settings_btn")
                )
            }
        }

        item {
            CosmicCard(glowAccent = EmeraldVerified) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldVerified)
                    Spacer(Modifier.width(8.dp))
                    Text("Archive & Member Telemetry", style = MaterialTheme.typography.titleMedium, color = EmeraldVerified)
                }
                Spacer(Modifier.height(8.dp))
                Text("Registered Members: $membersCount ($activeMembersCount active)", color = StarlightSlate)
                Text("Permanently Archived Reports: $reportsCount", color = StarlightSlate)
                Text("Weekend Report Lock: ACTIVE (SQLite Triggers Enforced)", color = EmeraldVerified, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
