package com.stackmates.teamseat.Screens.auth_noha

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stackmates.teamseat.core.theme.TajawalFontFamily
import com.stackmates.teamseat.core.theme.TeamSeatTheme
import com.stackmates.teamseat.ui.components.*

private val CpDeepNavy = Color(0xFF0A344A)
private val CpDeepTeal = Color(0xFF136F78)
private val CpTurquoise = Color(0xFF469D9F)
private val CpWarmCream = Color(0xFFFAF5EE)
private val CpSoftBeige = Color(0xFFF4E2DD)
private val CpSoftGray = Color(0xFFD8D3D3)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompleteProfileScreen(
    initialName: String = "",
    onSaveProfileClick: (name: String, studentId: String, role: String) -> Unit = { _, _, _ -> },
    onSaveCompleteProfileClick: (name: String, studentId: String, role: String, major: String, isLeader: Boolean) -> Unit = { _, _, _, _, _ -> },
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    var fullName by remember(initialName) { mutableStateOf(initialName) }
    var studentId by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Android Developer") }
    var selectedMajor by remember { mutableStateOf("CS") }
    var isTeamLeader by remember { mutableStateOf(false) }

    val majors = listOf("CS", "IS", "IT", "AI", "SE", "DS")
    val roles: List<Pair<String, ImageVector>> = listOf(
        "Android Developer" to Icons.Outlined.PhoneAndroid,
        "Flutter Developer" to Icons.Outlined.Devices,
        "Backend Developer" to Icons.Outlined.Code,
        "Frontend Developer" to Icons.Outlined.Devices,
        "UI/UX Designer" to Icons.Outlined.Palette,
        "AI / ML Engineer" to Icons.Outlined.Psychology,
        "Cyber Security" to Icons.Outlined.Security,
        "QA & Tester" to Icons.Outlined.BugReport,
        "DevOps / Cloud" to Icons.Outlined.Cloud
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (appDarkModeEnabled) TeamSeatBgOffWhite else CpWarmCream)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Team",
                        fontFamily = TajawalFontFamily,
                        color = TeamSeatTitleDark,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Seat",
                        fontFamily = TajawalFontFamily,
                        color = TeamSeatPrimaryTeal,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Complete Your Profile",
                    fontFamily = TajawalFontFamily,
                    color = TeamSeatTitleDark,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Add your Student ID, Department & Specialization",
                    fontFamily = TajawalFontFamily,
                    color = TeamSeatBodyMuted,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = TeamSeatSurfaceColor),
                    border = BorderStroke(1.dp, TeamSeatCardBorderTeal),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            textStyle = LocalTextStyle.current.copy(
                                fontFamily = TajawalFontFamily,
                                fontSize = 14.sp
                            ),
                            placeholder = {
                                Text(
                                    text = "Full Name",
                                    fontFamily = TajawalFontFamily,
                                    color = CpDeepNavy.copy(alpha = 0.45f),
                                    fontSize = 14.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = CpTurquoise,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CpSoftBeige.copy(alpha = 0.35f),
                                unfocusedContainerColor = CpSoftBeige.copy(alpha = 0.2f),
                                focusedBorderColor = CpDeepTeal,
                                unfocusedBorderColor = CpSoftGray.copy(alpha = 0.5f),
                                focusedTextColor = CpDeepNavy,
                                unfocusedTextColor = CpDeepNavy
                            ),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = studentId,
                            onValueChange = { studentId = it },
                            textStyle = LocalTextStyle.current.copy(
                                fontFamily = TajawalFontFamily,
                                fontSize = 14.sp
                            ),
                            placeholder = {
                                Text(
                                    text = "Student ID",
                                    fontFamily = TajawalFontFamily,
                                    color = CpDeepNavy.copy(alpha = 0.45f),
                                    fontSize = 14.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Badge,
                                    contentDescription = null,
                                    tint = CpTurquoise,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CpSoftBeige.copy(alpha = 0.35f),
                                unfocusedContainerColor = CpSoftBeige.copy(alpha = 0.2f),
                                focusedBorderColor = CpDeepTeal,
                                unfocusedBorderColor = CpSoftGray.copy(alpha = 0.5f),
                                focusedTextColor = CpDeepNavy,
                                unfocusedTextColor = CpDeepNavy
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Role Type",
                                fontFamily = TajawalFontFamily,
                                color = TeamSeatTitleDark,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "دورك في الفريق",
                                fontFamily = TajawalFontFamily,
                                color = TeamSeatPrimaryTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompleteRoleChip(
                                title = "Member (عضو)",
                                icon = Icons.Outlined.Groups,
                                selected = !isTeamLeader,
                                onClick = { isTeamLeader = false },
                                modifier = Modifier.weight(1f)
                            )
                            CompleteRoleChip(
                                title = "Team Leader (قائد)",
                                icon = Icons.Outlined.Star,
                                selected = isTeamLeader,
                                onClick = { isTeamLeader = true },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Department",
                                fontFamily = TajawalFontFamily,
                                color = TeamSeatTitleDark,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "الشعبة / القسم",
                                fontFamily = TajawalFontFamily,
                                color = TeamSeatPrimaryTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            majors.forEach { major ->
                                val isSelected = selectedMajor == major
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedMajor = major },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) TeamSeatPrimaryTeal else TeamSeatSoftTealPill,
                                    border = BorderStroke(1.dp, if (isSelected) TeamSeatPrimaryTeal else TeamSeatCardBorderTeal)
                                ) {
                                    Text(
                                        text = major,
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isSelected) Color.White else TeamSeatTitleDark,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Specialization / Track",
                                fontFamily = TajawalFontFamily,
                                color = TeamSeatTitleDark,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تخصصك التقني",
                                fontFamily = TajawalFontFamily,
                                color = TeamSeatPrimaryTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            roles.forEach { (roleName, roleIcon) ->
                                CompleteRoleChip(
                                    title = roleName,
                                    icon = roleIcon,
                                    selected = selectedRole == roleName,
                                    onClick = { selectedRole = roleName }
                                )
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Surface(
                                color = Color(0xFFFDECEC),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    fontFamily = TajawalFontFamily,
                                    color = Color(0xFFC62828),
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (!isLoading) {
                                    onSaveProfileClick(fullName, studentId, selectedRole)
                                    onSaveCompleteProfileClick(fullName, studentId, selectedRole, selectedMajor, isTeamLeader)
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = RoundedCornerShape(26.dp),
                                    spotColor = CpDeepTeal.copy(alpha = 0.35f)
                                ),
                            shape = RoundedCornerShape(26.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CpDeepNavy)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = "Save & Continue",
                                    fontFamily = TajawalFontFamily,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompleteRoleChip(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) TeamSeatSoftTealPill else TeamSeatSurfaceColor,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) TeamSeatPrimaryTeal else TeamSeatCardBorderTeal
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) TeamSeatPrimaryTeal else TeamSeatBodyMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (selected) TeamSeatPrimaryTeal else TeamSeatTitleDark
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = TeamSeatPrimaryTeal,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CompleteProfileScreenPreview() {
    TeamSeatTheme {
        CompleteProfileScreen(initialName = "Youssef")
    }
}
