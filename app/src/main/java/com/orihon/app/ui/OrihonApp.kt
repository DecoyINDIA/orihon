package com.orihon.app.ui

import com.orihon.app.R

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.*
import com.orihon.app.sharing.ShareCards
import com.orihon.core.ClockLayout
import com.orihon.core.FoldLabel
import com.orihon.core.PageStatus
import kotlinx.coroutines.*
import java.time.ZonedDateTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrihonApp(repository: OrihonRepository) {
    val uiResources = LocalContext.current.resources
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val settings by repository.settings.collectAsStateWithLifecycle()
    val revision by repository.revision.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val activeTab = tab.coerceIn(0, 2)
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    var artworkPreview by remember { mutableStateOf<WallpaperScene?>(null) }
    var showApply by rememberSaveable { mutableStateOf(false) }
    var liveBeforePicker by rememberSaveable { mutableStateOf(false) }
    var liveInstalled by remember { mutableStateOf(repository.isOurLiveWallpaper()) }
    var setupStarted by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var reminderRevision by remember { mutableIntStateOf(0) }
    val pages = rememberSaveableStateHolder()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val reminders = remember { ReminderScheduler(context) }
    val wallpaperRatio = wallpaperAspect()
    val date = now.toLocalDate()
    val readyToApply = remember(settings, revision, date) {
        repository.pageStatus(date) == PageStatus.READY && repository.todayContent(date)?.artAvailable == true
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        liveInstalled = repository.isOurLiveWallpaper()
    }

    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                now = ZonedDateTime.now()
                delay((60_000L - System.currentTimeMillis() % 60_000L).coerceAtLeast(100))
            }
        }
    }
    LaunchedEffect(activeTab, settings.onboarded, settings.rotation,
        settings.hemisphere, now.toLocalDate()) {
        if (activeTab == 0 && settings.onboarded) repository.recordOpened(now.toLocalDate())
    }
    fun message(text: String) { scope.launch { snackbar.showSnackbar(text) } }
    fun share(kind: Int) {
        if (busy) return
        val date = now.toLocalDate()
        scope.launch {
            busy = true
            runCatching {
                withContext(Dispatchers.IO) {
                    val cards = ShareCards(context)
                    when (kind) {
                        1 -> cards.weekly(repository, date)
                        2 -> cards.year(repository, repository.displayYear(date))
                        else -> cards.fold(repository, requireNotNull(repository.todayContent(date)), date)
                    }
                }
            }.onSuccess { context.startActivity(Intent.createChooser(it, uiResources.getString(R.string.ui_share_a_page_5a5319))) }
                .onFailure { snackbar.showSnackbar(uiResources.getString(R.string.ui_couldn_t_prepare_this_page_to_share_36093d)) }
            busy = false
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val installed = repository.isOurLiveWallpaper()
        val applied = result.resultCode == Activity.RESULT_OK || (!liveBeforePicker && installed)
        liveInstalled = installed
        if (applied) {
            if (repository.confirmPending(requireLiveWallpaper = false)) {
                message(uiResources.getString(R.string.ui_orihon_is_your_live_wallpaper_5ed06f))
            } else {
                repository.cancelPending()
                message(uiResources.getString(R.string.ui_wallpaper_page_save_failed))
            }
        } else repository.cancelPending()
    }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val old = reminders.settings()
        reminders.configure(granted, old.hour, old.minute)
        reminderRevision++
        if (!granted) message(uiResources.getString(R.string.ui_reminders_are_off_you_can_enable_them_b9cdc9))
    }
    fun liveWallpaper() {
        if (!WallpaperActions.capabilities(context).canSetWallpaper) return
        liveBeforePicker = repository.isOurLiveWallpaper()
        if (!repository.stagePage(forPicker = true)) {
            message(uiResources.getString(R.string.ui_a_new_page_is_waiting_in_an_d2e714))
            return
        }
        runCatching { picker.launch(WallpaperActions.livePickerIntent(context)) }
            .onFailure { repository.cancelPending(); message(uiResources.getString(R.string.ui_couldn_t_open_wallpaper_settings_on_this_173df4)) }
    }
    fun staticWallpaper(target: StaticTarget) {
        scope.launch {
            busy = true
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    check(repository.stagePage(forStatic = true)) { "Missing art" }
                    val scene = repository.pendingScene(now).copy(clock = settings.clock.copy(layout = ClockLayout.NONE,
                        label = if (target == StaticTarget.LOCK) FoldLabel.SHOW else FoldLabel.HIDE))
                    check(scene.subjectAssetPath != null) { "Missing art" }
                    WallpaperRenderer(context).use { renderer ->
                        val bitmap = renderer.renderBitmap(1440, (1440 / wallpaperRatio).roundToInt(), scene, now,
                            if (target == StaticTarget.HOME) WallpaperSurface.HOME else WallpaperSurface.LOCK_PAPER)
                        try { WallpaperActions.setStatic(context, bitmap, target).getOrThrow() } finally { bitmap.recycle() }
                    }
                    repository.completeStaticPage(preserveLivePage = target == StaticTarget.LOCK)
                }
            }
            if (result.getOrNull() != true) repository.cancelPending()
            liveInstalled = repository.isOurLiveWallpaper()
            busy = false
            showApply = false
            snackbar.showSnackbar(uiResources.getString(when (result.getOrNull()) {
                true -> R.string.ui_today_s_paper_is_set_ca463b
                false -> R.string.ui_wallpaper_page_save_failed
                null -> R.string.ui_couldn_t_set_the_wallpaper_your_phone_f84fc9
            }))
        }
    }

    val darkTheme = repository.dark()
    SideEffect {
        (context as? Activity)?.let { activity ->
            WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    OrihonTheme() {
        val preview = artworkPreview
        if (preview != null) {
            ArtworkPreview(preview, now, onClose = { artworkPreview = null },
                onCustomize = { artworkPreview = null; tab = 2 })
        } else if (!settings.onboarded && !setupStarted) {
            Box(Modifier.fillMaxSize().paper(Kozo, PaperLevel.STOCK))
            Welcome(repository, now, onStart = { setupStarted = true }, onSkip = { repository.completeOnboarding() })
        } else if (!settings.onboarded) {
            Onboarding(repository, now, onBack = { setupStarted = false }, onFinish = { repository.completeOnboarding() },
                onSet = { if (repository.completeOnboarding()) liveWallpaper() })
        } else {
            BackHandler(enabled = activeTab != 0 && !showApply) { tab = 0 }
            Scaffold(containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(snackbar, Modifier.padding(12.dp)) { data ->
                        Text(data.visuals.message, Modifier.paper(Leaf, PaperLevel.STACK, folded = true).padding(16.dp),
                            color = Ink, style = MaterialTheme.typography.bodyMedium)
                    }
                },
                bottomBar = {
                    Column(Modifier.fillMaxWidth().paper(Kozo, PaperLevel.STOCK, grain = false)
                        .navigationBarsPadding()) {
                        HorizontalDivider(color = Ink.copy(alpha = .2f))
                        BottomTabs(activeTab, onSelect = { tab = it })
                    }
                }) { padding ->
                Box(Modifier.padding(padding).fillMaxSize().paper(Kozo, PaperLevel.STOCK)) {
                    when (activeTab) {
                        0 -> pages.SaveableStateProvider(0) {
                            TodayScreen(repository, now, busy, canInstall = readyToApply && !liveInstalled,
                                onSet = { showApply = true }, onShare = { share(0) }, onPreview = { artworkPreview = it })
                        }
                        1 -> pages.SaveableStateProvider(1) {
                            YearBookScreen(repository, now, onWeekly = { share(1) }, onYear = { share(2) })
                        }
                        2 -> pages.SaveableStateProvider(2) {
                            SettingsScreen(repository, now, reminders, reminderRevision,
                                onReminder = { enabled ->
                                    if (enabled && Build.VERSION.SDK_INT >= 33 && !reminders.notificationsAllowed()) {
                                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val r = reminders.settings()
                                        reminders.configure(enabled, r.hour, r.minute)
                                        reminderRevision++
                                        if (enabled && !reminders.notificationsAllowed()) {
                                            message(uiResources.getString(R.string.ui_allow_orihon_notifications_in_your_phone_s_535881))
                                        }
                                    }
                                }, onTimeChanged = { reminderRevision++ },
                                onWallpaper = if (readyToApply) ({ if (!busy) showApply = true }) else null,
                                liveInstalled = liveInstalled)
                        }
                    }
                }
            }
        }
        if (showApply) PaperSheet(onDismissRequest = { if (!busy) showApply = false }) {
            val capabilities = WallpaperActions.capabilities(context)
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(uiResources.getString(R.string.ui_set_as_wallpaper_299fde), style = MaterialTheme.typography.headlineMedium)
                if (capabilities.canSetWallpaper) Text(uiResources.getString(R.string.ui_live_wallpaper_destinations))
                else Text(capabilities.explanation)
                PaperAction(onClick = { showApply = false; liveWallpaper() }, enabled = !busy && capabilities.canSetWallpaper,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(uiResources.getString(R.string.ui_live_wallpaper)) }
                PaperAction(onClick = { staticWallpaper(StaticTarget.LOCK) }, style = PaperActionStyle.LEAF, enabled = !busy && capabilities.canSetWallpaper, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(uiResources.getString(R.string.ui_lock_screen_paper_only_66b56c)) }
                PaperAction(onClick = { staticWallpaper(StaticTarget.BOTH) }, style = PaperActionStyle.LINK, enabled = !busy && capabilities.canSetWallpaper, modifier = Modifier.fillMaxWidth()) { Text(uiResources.getString(R.string.ui_paper_only_on_both_screens_0fcc4d)) }
                if (busy) Text(uiResources.getString(R.string.ui_preparing_your_page_4339de), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun BottomTabs(selectedTab: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf(
        R.string.ui_today_2b065c to R.drawable.nav_today,
        R.string.ui_year_book_806c08 to R.drawable.nav_year_book,
        R.string.ui_settings_74a883 to R.drawable.nav_settings,
    )
    val resources = LocalContext.current.resources
    val ink = MaterialTheme.colorScheme.onSurface
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup()) {
        tabs.forEachIndexed { index, (label, icon) ->
            val selected = selectedTab == index
            val title = resources.getString(label)
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 58.dp)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.Top),
            ) {
                val indicator = if (selected) Modifier.background(Washi).border(1.dp, Ink) else Modifier
                Box(Modifier.size(44.dp, 28.dp).then(indicator),
                    contentAlignment = Alignment.Center) {
                    PaperIcon(icon, tint = Color.Unspecified)
                }
                Text(
                    title,
                    modifier = Modifier.fillMaxWidth(),
                    color = if (selected) ink else MutedInk,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
