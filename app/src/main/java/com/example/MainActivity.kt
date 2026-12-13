package com.example

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.preferences.ThemePreferences
import com.example.data.repository.LiquidCallRepository
import com.example.telecom.DefaultDialerHelper
import com.example.telecom.FullScreenCallNotifier
import com.example.ui.LiquidCallViewModel
import com.example.ui.components.DockTab
import kotlinx.coroutines.launch
import com.example.ui.components.LiquidAmbientBackdrop
import com.example.ui.components.LiquidGlassDock
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidIcons
import com.example.ui.components.LocalIsAppActive
import com.example.ui.screens.ActiveCallOverlay
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.ContactDetailSheet
import com.example.ui.screens.ContactEditorSheet
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.IncomingCallOverlay
import com.example.ui.screens.KeypadScreen
import com.example.ui.screens.RecentsScreen
import com.example.ui.screens.SpamShieldSheet
import com.example.ui.screens.ThemeStudioSheet
import com.example.ui.theme.LiquidCallTheme
import com.example.ui.theme.LocalLiquidColors

class MainActivity : ComponentActivity() {
    private var pendingLaunchTab by mutableStateOf<DockTab?>(null)
    private var pendingIncomingNumber by mutableStateOf<String?>(null)
    private var pendingDialIntentNumber by mutableStateOf<String?>(null)
    private var hasPendingDialIntent by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureSmoothWindowTransitions()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        // Defend against overlay tapjacking / click-hijacking attacks
        window.decorView.filterTouchesWhenObscured = true

        handleLaunchIntent(intent)

        val database = AppDatabase.getInstance(applicationContext)
        val themePrefs = ThemePreferences(applicationContext)
        val repository = LiquidCallRepository(database, themePrefs)

        setContent {
            val viewModel: LiquidCallViewModel = viewModel(
                factory = LiquidCallViewModel.Factory(repository)
            )
            LaunchedEffect(pendingLaunchTab) {
                pendingLaunchTab?.let { targetTab ->
                    viewModel.closeMessageThread()
                    viewModel.selectTab(targetTab)
                    pendingLaunchTab = null
                }
            }
            LaunchedEffect(hasPendingDialIntent, pendingDialIntentNumber) {
                if (hasPendingDialIntent) {
                    viewModel.openDialerWithNumber(pendingDialIntentNumber)
                    pendingDialIntentNumber = null
                    hasPendingDialIntent = false
                }
            }
            LaunchedEffect(pendingIncomingNumber) {
                pendingIncomingNumber?.let { phone ->
                    viewModel.handleFullScreenIncomingIntent(phone)
                    pendingIncomingNumber = null
                }
            }
            LiquidCallApp(
                viewModel = viewModel,
                onImmersiveFullScreenChanged = ::setImmersiveFullScreenMode
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    override fun finish() {
        super.finish()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.liquid_close_enter, R.anim.liquid_close_exit)
        }
    }

    private fun configureSmoothWindowTransitions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                Activity.OVERRIDE_TRANSITION_OPEN,
                R.anim.liquid_open_enter,
                R.anim.liquid_open_exit
            )
            overrideActivityTransition(
                Activity.OVERRIDE_TRANSITION_CLOSE,
                R.anim.liquid_close_enter,
                R.anim.liquid_close_exit
            )
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.liquid_open_enter, R.anim.liquid_open_exit)
        }
    }

    private fun handleLaunchIntent(launchIntent: Intent?) {
        val verifiedIncoming = FullScreenCallNotifier.extractVerifiedIncomingNumber(launchIntent)
        if (!verifiedIncoming.isNullOrBlank()) {
            pendingIncomingNumber = verifiedIncoming
            return
        }
        val action = launchIntent?.action
        if (action == Intent.ACTION_DIAL ||
            (action == Intent.ACTION_VIEW && launchIntent.data?.scheme.equals("tel", ignoreCase = true))
        ) {
            val rawTel = launchIntent.data?.schemeSpecificPart
            pendingDialIntentNumber = rawTel?.let { FullScreenCallNotifier.sanitizePhoneNumber(it) }
            hasPendingDialIntent = true
            return
        }
        pendingLaunchTab = resolveLaunchTab(launchIntent)
    }

    private fun resolveLaunchTab(launchIntent: Intent?): DockTab {
        val componentName = launchIntent?.component?.className.orEmpty()
        return if (componentName.endsWith("ContactsLauncherAlias")) {
            DockTab.CONTACTS
        } else {
            DockTab.RECENTS
        }
    }

    private fun setImmersiveFullScreenMode(enabled: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller.show(WindowInsetsCompat.Type.systemBars())
            FullScreenCallNotifier.cancelIncomingCallNotification(this)
        }
    }
}

