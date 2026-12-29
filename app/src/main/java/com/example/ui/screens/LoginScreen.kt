package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.components.SamClubLogo
import com.example.ui.components.StarfieldBackground
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite

@Composable
fun LoginScreen(
    isTamil: Boolean,
    errorKey: String?,
    isBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onClearError: () -> Unit,
    onLogin: (String, String) -> Unit
) {
    var loginId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_login_space_1798562369650)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        StarfieldBackground(starCount = 85)
        AsyncImage(
            model = R.drawable.img_login_space_1798562369650,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alpha = 0.55f,
            modifier = Modifier.fillMaxSize()
        )

        // Language toggle top-right
        OutlinedButton(
            onClick = onToggleLanguage,
            border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .safeDrawingPadding()
                .padding(16.dp)
                .height(48.dp)
                .testTag("login_lang_toggle")
        ) {
            Icon(Icons.Rounded.Translate, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isTamil) "EN" else "தமிழ்",
                style = MaterialTheme.typography.labelMedium,
                color = CyanPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.widthIn(max = 440.dp),
                contentAlignment = Alignment.Center
            ) {
                CosmicCard(
                    highlighted = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SamClubLogo(size = 84.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = SamStrings.get("app_brand", isTamil),
                            style = MaterialTheme.typography.headlineLarge,
                            color = CyanPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = SamStrings.get("full_form", isTamil),
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = SamStrings.get("institution", isTamil),
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightSlate,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = SamStrings.get("location", isTamil),
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(14.dp))
                        Surface(
                            color = CyanPrimary.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = SamStrings.get("motto", isTamil),
                                style = MaterialTheme.typography.labelSmall,
                                color = StarlightWhite.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = SamStrings.get("login_title", isTamil),
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite
                        )
                        Text(
                            text = SamStrings.get("login_subtitle", isTamil),
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(18.dp))

                        OutlinedTextField(
                            value = loginId,
                            onValueChange = {
                                loginId = it
                                onClearError()
                            },
                            label = { Text(SamStrings.get("login_id_label", isTamil)) },
                            placeholder = { Text(SamStrings.get("login_id_hint", isTamil)) },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = CyanSecondary)
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = CosmicBorder,
                                focusedLabelColor = CyanPrimary,
                                unfocusedLabelColor = StarlightMuted,
                                cursorColor = CyanPrimary,
                                focusedTextColor = StarlightWhite,
                                unfocusedTextColor = StarlightSlate,
                                focusedContainerColor = CosmicVoid.copy(alpha = 0.7f),
                                unfocusedContainerColor = CosmicVoid.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_id_input")
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                onClearError()
                            },
                            label = { Text(SamStrings.get("password_label", isTamil)) },
                            placeholder = { Text(SamStrings.get("password_hint", isTamil)) },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = CyanSecondary)
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier.testTag("toggle_password_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = SamStrings.get(
                                            if (passwordVisible) "hide_password" else "show_password",
                                            isTamil
                                        ),
                                        tint = StarlightSlate
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = { onLogin(loginId, password) }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = CosmicBorder,
                                focusedLabelColor = CyanPrimary,
                                unfocusedLabelColor = StarlightMuted,
                                cursorColor = CyanPrimary,
                                focusedTextColor = StarlightWhite,
                                unfocusedTextColor = StarlightSlate,
                                focusedContainerColor = CosmicVoid.copy(alpha = 0.7f),
                                unfocusedContainerColor = CosmicVoid.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input")
                        )

                        AnimatedVisibility(visible = errorKey != null) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                color = CrimsonAlert.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = errorKey?.let { SamStrings.get(it, isTamil) }.orEmpty(),
                                    color = CrimsonAlert,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        CosmicButton(
                            text = SamStrings.get("sign_in_btn", isTamil),
                            onClick = { onLogin(loginId, password) },
                            enabled = !isBusy,
                            icon = Icons.Rounded.Shield,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_button")
                        )

                        if (isBusy) {
                            Spacer(Modifier.height(12.dp))
                            CircularProgressIndicator(
                                color = CyanPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        StatusBadge(
                            text = SamStrings.get("prototype_badge", isTamil),
                            color = CyanSecondary
                        )
                    }
                }
            }
        }
    }
}
