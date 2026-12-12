package com.stackmates.teamseat.navigation

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import com.stackmates.teamseat.R
import com.stackmates.teamseat.notifications.TeamSeatNotificationHelper
import com.stackmates.teamseat.core.data.MockDataProvider
import com.stackmates.teamseat.core.model.NotificationType
import com.stackmates.teamseat.core.model.SeatStatus
import com.stackmates.teamseat.core.utils.PdfExporter
import com.stackmates.teamseat.data.local.AppSettings
import com.stackmates.teamseat.data.local.LocalAppSettings
import com.stackmates.teamseat.data.local.SavedAccountManager
import com.stackmates.teamseat.data.repository.AuthRepository
import com.stackmates.teamseat.data.repository.FirebaseAuthRepository
import com.stackmates.teamseat.data.repository.FirebaseTeamSeatRepository
import com.stackmates.teamseat.data.repository.TeamSeatRepository
import com.stackmates.teamseat.Screens.admin_youssef.*
import com.stackmates.teamseat.Screens.auth_noha.*
import com.stackmates.teamseat.Screens.explore_khaled.*
import com.stackmates.teamseat.Screens.requests_hossam.*
import com.stackmates.teamseat.Screens.seatmap_esraa.*
import com.stackmates.teamseat.Screens.workspace_alaa.*
import kotlinx.coroutines.launch