@Composable
private fun LiquidCallApp(
    viewModel: LiquidCallViewModel,
    onImmersiveFullScreenChanged: (Boolean) -> Unit
) {
    val themeSettings by viewModel.themeSettings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val blockedNumbers by viewModel.blockedNumbers.collectAsStateWithLifecycle()
    val missedBadge by viewModel.unreadMissedCount.collectAsStateWithLifecycle()
    val dialedNumber by viewModel.dialedNumber.collectAsStateWithLifecycle()
    val activeThreadPhone by viewModel.activeThreadPhone.collectAsStateWithLifecycle()
    val activeThreadMessages by viewModel.activeThreadMessages.collectAsStateWithLifecycle()
    val selectedContact by viewModel.selectedContactDetail.collectAsStateWithLifecycle()
    val editorSheet by viewModel.editorSheet.collectAsStateWithLifecycle()
    val showThemeStudio by viewModel.showThemeStudio.collectAsStateWithLifecycle()
    val showSpamShield by viewModel.showSpamShield.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val incomingCall by viewModel.incomingCall.collectAsStateWithLifecycle()
    val bannerNotice by viewModel.bannerNotice.collectAsStateWithLifecycle()

    val blockedNormalizedSet = remember(blockedNumbers) {
        blockedNumbers.map { it.normalizedNumber }.toSet()
    }

    // Track foreground lifecycle + Android Battery Saver to eliminate background GPU drain
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isForeground by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var isPowerSaveMode by remember {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        mutableStateOf(pm?.isPowerSaveMode == true)
    }
    var isDefaultPhoneApp by remember {
        mutableStateOf(DefaultDialerHelper.isDefaultPhoneApp(context))
    }

    val defaultDialerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val nowDefault = DefaultDialerHelper.isDefaultPhoneApp(context)
        isDefaultPhoneApp = nowDefault
        if (nowDefault) {
            viewModel.notifyBanner(context.getString(R.string.default_phone_applied_notice))
        }
    }

    val requestDefaultPhoneApp: () -> Unit = {
        if (DefaultDialerHelper.isDefaultPhoneApp(context)) {
            DefaultDialerHelper.openDefaultAppsSettings(context)
        } else {
            val roleIntent = DefaultDialerHelper.createDefaultPhoneRequestIntent(context)
            if (roleIntent != null) {
                runCatching {
                    defaultDialerLauncher.launch(roleIntent)
                }.onFailure {
                    DefaultDialerHelper.openDefaultAppsSettings(context)
                }
            } else {
                DefaultDialerHelper.openDefaultAppsSettings(context)
            }
        }
    }

    val placeAppOrCarrierCall: (phoneNumber: String, contact: com.example.data.model.ContactEntity?, isVideo: Boolean) -> Unit =
        { phone, contact, isVideo ->
            val placedCarrier = !isVideo && DefaultDialerHelper.placeCarrierCallIfDefault(context, phone)
            if (!placedCarrier) {
                viewModel.startCall(phone, contact, isVideo)
            }
        }

    // Ultra-smooth GPU-composited Liquid Bloom animation when opening the app
    val launchScale = remember { Animatable(0.975f) }
    val launchAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch {
            launchAlpha.animateTo(1f, tween(durationMillis = 200, easing = FastOutSlowInEasing))
        }
        launch {
            launchScale.animateTo(
                1f,
                spring(dampingRatio = 0.84f, stiffness = 360f)
            )
        }
    }

    DisposableEffect(lifecycleOwner, context) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isForeground = true
                    isDefaultPhoneApp = DefaultDialerHelper.isDefaultPhoneApp(context)
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isForeground = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        val powerReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                isPowerSaveMode = pm?.isPowerSaveMode == true
            }
        }
        runCatching {
            context.registerReceiver(
                powerReceiver,
                IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            )
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            runCatching { context.unregisterReceiver(powerReceiver) }
        }
    }

    val isAppActive = isForeground && !isPowerSaveMode
    val isFullScreenIncomingActive = incomingCall != null && themeSettings.fullScreenIncomingCall
    val isFullScreenCallVisible = activeCall != null || isFullScreenIncomingActive
    val dockReservedHeight = 104.dp

    // Automatically toggle true Android immersive full-screen mode & keep screen awake for incoming calls
    DisposableEffect(isFullScreenIncomingActive) {
        onImmersiveFullScreenChanged(isFullScreenIncomingActive)
        onDispose {
            if (isFullScreenIncomingActive) {
                onImmersiveFullScreenChanged(false)
            }
        }
    }

    LiquidCallTheme(settings = themeSettings) {
        CompositionLocalProvider(LocalIsAppActive provides isAppActive) {
            val liquid = LocalLiquidColors.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = launchScale.value
                        scaleY = launchScale.value
                        alpha = launchAlpha.value
                    }
            ) {
                // Pause backdrop & dock GPU animations when obscured by full-screen call overlays
                CompositionLocalProvider(
                    LocalIsAppActive provides (isAppActive && !isFullScreenCallVisible)
                ) {
                    // Animated water-light liquid glass backdrop (Zero-cost Pure White in Light Mode)
                    LiquidAmbientBackdrop()

                    // Ultra-smooth Water Liquid Glass transition between Main Tabs and Chat Thread
                    AnimatedContent(
                targetState = activeThreadPhone,
                transitionSpec = {
                    val enteringChat = targetState != null
                    (slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 340f),
                        initialOffsetX = { if (enteringChat) it / 5 else -it / 6 }
                    ) + fadeIn(tween(240, easing = FastOutSlowInEasing)) + scaleIn(
                        initialScale = 0.965f,
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 340f)
                    )) togetherWith (slideOutHorizontally(
                        animationSpec = tween(190, easing = FastOutSlowInEasing),
                        targetOffsetX = { if (enteringChat) -it / 8 else it / 6 }
                    ) + fadeOut(tween(180, easing = FastOutSlowInEasing)))
                },
                label = "liquid_chat_host_transition"
            ) { threadPhone ->
                if (threadPhone != null) {
                    val chatContact = viewModel.findContactByPhone(threadPhone)
                    ChatThreadScreen(
                        phoneNumber = threadPhone,
                        contact = chatContact,
                        messages = activeThreadMessages,
                        onBack = viewModel::closeMessageThread,
                        onCall = { isVideo ->
                            placeAppOrCarrierCall(threadPhone, chatContact, isVideo)
                        },
                        onSendMessage = viewModel::sendMessage,
                        onToggleReaction = viewModel::toggleMessageReaction,
                        onDeleteMessage = viewModel::deleteMessage,
                        onMarkRead = viewModel::markActiveThreadRead
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                // Ultra-smooth directional liquid water-glass slide + spring bloom transition
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        val enterSlide = slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = 0.84f,
                                stiffness = 340f
                            ),
                            initialOffsetX = { fullWidth ->
                                if (forward) fullWidth / 9 else -fullWidth / 9
                            }
                        )
                        val exitSlide = slideOutHorizontally(
                            animationSpec = tween(190, easing = FastOutSlowInEasing),
                            targetOffsetX = { fullWidth ->
                                if (forward) -fullWidth / 12 else fullWidth / 12
                            }
                        )
                        (enterSlide +
                            fadeIn(tween(230, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.975f,
                                animationSpec = spring(
                                    dampingRatio = 0.82f,
                                    stiffness = 340f
                                )
                            )) togetherWith
                            (exitSlide + fadeOut(tween(170, easing = FastOutSlowInEasing)))
                    },
                    label = "liquid_tab_transition"
                ) { tab ->
                    when (tab) {
                        DockTab.RECENTS -> RecentsScreen(
                            calls = callLogs,
                            contacts = contacts,
                            blockedNumbers = blockedNumbers,
                            callWallpaper = themeSettings.callWallpaper,
                            fullScreenIncomingCall = themeSettings.fullScreenIncomingCall,
                            isDefaultPhoneApp = isDefaultPhoneApp,
                            onRequestDefaultPhoneApp = requestDefaultPhoneApp,
                            onSelectCallWallpaper = viewModel::selectCallWallpaper,
                            onToggleFullScreenIncomingCall = viewModel::setFullScreenIncomingCall,
                            onCall = placeAppOrCarrierCall,
                            onInspectCall = viewModel::inspectRecentCall,
                            onAddContactFromCall = { phone, existingContact ->
                                if (existingContact != null) {
                                    viewModel.openEditContact(existingContact)
                                } else {
                                    viewModel.openAddContact(phone)
                                }
                            },
                            onBlockCallNumber = { phone, label ->
                                viewModel.blockNumber(phone, label, "Spam Call")
                            },
                            onUnblockCallNumber = viewModel::unblockCallNumber,
                            onShowNotice = viewModel::notifyBanner,
                            onDeleteCall = viewModel::deleteCallLog,
                            onClearAll = viewModel::clearAllCalls,
                            onOpenSpamShield = viewModel::openSpamShield,
                            onSimulateIncomingCall = viewModel::simulateIncomingCall,
                            onOpenThemes = viewModel::openThemeStudio,
                            onMarkMissedRead = viewModel::markMissedCallsRead,
                            bottomContentPadding = dockReservedHeight
                        )

                        DockTab.CONTACTS -> ContactsScreen(
                            contacts = contacts,
                            favorites = favorites,
                            onSelectContact = viewModel::openContactDetail,
                            onQuickCall = { c -> placeAppOrCarrierCall(c.phoneNumber, c, false) },
                            onQuickMessage = { c -> viewModel.openMessageThread(c.phoneNumber, c) },
                            onAddContact = { viewModel.openAddContact() },
                            onOpenThemes = viewModel::openThemeStudio,
                            bottomContentPadding = dockReservedHeight
                        )

                        DockTab.KEYPAD -> KeypadScreen(
                            dialedNumber = dialedNumber,
                            contacts = contacts,
                            keypadTonesEnabled = themeSettings.keypadTonesEnabled,
                            onDigitPress = viewModel::appendDigit,
                            onBackspace = viewModel::backspaceDigit,
                            onClearAll = viewModel::clearDialedNumber,
                            onPlaceCall = { phone, contact ->
                                placeAppOrCarrierCall(phone, contact, false)
                            },
                            onPlaceFaceTime = { phone, contact ->
                                viewModel.startCall(phone, contact, isVideo = true)
                            },
                            onAddNumber = { phone -> viewModel.openAddContact(phone) },
                            onSimulateIncomingCall = viewModel::simulateIncomingCall,
                            onOpenSpamShield = viewModel::openSpamShield,
                            onOpenThemes = viewModel::openThemeStudio,
                            bottomContentPadding = dockReservedHeight
                        )
                    }
                }

                    // Floating Water Liquid Glass Dock: ONLY Recents & Contacts in pill + detached Dialpad orb
                    LiquidGlassDock(
                        selectedTab = selectedTab,
                        onSelectTab = viewModel::selectTab,
                        missedCallsBadge = missedBadge,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                }
            }
                }

            // Floating Water Liquid Glass Status Banner (Spring Bloom)
            AnimatedVisibility(
                visible = bannerNotice != null,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
                    initialOffsetY = { -it }
                ) + scaleIn(
                    initialScale = 0.90f,
                    animationSpec = spring(dampingRatio = 0.74f, stiffness = 360f)
                ) + fadeIn(tween(220)),
                exit = slideOutVertically(
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                    targetOffsetY = { -it }
                ) + scaleOut(targetScale = 0.92f, animationSpec = tween(180)) + fadeOut(tween(180)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                bannerNotice?.let { msg ->
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        elevated = true
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = LiquidIcons.SpamShield,
                                contentDescription = null,
                                tint = liquid.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelLarge,
                                color = liquid.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Full-Screen Active Call Overlay (Water Liquid Glass Spring Bloom)
            AnimatedVisibility(
                visible = activeCall != null,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 320f),
                    initialOffsetY = { it / 4 }
                ) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 320f)
                ) + fadeIn(tween(240, easing = FastOutSlowInEasing)),
                exit = slideOutVertically(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    targetOffsetY = { it / 4 }
                ) + scaleOut(targetScale = 0.95f, animationSpec = tween(200)) + fadeOut(tween(200))
            ) {
                activeCall?.let { session ->
                    ActiveCallOverlay(
                        session = session,
                        callWallpaper = themeSettings.callWallpaper,
                        onToggleMute = viewModel::toggleCallMute,
                        onToggleSpeaker = viewModel::toggleCallSpeaker,
                        onToggleHold = viewModel::toggleCallHold,
                        onToggleFaceTime = viewModel::toggleCallFaceTime,
                        onRecordingStateChanged = viewModel::setCallRecordingState,
                        onRecordingSaved = viewModel::saveCallRecording,
                        onEndCall = viewModel::endActiveCall
                    )
                }
            }

            // Full-Screen Water Liquid Glass Incoming Call Overlay (or Compact Banner when toggled off)
            AnimatedVisibility(
                visible = incomingCall != null,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.76f, stiffness = 320f),
                    initialOffsetY = { -it / 5 }
                ) + scaleIn(
                    initialScale = 0.95f,
                    animationSpec = spring(dampingRatio = 0.76f, stiffness = 320f)
                ) + fadeIn(tween(260, easing = FastOutSlowInEasing)),
                exit = scaleOut(
                    targetScale = 0.95f,
                    animationSpec = tween(200, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(200))
            ) {
                incomingCall?.let { incoming ->
                    IncomingCallOverlay(
                        session = incoming,
                        callWallpaper = themeSettings.callWallpaper,
                        isFullScreen = themeSettings.fullScreenIncomingCall,
                        onExpandToFullScreen = { viewModel.setFullScreenIncomingCall(true) },
                        onAcceptAudio = { viewModel.acceptIncomingCall(asFaceTime = false) },
                        onAcceptFaceTime = { viewModel.acceptIncomingCall(asFaceTime = true) },
                        onDecline = viewModel::declineIncomingCall,
                        onQuickReplyDecline = viewModel::quickReplyDeclineIncoming,
                        onBlockSpam = viewModel::blockIncomingSpam,
                        onSaveIdentifiedContact = viewModel::saveIncomingAsContact
                    )
                }
            }

            // Contact Detail Bottom Sheet
            selectedContact?.let { contact ->
                val isBlocked = blockedNormalizedSet.contains(
                    LiquidCallRepository.normalizePhone(contact.phoneNumber)
                )
                ContactDetailSheet(
                    contact = contact,
                    isBlocked = isBlocked,
                    onDismiss = viewModel::dismissContactDetail,
                    onCall = { isVideo ->
                        viewModel.dismissContactDetail()
                        placeAppOrCarrierCall(contact.phoneNumber, contact, isVideo)
                    },
                    onMessage = {
                        viewModel.openMessageThread(contact.phoneNumber, contact)
                    },
                    onToggleFavorite = { viewModel.toggleFavorite(contact) },
                    onToggleBlock = { viewModel.toggleBlockContact(contact) },
                    onEdit = { viewModel.openEditContact(contact) },
                    onDelete = { viewModel.deleteContact(contact) }
                )
            }

            // Contact Add / Edit Sheet
            editorSheet?.let { sheet ->
                ContactEditorSheet(
                    existingContact = sheet.editingContact,
                    prefillPhone = sheet.prefillPhone,
                    onDismiss = viewModel::dismissEditor,
                    onSave = viewModel::saveContact
                )
            }

            // Caller ID & Spam Call Shield Sheet
            if (showSpamShield) {
                SpamShieldSheet(
                    contacts = contacts,
                    blockedNumbers = blockedNumbers,
                    autoBlockSpam = themeSettings.autoBlockSpam,
                    onToggleAutoBlock = viewModel::setAutoBlockSpam,
                    onBlockNumber = viewModel::blockNumber,
                    onUnblockNumber = viewModel::unblockNumber,
                    onPreviewIncomingCallerId = viewModel::previewIncomingCallerId,
                    onTestSpamIncoming = viewModel::triggerSpamTestIncoming,
                    onDismiss = viewModel::dismissSpamShield
                )
            }

            // Liquid Glass Theme Studio Sheet
            if (showThemeStudio) {
                ThemeStudioSheet(
                    settings = themeSettings,
                    onSelectPalette = viewModel::selectPalette,
                    onSelectDarkMode = viewModel::selectDarkMode,
                    onSelectCallWallpaper = viewModel::selectCallWallpaper,
                    onFrostDepthChange = viewModel::setFrostDepth,
                    onKeypadTonesToggle = viewModel::setKeypadTones,
                    onDismiss = viewModel::dismissThemeStudio
                )
            }
            }
        }
    }
}
