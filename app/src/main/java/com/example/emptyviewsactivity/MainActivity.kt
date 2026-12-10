package com.example.emptyviewsactivity

import android.app.NotificationManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.emptyviewsactivity.ui.theme.EmptyViewsActivityTheme

class MainActivity : ComponentActivity() {
    private val preferences by lazy { sleepSettings() }
    private val adminComponent by lazy { ComponentName(this, SleepDeviceAdminReceiver::class.java) }
    private var notificationAccess by mutableStateOf(false)
    private var adminActive by mutableStateOf(false)
    private var sourceApps by mutableStateOf(emptyList<Pair<String, String>>())
    private var savedSource by mutableStateOf("")
    private var savedKeyword by mutableStateOf("")
    private var savedActions by mutableStateOf(emptyList<String>())
    private var logEntries by mutableStateOf(emptyList<String>())
    private val onSettingsChanged = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == SLEEP_LOG) refreshLog()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedSource = preferences.getString(SOURCE_PACKAGE, DEFAULT_SOURCE_PACKAGE).orEmpty()
        savedKeyword = preferences.getString(KEYWORD, "").orEmpty()
        savedActions = readSleepActions(preferences.getString(ACTION_ORDER, null)).map { it.key }
        enableEdgeToEdge()
        setContent {
            var source by rememberSaveable { mutableStateOf(savedSource) }
            var keyword by rememberSaveable { mutableStateOf(savedKeyword) }
            var selectedActions by rememberSaveable { mutableStateOf(ArrayList(savedActions)) }
            var showSettings by rememberSaveable { mutableStateOf(false) }
            var showLaunch by rememberSaveable { mutableStateOf(true) }

            EmptyViewsActivityTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = showSettings,
                        transitionSpec = {
                            if (targetState) {
                                (slideInHorizontally { it / 4 } + fadeIn())
                                    .togetherWith(slideOutHorizontally { -it / 4 } + fadeOut())
                            } else {
                                (slideInHorizontally { -it / 4 } + fadeIn())
                                    .togetherWith(slideOutHorizontally { it / 4 } + fadeOut())
                            }
                        },
                        label = "MainScreenTransition",
                    ) { isSettings ->
                        if (isSettings) {
                            SettingsAndLogsScreen(
                                notificationAccess = notificationAccess,
                                adminActive = adminActive,
                                logEntries = logEntries,
                                onBack = { showSettings = false },
                                onOpenNotificationSettings = {
                                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                                },
                                onOpenAdminSettings = {
                                    val intent = if (adminActive) {
                                        Intent(Settings.ACTION_SECURITY_SETTINGS)
                                    } else {
                                        Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                                            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                                    }
                                    startActivity(intent)
                                },
                                onTestLock = {
                                    if (!lockScreen()) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            R.string.lock_failed,
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                },
                                onClearLogs = {
                                    preferences.edit()
                                        .remove(SLEEP_LOG)
                                        .remove(LAST_MATCH_TIME)
                                        .remove(LAST_LOCK_REQUESTED)
                                        .apply()
                                    refreshLog()
                                },
                            )
                        } else {
                            RuleHomeScreen(
                                source = source,
                                savedSource = savedSource,
                                keyword = keyword,
                                savedKeyword = savedKeyword,
                                selectedActions = selectedActions,
                                savedActions = savedActions,
                                sourceApps = sourceApps,
                                notificationAccess = notificationAccess,
                                adminActive = adminActive,
                                onSourceChange = { source = it },
                                onKeywordChange = { keyword = it },
                                onActionsChange = { selectedActions = ArrayList(it) },
                                onSaveRule = {
                                    savedSource = source
                                    savedKeyword = keyword.trim()
                                    keyword = savedKeyword
                                    savedActions = selectedActions.toList()
                                    preferences.edit()
                                        .putString(SOURCE_PACKAGE, savedSource)
                                        .putString(KEYWORD, savedKeyword)
                                        .putString(ACTION_ORDER, selectedActions.joinToString(","))
                                        .apply()
                                    Toast.makeText(
                                        this@MainActivity,
                                        R.string.rule_saved_toast,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                },
                                onOpenSettings = { showSettings = true },
                            )
                        }
                    }
                    if (showLaunch) {
                        LaunchScreen(onFinished = { showLaunch = false })
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        preferences.registerOnSharedPreferenceChangeListener(onSettingsChanged)
        refreshLog()
    }

    override fun onResume() {
        super.onResume()
        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        sourceApps = packageManager.queryIntentActivities(launchIntent, 0)
            .distinctBy { it.activityInfo.packageName }
            .map { app ->
                val info = app.activityInfo.applicationInfo
                info.packageName to info.loadLabel(packageManager).toString()
            }
            .sortedBy { it.second }
        val listener = ComponentName(this, SleepNotificationListener::class.java)
        notificationAccess = getSystemService(NotificationManager::class.java)
            ?.isNotificationListenerAccessGranted(listener) == true
        adminActive = getSystemService(DevicePolicyManager::class.java)
            ?.isAdminActive(adminComponent) == true
    }

    override fun onStop() {
        preferences.unregisterOnSharedPreferenceChangeListener(onSettingsChanged)
        super.onStop()
    }

    private fun refreshLog() {
        logEntries = sleepLogEntries()
    }
}
