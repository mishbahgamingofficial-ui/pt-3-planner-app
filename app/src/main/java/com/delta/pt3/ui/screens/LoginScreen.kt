package com.delta.pt3.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.ui.pressScaleClick
import com.delta.pt3.ui.staggeredEntrance
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White
import com.delta.pt3.R

@Composable
fun LoginScreen(
    initialUsername: String,
    isLoading: Boolean,
    errorMessage: String?,
    onLoginClick: (username: String, password: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    var username by remember(initialUsername) { mutableStateOf(initialUsername.ifBlank { "Mishbah" }) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp)
            .testTag("login_screen"),
        verticalArrangement = Arrangement.Center
    ) {
        // 2. Login screen: Official App Logo above the login form on its cream background card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(0),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFFFFFDF6))
                    .border(1.dp, palette.borderGrey, RoundedCornerShape(28.dp))
                    .padding(8.dp)
                    .testTag("login_app_logo"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo_score),
                    contentDescription = "Score 95+ in Exams Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Brand Badge
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.purpleCard)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .staggeredEntrance(1),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudSync,
                contentDescription = "Cloud Sync",
                tint = PT3NearBlack,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "PT-3 Planner v1.9 • glaxfy.in Sync",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = PT3NearBlack,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Sign in to your\nPT-3 Study Cloud",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = palette.ink,
            modifier = Modifier.staggeredEntrance(2)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Class 10 PT-3 Exams (4–5 Dec 2026) • Enter your password to sync all 107 server chapters while focusing your UI on the 22 PT-3 chapters.",
            style = MaterialTheme.typography.bodyLarge,
            color = palette.subtleText,
            modifier = Modifier.staggeredEntrance(2)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Login Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(palette.cardGrey)
                .border(1.dp, palette.borderGrey, RoundedCornerShape(28.dp))
                .padding(22.dp)
                .staggeredEntrance(3),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Username Field (Optional for password-only login)
            Column {
                Text(
                    text = "STUDENT NAME (OPTIONAL)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = palette.subtleText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(palette.background)
                        .border(1.5.dp, palette.borderGrey, CircleShape)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Username",
                        tint = palette.subtleText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (username.isEmpty()) {
                            Text(
                                text = "Enter your planner username",
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.mutedText
                            )
                        }
                        BasicTextField(
                            value = username,
                            onValueChange = { username = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = palette.ink,
                                fontWeight = FontWeight.SemiBold
                            ),
                            cursorBrush = SolidColor(palette.primaryBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_username_input")
                        )
                    }
                }
            }

            // Password Field
            Column {
                Text(
                    text = "PASSWORD",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = palette.subtleText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(palette.background)
                        .border(1.5.dp, palette.borderGrey, CircleShape)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password",
                        tint = palette.subtleText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (password.isEmpty()) {
                            Text(
                                text = "Enter your password",
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.mutedText
                            )
                        }
                        BasicTextField(
                            value = password,
                            onValueChange = { password = it },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = palette.ink,
                                fontWeight = FontWeight.SemiBold
                            ),
                            cursorBrush = SolidColor(palette.primaryBlue),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onLoginClick(username, password) }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .pressScaleClick { passwordVisible = !passwordVisible },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password visibility",
                            tint = palette.subtleText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.redSoft)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelLarge.copy(color = palette.redDanger)
                    )
                }
            }

            // Sign In Pill Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(CircleShape)
                    .background(palette.primaryBlue)
                    .pressScaleClick(enabled = !isLoading) {
                        onLoginClick(username, password)
                    }
                    .padding(horizontal = 20.dp)
                    .testTag("login_submit_button"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLoading) "Connecting to glaxfy.in..." else "Sign In & Sync State",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PT3NearBlack),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = PT3White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Sign In",
                            tint = PT3White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Sync Safety Footnote Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.yellowCard)
                .padding(16.dp)
                .staggeredEntrance(4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "30-Day Session & Sync Safety Active",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = if (palette.isDark) palette.yellowOnCardText else PT3NearBlack
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Always downloads fresh state before saving so progress made on your phone's web planner is never overwritten.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = palette.yellowOnCardText
                    )
                )
            }
        }
    }
}