/**
 * 🔗 شبكة الربط المركزية (AppNavGraph)
 * تربط شاشات الفريق الـ 6 بالتساوي (24 شاشة)
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = ScreenRoutes.SPLASH,
    appSettings: AppSettings = LocalAppSettings.current,
    onUpdateAppSettings: (AppSettings) -> Unit = {}
) {
    val authRepository: AuthRepository = remember { FirebaseAuthRepository() }
    val teamRepository: TeamSeatRepository = remember { FirebaseTeamSeatRepository() }
    val scope = rememberCoroutineScope()
    val appContext = LocalContext.current
    val savedAccountManager = remember(appContext) { SavedAccountManager(appContext) }
    var savedAccounts by remember { mutableStateOf(savedAccountManager.getSavedAccounts()) }
    var selectedLoginEmail by remember { mutableStateOf("") }

    val googleSwitchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(activityResult.data)
        try {
            val googleAcc = task.getResult(ApiException::class.java)
            val idToken = googleAcc.idToken
            if (!idToken.isNullOrBlank()) {
                scope.launch {
                    val res = authRepository.signInWithGoogle(idToken)
                    res.onSuccess { user ->
                        Toast.makeText(appContext, "تم التبديل إلى ${user.name}", Toast.LENGTH_SHORT).show()
                    }.onFailure { err ->
                        Toast.makeText(
                            appContext,
                            err.localizedMessage ?: "تعذر التبديل بحساب Google",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        } catch (_: ApiException) {
            Toast.makeText(appContext, "تم إلغاء تبديل الحساب", Toast.LENGTH_SHORT).show()
        }
    }

    val currentUser by authRepository.currentUser.collectAsState()
    val activePersona by authRepository.activePersona.collectAsState()
    val teams by teamRepository.observeTeams().collectAsState(initial = emptyList())
    val adminBroadcasts by teamRepository.observeAdminBroadcasts().collectAsState(initial = emptyList())
    val userNotifications by teamRepository.observeUserNotifications(
        currentUser?.uid.orEmpty()
    ).collectAsState(initial = emptyList())

    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            savedAccountManager.saveAccount(user)
            savedAccounts = savedAccountManager.getSavedAccounts()
            TeamSeatNotificationHelper.ensureBaselineInitialized(appContext, user.uid)
            runCatching {
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    if (!token.isNullOrBlank()) {
                        scope.launch { teamRepository.saveFcmToken(user.uid, token) }
                    }
                }
            }
        }
    }

    LaunchedEffect(userNotifications, currentUser?.uid) {
        val uid = currentUser?.uid ?: return@LaunchedEffect
        TeamSeatNotificationHelper.ensureBaselineInitialized(appContext, uid)
        val lastMs = TeamSeatNotificationHelper.getLastNotifMs(appContext, uid)
        val fresh = userNotifications
            .filter { !it.isRead && it.createdAt > lastMs }
            .sortedBy { it.createdAt }
        if (fresh.isNotEmpty()) {
            fresh.takeLast(3).forEach { item ->
                TeamSeatNotificationHelper.showNotification(
                    context = appContext,
                    notificationId = item.id.hashCode(),
                    title = item.title,
                    body = item.message
                )
            }
            TeamSeatNotificationHelper.setLastNotifMs(
                appContext,
                uid,
                fresh.maxOf { it.createdAt }
            )
        }
    }

    var selectedTeamId by remember { mutableStateOf("") }
    var adminPasscodeHash by remember {
        mutableStateOf("3c2774588f8cc75b8caa40de450487710538f2482df5d9c26e0e0f45337cf2f8")
    }
    LaunchedEffect(Unit) {
        adminPasscodeHash = teamRepository.getAdminPasscodeHash()
    }
    var selectedSeatId by remember { mutableStateOf("") }
    var draftTeamName by remember { mutableStateOf("") }
    var draftTeamCourse by remember { mutableStateOf("") }
    var draftTeamDesc by remember { mutableStateOf("") }
    var draftTeamDoctor by remember { mutableStateOf("") }
    var draftTeamTA by remember { mutableStateOf("") }
    var draftTeamGithub by remember { mutableStateOf("") }
    var draftTeamDrive by remember { mutableStateOf("") }
    var draftTeamSeatCount by remember { mutableIntStateOf(6) }

    val selectedTeam = remember(teams, selectedTeamId, currentUser) {
        teams.firstOrNull { it.teamId == selectedTeamId }
            ?: teams.firstOrNull { it.teamId == currentUser?.currentTeamId }
            ?: teams.firstOrNull()
            ?: MockDataProvider.sampleTeam
    }
    val seats by teamRepository.observeTeamSeats(
        if (teams.isEmpty()) "" else selectedTeam.teamId
    ).collectAsState(initial = emptyList())

    val myBookedSeats by teamRepository.observeBookedSeatsForUser(currentUser?.uid.orEmpty())
        .collectAsState(initial = emptyList())
    val allSeats by teamRepository.observeAllSeats()
        .collectAsState(initial = emptyList())
    var selectedMyTeamId by remember { mutableStateOf("") }
    val leaderTeamIds = remember(teams, currentUser) {
        teams.filter { it.leaderId == currentUser?.uid }.map { it.teamId }.toSet()
    }
    val leaderPendingSeats = remember(allSeats, leaderTeamIds) {
        allSeats.filter { it.teamId in leaderTeamIds && it.status == SeatStatus.PENDING }
    }
    val myTeams = remember(teams, myBookedSeats, currentUser) {
        teams.filter { t ->
            t.leaderId == currentUser?.uid ||
                (!currentUser?.currentTeamId.isNullOrBlank() && t.teamId == currentUser?.currentTeamId) ||
                myBookedSeats.any { it.teamId == t.teamId }
        }.distinctBy { it.teamId }
    }
    val myTeam = remember(myTeams, selectedMyTeamId) {
        myTeams.firstOrNull { it.teamId == selectedMyTeamId } ?: myTeams.firstOrNull()
    }
    val myTeamSeats by teamRepository.observeTeamSeats(myTeam?.teamId.orEmpty())
        .collectAsState(initial = emptyList())
    val myTeamMessages by teamRepository.observeTeamMessages(myTeam?.teamId.orEmpty())
        .collectAsState(initial = emptyList())
    val myTeamEvents by teamRepository.observeTeamEvents(myTeam?.teamId.orEmpty())
        .collectAsState(initial = emptyList())
    var lastSeenChatTimestampMs by remember { mutableStateOf(0L) }
    var lastSeenCalendarEventId by remember { mutableStateOf<String?>(null) }
    val hasUnreadChat = myTeam != null && myTeamMessages.any {
        it.senderId != currentUser?.uid && it.timestampMs > lastSeenChatTimestampMs
    }
    val hasUnreadCalendar = myTeam != null && myTeamEvents.isNotEmpty() &&
        myTeamEvents.firstOrNull()?.id != lastSeenCalendarEventId

    LaunchedEffect(myTeamMessages, currentUser?.uid) {
        val uid = currentUser?.uid ?: return@LaunchedEffect
        TeamSeatNotificationHelper.ensureBaselineInitialized(appContext, uid)
        val lastChatMs = TeamSeatNotificationHelper.getLastChatMs(appContext, uid)
        val incoming = myTeamMessages
            .filter { it.senderId != uid && it.timestampMs > lastChatMs }
            .sortedBy { it.timestampMs }
        if (incoming.isNotEmpty()) {
            val isInChat = navController.currentDestination?.route == ScreenRoutes.TEAM_GROUP_CHAT
            if (!isInChat) {
                val latest = incoming.last()
                TeamSeatNotificationHelper.showNotification(
                    context = appContext,
                    notificationId = ("chat_${latest.teamId}").hashCode(),
                    title = "رسالة جديدة من ${latest.senderName}",
                    body = latest.text
                )
            }
            TeamSeatNotificationHelper.setLastChatMs(
                appContext,
                uid,
                incoming.maxOf { it.timestampMs }
            )
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
        
    ) {
        // شاشة لوحة التطوير المركزية
        composable(ScreenRoutes.DEV_HUB) {
            DevHubScreen(onNavigate = { route -> navController.navigate(route) })
        }

        // =====================================================================
        // 💻 1. شاشات يوسف (Admin, TA Sheet, Lock & Demo Control)
        // =====================================================================
        composable(ScreenRoutes.TA_SHEET_PREVIEW) {
            TASheetPreviewScreen(
                team = selectedTeam,
                seats = seats,
                isLeader = selectedTeam.leaderId == currentUser?.uid,
                onLockTeamClick = { navController.navigate(ScreenRoutes.LOCK_TEAM) },
                onUnlockTeamClick = {
                    scope.launch {
                        teamRepository.setTeamLocked(selectedTeam.teamId, false)
                            .onSuccess {
                                Toast.makeText(appContext, "تم إعادة فتح التيم لاستقبال الطلبات ✓", Toast.LENGTH_SHORT).show()
                            }
                    }
                },
                onExportPdfClick = { },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.LOCK_TEAM) {
            LockTeamDialog(
                onConfirmLock = {
                    scope.launch {
                        teamRepository.lockTeam(selectedTeam.teamId)
                        PdfExporter.exportTeamSheetWithUri(
                            appContext,
                            selectedTeam.copy(isLocked = true),
                            seats
                        )
                        Toast.makeText(
                            appContext,
                            "تم اعتماد وقفل التيم وحفظ كشف PDF في التنزيلات ✓",
                            Toast.LENGTH_LONG
                        ).show()
                        navController.popBackStack()
                    }
                },
                onDismiss = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.DEMO_CONTROL_CENTER) {
            DemoControlCenterScreen(
                currentPersona = activePersona,
                currentUser = currentUser ?: MockDataProvider.ahmedLeader,
                onTogglePersonaClick = { authRepository.switchDemoPersona() },
                onResetMockDataClick = { /* إعادة ضبط البيانات */ },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.EDIT_TEAM_SEATS) {
            ManageSeatsScreen(
                onSaveSeatsClick = { navController.popBackStack() },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.SUPER_ADMIN) {
            val allUsers by teamRepository.observeAllUsers().collectAsState(initial = emptyList())
            SuperAdminScreen(
                adminEmail = currentUser?.email ?: "youssefmohamedelbasouny@gmail.com",
                users = allUsers,
                teams = teams,
                broadcasts = adminBroadcasts,
                onToggleBanUser = { uid, banned ->
                    scope.launch {
                        teamRepository.setUserBanned(uid, banned)
                        Toast.makeText(
                            appContext,
                            if (banned) "تم حظر المستخدم" else "تم فك الحظر عن المستخدم",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onToggleAdminUser = { uid, isAdmin ->
                    scope.launch {
                        teamRepository.setUserAdmin(uid, isAdmin)
                        Toast.makeText(
                            appContext,
                            if (isAdmin) "تمت ترقية المستخدم لأدمن" else "تمت إزالة صلاحية الأدمن",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onDeleteUser = { uid ->
                    scope.launch {
                        teamRepository.deleteUserRecord(uid)
                        Toast.makeText(appContext, "تم حذف بيانات المستخدم", Toast.LENGTH_SHORT).show()
                    }
                },
                onToggleLockTeam = { teamId, locked ->
                    scope.launch {
                        teamRepository.setTeamLocked(teamId, locked)
                        Toast.makeText(
                            appContext,
                            if (locked) "تم قفل التيم" else "تم فتح التيم",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onDeleteTeam = { teamId ->
                    scope.launch {
                        teamRepository.deleteTeam(teamId)
                        Toast.makeText(appContext, "تم حذف التيم", Toast.LENGTH_SHORT).show()
                    }
                },
                onSendBroadcast = { title, message, onFinished ->
                    scope.launch {
                        val senderEmail = currentUser?.email ?: "youssefmohamedelbasouny@gmail.com"
                        val result = teamRepository.sendAdminBroadcast(title, message, senderEmail)
                        onFinished(result)
                        result.onSuccess { count ->
                            Toast.makeText(
                                appContext,
                                "تم إرسال الرسالة إلى $count مستخدم",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onSendTargetedNotification = { targetUid, title, message, onFinished ->
                    scope.launch {
                        val senderEmail = currentUser?.email ?: "youssefmohamedelbasouny@gmail.com"
                        val result = teamRepository.sendTargetedNotification(targetUid, title, message, senderEmail)
                        onFinished(result)
                    }
                },
                onUpdateUserAvatar = { uid, newEmoji ->
                    scope.launch {
                        teamRepository.updateUserAvatarEmoji(uid, newEmoji)
                            .onSuccess {
                                Toast.makeText(appContext, "تم تحديث أيقونة البروفايل ✓", Toast.LENGTH_SHORT).show()
                            }
                    }
                },
                onRefreshAllAvatars = {
                    scope.launch {
                        teamRepository.refreshAllUserAvatarsByName()
                            .onSuccess { count ->
                                Toast.makeText(
                                    appContext,
                                    if (count > 0) "تم تصحيح $count أيقونة بروفايل حسب الاسم ✓" else "كل الأيقونات متوافقة بالفعل ✓",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                },
                onChangeAdminPassword = { newPass, onFinished ->
                    scope.launch {
                        val result = teamRepository.updateAdminPasscode(newPass)
                        if (result.isSuccess) {
                            adminPasscodeHash = teamRepository.getAdminPasscodeHash()
                        }
                        onFinished(result)
                    }
                },
                onDeleteBroadcast = { broadcastId ->
                    scope.launch {
                        teamRepository.deleteAdminBroadcast(broadcastId)
                        Toast.makeText(appContext, "تم حذف الرسالة", Toast.LENGTH_SHORT).show()
                    }
                },
                onClearBroadcasts = {
                    scope.launch {
                        teamRepository.clearAllAdminBroadcasts()
                        Toast.makeText(appContext, "تم حذف كل الرسائل الجماعية", Toast.LENGTH_SHORT).show()
                    }
                },
                onRefreshData = { onFinished ->
                    scope.launch {
                        teamRepository.refreshAdminData()
                        onFinished()
                        Toast.makeText(appContext, "تم تحديث البيانات من Firebase", Toast.LENGTH_SHORT).show()
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // =====================================================================
        // 🌸 2. شاشات نُهى (Auth & Onboarding)
        // =====================================================================
        composable(ScreenRoutes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    val hasSavedSession = FirebaseAuth.getInstance().currentUser != null || currentUser != null
                    val destination = when {
                        hasSavedSession && currentUser != null && currentUser!!.studentId.isBlank() ->
                            ScreenRoutes.COMPLETE_PROFILE
                        hasSavedSession -> ScreenRoutes.HOME
                        else -> ScreenRoutes.ONBOARDING
                    }
                    navController.navigate(destination) {
                        popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoutes.ONBOARDING) {
            OnboardingScreen(
                onFinishOnboarding = {
                    navController.navigate(ScreenRoutes.LOGIN) {
                        popUpTo(ScreenRoutes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoutes.LOGIN) {
            val context = LocalContext.current
            var authError by remember { mutableStateOf<String?>(null) }
            var isLoading by remember { mutableStateOf(false) }

            val googleSignInClient = remember(context) {
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(context.getString(R.string.default_web_client_id))
                    .requestEmail()
                    .build()
                GoogleSignIn.getClient(context, gso)
            }

            val googleLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { activityResult ->
                val task = GoogleSignIn.getSignedInAccountFromIntent(activityResult.data)
                try {
                    val account = task.getResult(ApiException::class.java)
                    val idToken = account.idToken
                    if (idToken.isNullOrBlank()) {
                        authError = "تعذر الحصول على رمز Google ID Token"
                    } else {
                        scope.launch {
                            isLoading = true
                            authError = null
                            val result = authRepository.signInWithGoogle(idToken)
                            isLoading = false
                            if (result.isSuccess) {
                                val signedInUser = result.getOrNull()
                                if (signedInUser != null && signedInUser.studentId.isBlank()) {
                                    navController.navigate(ScreenRoutes.COMPLETE_PROFILE) {
                                        popUpTo(ScreenRoutes.LOGIN) { inclusive = true }
                                    }
                                } else {
                                    navController.navigate(ScreenRoutes.HOME) {
                                        popUpTo(ScreenRoutes.LOGIN) { inclusive = true }
                                    }
                                }
                            } else {
                                authError = result.exceptionOrNull()?.localizedMessage
                                    ?: "فشل تسجيل الدخول بحساب Google"
                            }
                        }
                    }
                } catch (e: ApiException) {
                    authError = when (e.statusCode) {
                        7 -> "تعذر الاتصال بخدمات Google (7) — تأكد من الإنترنت أو جرّب شبكة أخرى"
                        10 -> "خطأ في توقيع التطبيق مع Firebase (10) — راجع بصمة SHA-1"
                        12501 -> "تم إلغاء تسجيل الدخول بحساب Google"
                        12500 -> "تعذر تسجيل الدخول بـ Google — حدّث Google Play Services وحاول تاني"
                        else -> "تعذر تسجيل الدخول بحساب Google (${e.statusCode})"
                    }
                }
            }

            LoginScreen(
                initialEmail = selectedLoginEmail,
                onLoginClick = { email, password ->
                    scope.launch {
                        isLoading = true
                        authError = null
                        val result = authRepository.login(email, password)
                        isLoading = false
                        if (result.isSuccess) {
                            result.getOrNull()?.let { signedInUser ->
                                savedAccountManager.saveAccount(signedInUser, password)
                                savedAccounts = savedAccountManager.getSavedAccounts()
                            }
                            navController.navigate(ScreenRoutes.HOME) {
                                popUpTo(ScreenRoutes.LOGIN) { inclusive = true }
                            }
                        } else {
                            authError = result.exceptionOrNull()?.localizedMessage
                                ?: "فشل تسجيل الدخول، تأكد من البيانات"
                        }
                    }
                },
                onNavigateToRegister = { navController.navigate(ScreenRoutes.REGISTER) },
                onSendPasswordReset = { email, onFinished ->
                    scope.launch {
                        onFinished(authRepository.sendPasswordResetEmail(email))
                    }
                },
                onGoogleSignInClick = {
                    authError = null
                    googleSignInClient.signOut().addOnCompleteListener {
                        googleLauncher.launch(googleSignInClient.signInIntent)
                    }
                },
                errorMessage = authError,
                isLoading = isLoading
            )
        }

        composable(ScreenRoutes.REGISTER) {
            var authError by remember { mutableStateOf<String?>(null) }
            var isLoading by remember { mutableStateOf(false) }
            RegisterScreen(
                onRegisterCompleteClick = { name, studentId, email, password, role, major ->
                    scope.launch {
                        isLoading = true
                        authError = null
                        val result = authRepository.register(name, studentId, email, password, role, major)
                        isLoading = false
                        if (result.isSuccess) {
                            result.getOrNull()?.let { registeredUser ->
                                savedAccountManager.saveAccount(registeredUser, password)
                                savedAccounts = savedAccountManager.getSavedAccounts()
                            }
                            navController.navigate(ScreenRoutes.HOME) {
                                popUpTo(ScreenRoutes.LOGIN) { inclusive = true }
                            }
                        } else {
                            authError = result.exceptionOrNull()?.localizedMessage
                                ?: "تعذر إنشاء الحساب، حاول مرة أخرى"
                        }
                    }
                },
                onBackToLogin = { navController.popBackStack() },
                errorMessage = authError,
                isLoading = isLoading
            )
        }

        composable(ScreenRoutes.COMPLETE_PROFILE) {
            var profileError by remember { mutableStateOf<String?>(null) }
            var isLoading by remember { mutableStateOf(false) }
            CompleteProfileScreen(
                initialName = currentUser?.name.orEmpty(),
                onSaveCompleteProfileClick = { name, studentId, role, major, isLeader ->
                    scope.launch {
                        isLoading = true
                        profileError = null
                        val result = authRepository.completeProfile(name, studentId, role, major, isLeader)
                        isLoading = false
                        if (result.isSuccess) {
                            navController.navigate(ScreenRoutes.HOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        } else {
                            profileError = result.exceptionOrNull()?.localizedMessage
                                ?: "تعذر حفظ البيانات، حاول مرة أخرى"
                        }
                    }
                },
                errorMessage = profileError,
                isLoading = isLoading
            )
        }

        // =====================================================================
        // 🔍 3. شاشات خالد (Explore, Search, Course Hub & Team Overview)
        // =====================================================================
        composable(ScreenRoutes.HOME) {
            var showHomeChatPicker by remember { mutableStateOf(false) }

            MainAppShell(
                currentUser = currentUser ?: MockDataProvider.saraStudent,
                teams = teams,
                seats = seats,
                myTeams = myTeams,
                selectedMyTeamId = selectedMyTeamId,
                onSelectMyTeam = { teamId -> selectedMyTeamId = teamId },
                myTeamSeats = myTeamSeats,
                unreadNotificationsCount = if (appSettings.notificationsEnabled) userNotifications.count { !it.isRead } else 0,
                leaderPendingSeats = leaderPendingSeats,
                hasUnreadChat = hasUnreadChat,
                hasUnreadCalendar = hasUnreadCalendar,
                savedAccounts = savedAccounts,
                appSettings = appSettings,
                onUpdateSettings = onUpdateAppSettings,
                onTeamClick = { teamId ->
                    selectedTeamId = teamId
                    navController.navigate(ScreenRoutes.TEAM_DETAILS_OVERVIEW)
                },
                onReviewLeaderRequestsClick = { teamId ->
                    selectedTeamId = teamId
                    navController.navigate(ScreenRoutes.REVIEW_APPLICATIONS)
                },
                onCreateTeamClick = { navController.navigate(ScreenRoutes.CREATE_TEAM_INFO) },
                onNotificationsClick = { navController.navigate(ScreenRoutes.NOTIFICATIONS) },
                onMyApplicationsClick = { navController.navigate(ScreenRoutes.MY_APPLICATIONS) },
                onSwitchPersona = { authRepository.switchDemoPersona() },
                onOpenCalendarClick = {
                    lastSeenCalendarEventId = myTeamEvents.firstOrNull()?.id
                    navController.navigate(ScreenRoutes.TEAM_CALENDAR)
                },
                onOpenTASheetClick = {
                    myTeam?.let { selectedTeamId = it.teamId }
                    navController.navigate(ScreenRoutes.TA_SHEET_PREVIEW)
                },
                onOpenChatClick = {
                    myTeam?.let { selectedTeamId = it.teamId }
                    lastSeenChatTimestampMs = System.currentTimeMillis()
                    navController.navigate(ScreenRoutes.TEAM_GROUP_CHAT)
                },
                onHomeChatClick = {
                    when {
                        myTeams.isEmpty() -> {
                            Toast.makeText(appContext, "أنت مش في أي تيم حالياً", Toast.LENGTH_SHORT).show()
                        }
                        myTeams.size == 1 -> {
                            selectedTeamId = myTeams.first().teamId
                            lastSeenChatTimestampMs = System.currentTimeMillis()
                            navController.navigate(ScreenRoutes.TEAM_GROUP_CHAT)
                        }
                        else -> {
                            showHomeChatPicker = true
                        }
                    }
                },
                onReviewRequestsClick = {
                    myTeam?.teamId?.let { selectedTeamId = it }
                    navController.navigate(ScreenRoutes.REVIEW_APPLICATIONS)
                },
                onRemoveMemberClick = { seat ->
                    scope.launch {
                        val result = teamRepository.removeMemberFromTeam(seat.id)
                        result.onSuccess {
                            Toast.makeText(appContext, "تم إزالة العضو من الفريق", Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            Toast.makeText(
                                appContext,
                                err.localizedMessage ?: "تعذر إزالة العضو",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onDeleteTeamClick = {
                    myTeam?.let { teamToDelete ->
                        scope.launch {
                            val result = teamRepository.deleteTeam(teamToDelete.teamId)
                            result.onSuccess {
                                if (selectedTeamId == teamToDelete.teamId) {
                                    selectedTeamId = ""
                                }
                                Toast.makeText(appContext, "تم حذف التيم بنجاح", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                Toast.makeText(
                                    appContext,
                                    err.localizedMessage ?: "تعذر حذف التيم",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                },
                onOpenDemoCenterClick = { navController.navigate(ScreenRoutes.DEMO_CONTROL_CENTER) },
                onOpenSuperAdminClick = { navController.navigate(ScreenRoutes.SUPER_ADMIN) },
                onToggleLockTeamClick = { lock ->
                    myTeam?.let { t ->
                        scope.launch {
                            teamRepository.setTeamLocked(t.teamId, lock).onSuccess {
                                Toast.makeText(
                                    appContext,
                                    if (lock) "تم قفل التيم (لا يستقبل طلبات جديدة) 🔒" else "تم فتح التيم لاستقبال الطلبات 🔓",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                },
                adminPasscodeHash = adminPasscodeHash,
                onSaveProfileChanges = { role, github, linkedin ->
                    scope.launch { authRepository.updateProfile(role, github, linkedin) }
                },
                onUpdateNameClick = { newName ->
                    scope.launch {
                        authRepository.updateProfile(
                            roleTag = currentUser?.roleTag ?: "Android Developer",
                            githubUrl = currentUser?.githubUrl.orEmpty(),
                            linkedinUrl = currentUser?.linkedinUrl.orEmpty(),
                            name = newName
                        )
                        Toast.makeText(appContext, "تم تحديث الاسم", Toast.LENGTH_SHORT).show()
                    }
                },
                onUpdateAvatarClick = { emoji, photoBase64 ->
                    scope.launch {
                        authRepository.updateAvatar(emoji, photoBase64)
                        Toast.makeText(appContext, "تم تحديث صورة البروفايل", Toast.LENGTH_SHORT).show()
                    }
                },
                onLeaveTeamClick = {
                    myTeam?.let { activeTeam ->
                        scope.launch {
                            teamRepository.leaveTeam(activeTeam.teamId, currentUser?.uid.orEmpty())
                            Toast.makeText(appContext, "تمت مغادرة الفريق", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onUpdateTeamDetailsClick = { doctor, ta, github, drive, completed ->
                    myTeam?.let { activeTeam ->
                        scope.launch {
                            teamRepository.updateTeamDetails(
                                teamId = activeTeam.teamId,
                                supervisorDoctor = doctor,
                                teachingAssistant = ta,
                                githubRepo = github,
                                driveFolder = drive,
                                isCompleted = completed
                            )
                            Toast.makeText(appContext, "تم تحديث بيانات المشروع", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onSwitchToAccountClick = { account ->
                    if (account.savedPassword.isNotBlank()) {
                        scope.launch {
                            val res = authRepository.login(account.email, account.savedPassword)
                            res.onSuccess {
                                Toast.makeText(appContext, "تم التبديل إلى ${account.name}", Toast.LENGTH_SHORT).show()
                            }.onFailure {
                                selectedLoginEmail = account.email
                                authRepository.logout()
                                Toast.makeText(appContext, "أدخل كلمة المرور لإكمال التبديل", Toast.LENGTH_SHORT).show()
                                navController.navigate(ScreenRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    } else {
                        val gsoBuilder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                            .requestIdToken(appContext.getString(R.string.default_web_client_id))
                            .requestEmail()
                        if (account.email.isNotBlank()) {
                            gsoBuilder.setAccountName(account.email)
                        }
                        val switchClient = GoogleSignIn.getClient(appContext, gsoBuilder.build())
                        switchClient.silentSignIn()
                            .addOnSuccessListener { googleAcc ->
                                val idToken = googleAcc.idToken
                                if (!idToken.isNullOrBlank()) {
                                    scope.launch {
                                        val res = authRepository.signInWithGoogle(idToken)
                                        res.onSuccess { user ->
                                            Toast.makeText(appContext, "تم التبديل إلى ${user.name}", Toast.LENGTH_SHORT).show()
                                        }.onFailure {
                                            googleSwitchLauncher.launch(switchClient.signInIntent)
                                        }
                                    }
                                } else {
                                    googleSwitchLauncher.launch(switchClient.signInIntent)
                                }
                            }
                            .addOnFailureListener {
                                googleSwitchLauncher.launch(switchClient.signInIntent)
                            }
                    }
                },
                onRemoveSavedAccountClick = { account ->
                    savedAccountManager.removeAccount(account.uid)
                    savedAccounts = savedAccountManager.getSavedAccounts()
                    Toast.makeText(appContext, "تم حذف الحساب من القائمة", Toast.LENGTH_SHORT).show()
                },
                onLogoutClick = {
                    selectedLoginEmail = ""
                    authRepository.logout()
                    navController.navigate(ScreenRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )

            if (showHomeChatPicker) {
                TeamChatPickerBottomSheet(
                    teams = myTeams,
                    isDarkMode = appSettings.isDarkMode,
                    onSelectTeam = { teamOption ->
                        showHomeChatPicker = false
                        selectedTeamId = teamOption.teamId
                        selectedMyTeamId = teamOption.teamId
                        lastSeenChatTimestampMs = System.currentTimeMillis()
                        navController.navigate(ScreenRoutes.TEAM_GROUP_CHAT)
                    },
                    onDismiss = { showHomeChatPicker = false }
                )
            }
        }

        composable(ScreenRoutes.SEARCH) {
            SearchAndFilterScreen(
                teams = teams,
                onTeamClick = { teamId ->
                    selectedTeamId = teamId
                    navController.navigate(ScreenRoutes.TEAM_DETAILS_OVERVIEW)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.COURSE_HUB) {
            CourseHubScreen(
                teamsInCourse = teams,
                onTeamClick = { teamId ->
                    selectedTeamId = teamId
                    navController.navigate(ScreenRoutes.TEAM_DETAILS_OVERVIEW)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.TEAM_DETAILS_OVERVIEW) {
            TeamDetailsOverviewScreen(
                team = selectedTeam,
                seats = seats,
                canViewMemberNames = selectedTeam.leaderId == currentUser?.uid ||
                    myTeams.any { it.teamId == selectedTeam.teamId },
                onOpenSeatMapClick = { navController.navigate(ScreenRoutes.SEAT_MAP) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // =====================================================================
        // ⚡ 4. شاشات حسام (Profile, Requests & Notifications)
        // =====================================================================
        composable(ScreenRoutes.MY_PROFILE) {
            MyProfileScreen(
                user = currentUser ?: MockDataProvider.saraStudent,
                onSaveChangesClick = { role, github, linkedin ->
                    scope.launch { authRepository.updateProfile(role, github, linkedin) }
                },
                onLogoutClick = {
                    authRepository.logout()
                    navController.navigate(ScreenRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.STUDENT_PUBLIC_PROFILE) {
            StudentPublicProfileSheet(
                student = currentUser ?: MockDataProvider.saraStudent,
                onDismiss = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.MY_APPLICATIONS) {
            val myAppliedSeats by teamRepository.observeApplicantSeats(currentUser?.uid.orEmpty())
                .collectAsState(initial = emptyList())
            MyApplicationsScreen(
                myAppliedSeats = myAppliedSeats,
                onCancelApplicationClick = { seatId ->
                    scope.launch { teamRepository.rejectOrCancelSeat(seatId) }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                notifications = userNotifications,
                onNotificationClick = { item ->
                    if (item.type == NotificationType.NEW_REQUEST) {
                        val leaderTeam = teams.firstOrNull { it.leaderId == currentUser?.uid }
                        val isLeaderNotification = leaderTeam != null &&
                            (item.teamId.isBlank() || item.teamId == leaderTeam.teamId) &&
                            !item.title.contains("قيد الانتظار")
                        if (isLeaderNotification) {
                            selectedTeamId = leaderTeam!!.teamId
                            navController.navigate(ScreenRoutes.REVIEW_APPLICATIONS)
                        } else if (item.teamId.isNotBlank()) {
                            selectedTeamId = item.teamId
                            navController.navigate(ScreenRoutes.TEAM_DETAILS_OVERVIEW)
                        }
                    } else if (item.type == NotificationType.ACCEPTED) {
                        val targetTeamId = item.teamId.ifBlank {
                            currentUser?.currentTeamId.orEmpty().ifBlank { myTeam?.teamId.orEmpty() }
                        }
                        if (targetTeamId.isNotBlank()) {
                            selectedTeamId = targetTeamId
                            navController.navigate(ScreenRoutes.TEAM_WORKSPACE)
                        }
                    }
                },
                onMarkSingleReadClick = { notifId ->
                    currentUser?.uid?.let { uid ->
                        scope.launch { teamRepository.markNotificationRead(uid, notifId) }
                    }
                },
                onMarkAllReadClick = {
                    currentUser?.uid?.let { uid ->
                        scope.launch { teamRepository.markAllNotificationsRead(uid) }
                    }
                },
                onClearAllClick = {
                    currentUser?.uid?.let { uid ->
                        scope.launch { teamRepository.clearUserNotifications(uid) }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // =====================================================================
        // 💺 5. شاشات إسراء (Seat Map Engine & Creation Flow)
        // =====================================================================
        composable(ScreenRoutes.SEAT_MAP) {
            val context = LocalContext.current
            val activeUid = currentUser?.uid ?: FirebaseAuth.getInstance().currentUser?.uid
            val hasExistingSlotInTeam = !activeUid.isNullOrBlank() && seats.any { seat ->
                seat.applicantId == activeUid &&
                    (seat.status == SeatStatus.PENDING || seat.status == SeatStatus.BOOKED)
            }
            InteractiveSeatMapScreen(
                team = selectedTeam,
                seats = seats,
                isCurrentUserLeader = activeUid == selectedTeam.leaderId,
                canViewMemberNames = selectedTeam.leaderId == activeUid ||
                    myTeams.any { it.teamId == selectedTeam.teamId },
                currentUserId = activeUid,
                onSeatClick = { clickedSeatLabel ->
                    if (selectedTeam.isLocked) {
                        Toast.makeText(
                            appContext,
                            "هذا الفريق مقفول حالياً من قِبل القائد ولا يستقبل طلبات جديدة",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@InteractiveSeatMapScreen
                    }
                    if (hasExistingSlotInTeam) {
                        Toast.makeText(
                            context,
                            "مش متاح ليك غير مكان واحد",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@InteractiveSeatMapScreen
                    }
                    val targetSeat = seats.firstOrNull {
                        it.seatLabel == clickedSeatLabel || it.id == clickedSeatLabel
                    }
                    selectedSeatId = targetSeat?.id ?: seats.firstOrNull {
                        it.status == SeatStatus.AVAILABLE
                    }?.id ?: "seat_4"
                    navController.navigate(ScreenRoutes.SEAT_BOOKING)
                },
                onOpenWorkspaceClick = { navController.navigate(ScreenRoutes.TEAM_WORKSPACE) },
                onReviewRequestsClick = { navController.navigate(ScreenRoutes.REVIEW_APPLICATIONS) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.CREATE_TEAM_INFO) {
            CreateTeamInfoScreen(
                onNextStepClick = { name, course, description, seatCount ->
                    draftTeamName = name
                    draftTeamCourse = course
                    draftTeamDesc = description
                    draftTeamSeatCount = seatCount
                    navController.navigate(ScreenRoutes.CREATE_TEAM_SEATS)
                },
                onNextWithDetails = { name, course, description, seatCount, doctor, ta, github, drive ->
                    draftTeamName = name
                    draftTeamCourse = course
                    draftTeamDesc = description
                    draftTeamDoctor = doctor
                    draftTeamTA = ta
                    draftTeamGithub = github
                    draftTeamDrive = drive
                    draftTeamSeatCount = seatCount
                    navController.navigate(ScreenRoutes.CREATE_TEAM_SEATS)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.CREATE_TEAM_SEATS) {
            val context = LocalContext.current
            CreateTeamSeatsScreen(
                seatCount = draftTeamSeatCount,
                onBack = { navController.popBackStack() },
                onPublish = { roles ->
                    scope.launch {
                        val fbUser = FirebaseAuth.getInstance().currentUser
                        val activeLeaderId = currentUser?.uid ?: fbUser?.uid.orEmpty()
                        val activeLeaderName = currentUser?.name?.takeIf { it.isNotBlank() }
                            ?: fbUser?.displayName?.takeIf { it.isNotBlank() }
                            ?: "قائد الفريق"
                        val result = teamRepository.createTeam(
                            projectName = draftTeamName,
                            category = draftTeamCourse,
                            description = draftTeamDesc,
                            leaderId = activeLeaderId,
                            leaderName = activeLeaderName,
                            seatRoles = roles,
                            supervisorDoctor = draftTeamDoctor,
                            teachingAssistant = draftTeamTA,
                            githubRepo = draftTeamGithub,
                            driveFolder = draftTeamDrive
                        )
                        result.onSuccess { created ->
                            selectedTeamId = created.teamId
                            navController.navigate(ScreenRoutes.SEAT_MAP) {
                                popUpTo(ScreenRoutes.HOME)
                            }
                        }.onFailure { err ->
                            Toast.makeText(
                                context,
                                err.localizedMessage ?: "تعذر إنشاء الفريق",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )
        }

        composable(ScreenRoutes.SEAT_BOOKING) {
            val context = LocalContext.current
            SeatBookingBottomSheetContent(
                onConfirmBookingClick = { note ->
                    scope.launch {
                        val fbUser = FirebaseAuth.getInstance().currentUser
                        val activeStudentId = currentUser?.uid ?: fbUser?.uid.orEmpty()
                        val activeStudentName = currentUser?.name?.takeIf { it.isNotBlank() }
                            ?: fbUser?.displayName?.takeIf { it.isNotBlank() }
                            ?: fbUser?.email?.substringBefore("@")
                            ?: "طالب"
                        val result = teamRepository.requestSeatBooking(
                            seatId = selectedSeatId,
                            studentId = activeStudentId,
                            studentName = activeStudentName,
                            note = note
                        )
                        result.onFailure { err ->
                            Toast.makeText(
                                context,
                                err.localizedMessage ?: "تعذر حجز المقعد",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        navController.popBackStack()
                    }
                },
                onDismiss = { navController.popBackStack() }
            )
        }

        // =====================================================================
        // 📑 6. شاشات آلاء (Workspace, Chat, Calendar & Review)
        // =====================================================================
        composable(ScreenRoutes.TEAM_WORKSPACE) {
            TeamWorkspaceScreen(
                team = selectedTeam,
                seats = seats,
                isLeader = selectedTeam.leaderId == currentUser?.uid,
                pendingRequestsCount = seats.count { it.status == SeatStatus.PENDING },
                onReviewRequestsClick = { navController.navigate(ScreenRoutes.REVIEW_APPLICATIONS) },
                onRemoveMemberClick = { seat ->
                    scope.launch { teamRepository.removeMemberFromTeam(seat.id) }
                },
                onDeleteTeamClick = {
                    scope.launch {
                        teamRepository.deleteTeam(selectedTeam.teamId)
                        navController.popBackStack()
                    }
                },
                onLeaveTeamClick = {
                    scope.launch {
                        teamRepository.leaveTeam(selectedTeam.teamId, currentUser?.uid.orEmpty())
                        navController.popBackStack()
                    }
                },
                onUpdateTeamDetailsClick = { doc, ta, github, drive, completed ->
                    scope.launch {
                        teamRepository.updateTeamDetails(
                            teamId = selectedTeam.teamId,
                            supervisorDoctor = doc,
                            teachingAssistant = ta,
                            githubRepo = github,
                            driveFolder = drive,
                            isCompleted = completed
                        )
                    }
                },
                onOpenCalendarClick = {
                    lastSeenCalendarEventId = myTeamEvents.firstOrNull()?.id
                    navController.navigate(ScreenRoutes.TEAM_CALENDAR)
                },
                onOpenTASheetClick = {
                    myTeam?.let { selectedTeamId = it.teamId }
                    navController.navigate(ScreenRoutes.TA_SHEET_PREVIEW)
                },
                onOpenChatClick = {
                    lastSeenChatTimestampMs = System.currentTimeMillis()
                    navController.navigate(ScreenRoutes.TEAM_GROUP_CHAT)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.TEAM_GROUP_CHAT) {
            val activeTeam = teams.firstOrNull { it.teamId == selectedTeamId }
                ?: myTeam
                ?: teams.firstOrNull()
                ?: MockDataProvider.sampleTeam
            val liveMessages by teamRepository.observeTeamMessages(activeTeam.teamId)
                .collectAsState(initial = emptyList())
            LaunchedEffect(activeTeam.teamId, liveMessages.size) {
                val uid = currentUser?.uid.orEmpty()
                if (activeTeam.teamId.isNotBlank() && uid.isNotBlank()) {
                    teamRepository.markTeamMessagesRead(activeTeam.teamId, uid)
                }
            }
            val fbUser = FirebaseAuth.getInstance().currentUser
            val activeSenderId = currentUser?.uid ?: fbUser?.uid.orEmpty()
            val activeSenderName = currentUser?.name?.takeIf { it.isNotBlank() }
                ?: fbUser?.displayName?.takeIf { it.isNotBlank() }
                ?: "عضو"
            TeamGroupChatScreen(
                team = activeTeam,
                liveMessages = liveMessages,
                currentUserId = activeSenderId,
                onSendMessageClick = { messageText ->
                    scope.launch {
                        teamRepository.sendTeamMessage(
                            teamId = activeTeam.teamId,
                            senderId = activeSenderId,
                            senderName = activeSenderName,
                            text = messageText,
                            senderAvatarEmoji = currentUser?.avatarEmoji?.takeIf { it.isNotBlank() }
                                ?: com.stackmates.teamseat.core.utils.AvatarHelper.inferAvatarForName(activeSenderName),
                            senderPhotoBase64 = currentUser?.photoBase64 ?: ""
                        )
                    }
                },
                onSendVoiceClick = { audioBase64, durationSec ->
                    scope.launch {
                        teamRepository.sendTeamMessage(
                            teamId = activeTeam.teamId,
                            senderId = activeSenderId,
                            senderName = activeSenderName,
                            text = "🎤 رسالة صوتية",
                            senderAvatarEmoji = currentUser?.avatarEmoji?.takeIf { it.isNotBlank() }
                                ?: com.stackmates.teamseat.core.utils.AvatarHelper.inferAvatarForName(activeSenderName),
                            senderPhotoBase64 = currentUser?.photoBase64 ?: "",
                            audioBase64 = audioBase64,
                            audioDurationSec = durationSec
                        )
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.TEAM_CALENDAR) {
            val activeTeam = myTeam
                ?: teams.firstOrNull { it.teamId == selectedTeamId }
                ?: teams.firstOrNull { it.teamId == currentUser?.currentTeamId }
                ?: teams.firstOrNull()
                ?: MockDataProvider.sampleTeam
            val liveEvents by teamRepository.observeTeamEvents(activeTeam.teamId)
                .collectAsState(initial = emptyList())
            TeamCalendarScreen(
                events = liveEvents,
                onAddEventClick = { title, date, time, type ->
                    scope.launch {
                        val result = teamRepository.addTeamEvent(
                            teamId = activeTeam.teamId,
                            title = title,
                            date = date,
                            time = time,
                            type = type,
                            addedByName = currentUser?.name?.ifBlank { "أحد أعضاء التيم" } ?: "أحد أعضاء التيم",
                            addedByUid = currentUser?.uid.orEmpty()
                        )
                        result.onSuccess {
                            Toast.makeText(appContext, "تم حفظ الموعد بنجاح ✓", Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            Toast.makeText(
                                appContext,
                                err.localizedMessage ?: "تعذر حفظ الموعد",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.REVIEW_APPLICATIONS) {
            val leaderTeamId = selectedTeamId.ifBlank {
                teams.firstOrNull { it.leaderId == currentUser?.uid }?.teamId
                    ?: currentUser?.currentTeamId.orEmpty()
            }
            val leaderSeats by teamRepository.observeTeamSeats(leaderTeamId)
                .collectAsState(initial = emptyList())
            val pendingSeats = remember(leaderSeats) {
                leaderSeats.filter { it.status == SeatStatus.PENDING }
            }
            var inspectedApplicant by remember { mutableStateOf<com.stackmates.teamseat.core.model.User?>(null) }

            ReviewApplicationsScreen(
                pendingSeats = pendingSeats,
                onViewProfileClick = { applicantId ->
                    scope.launch {
                        val userProfile = teamRepository.getUserById(applicantId)
                        if (userProfile != null) {
                            inspectedApplicant = userProfile
                        } else {
                            Toast.makeText(appContext, "تعذر تحميل بروفايل الطالب", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onAcceptApplicantClick = { seat ->
                    scope.launch {
                        seat.applicantId?.let { applicantId ->
                            teamRepository.acceptApplicantBatch(seat.id, applicantId)
                        }
                    }
                },
                onRejectApplicantClick = { seat ->
                    scope.launch { teamRepository.rejectOrCancelSeat(seat.id) }
                },
                onBackClick = { navController.popBackStack() }
            )

            val applicantToShow = inspectedApplicant
            if (applicantToShow != null) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { inspectedApplicant = null }
                ) {
                    StudentPublicProfileSheet(
                        student = applicantToShow,
                        onOpenGithubClick = { url ->
                            runCatching {
                                val normalized = if (url.startsWith("http")) url else "https://$url"
                                appContext.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(normalized)
                                    )
                                )
                            }
                        },
                        onDismiss = { inspectedApplicant = null }
                    )
                }
            }
        }
    }
}
