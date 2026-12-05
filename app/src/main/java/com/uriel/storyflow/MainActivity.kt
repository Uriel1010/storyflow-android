package com.uriel.storyflow

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Build
import androidx.lifecycle.ViewModelProvider
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val editor get() = ViewModelProvider(this)[EditorViewModel::class.java]
    private fun acceptSharedVideo(shared: Intent?) {
        if (shared?.action != Intent.ACTION_SEND) return
        val mime = shared.type
        if (mime?.startsWith("video/") != true && mime != "application/octet-stream" && mime != "application/mp4") return
        val uri = if (Build.VERSION.SDK_INT >= 33) shared.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            else @Suppress("DEPRECATION") (shared.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
        val input = uri ?: shared.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri ?: shared.data ?: return
        editor.select(input)
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        acceptSharedVideo(intent)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null || editor.state.value.input == null) acceptSharedVideo(intent)
        setContent {
            val vm: EditorViewModel = viewModel()
            val state by vm.state.collectAsStateWithLifecycle()
            DisposableEffect(state.exporting) {
                if (state.exporting) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            }
            StoryFlowTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    val context = LocalContext.current
                    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                        uri?.let {
                            runCatching { context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                            vm.select(it)
                        }
                    }
                    val snackbar = remember { SnackbarHostState() }
                    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it, "Dismiss", duration = SnackbarDuration.Long); vm.dismiss() } }
                    Scaffold(modifier = Modifier.imePadding(), snackbarHost = { SnackbarHost(snackbar) }) { padding ->
                        Surface(Modifier.fillMaxSize().padding(padding)) {
                            if (state.input == null) WelcomeScreen(state.loading) { picker.launch(arrayOf("video/*")) }
                            else key(state.inputRevision) { EditorScreen(state, { picker.launch(arrayOf("video/*")) }, vm::cutSettings, { vm.export() }, { vm.export(it) }, vm::cancel, vm::close, { shareClips(context, it) }) }
                        }
                    }
                }
            }
        }
    }
}

fun formatTime(ms: Long): String = String.format(Locale.ROOT, "%02d:%02d", ms / 60000, ms / 1000 % 60)
fun preciseTime(ms: Long): String = String.format(Locale.ROOT, "%02d:%02d.%03d", ms / 60000, ms / 1000 % 60, ms % 1000)
private fun shareClips(context: android.content.Context, uris: List<Uri>) {
    if (uris.isEmpty()) return
    val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = "video/mp4"
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        clipData = ClipData.newUri(context.contentResolver, "StoryFlow clips", uris.first()).also { data -> uris.drop(1).forEach { data.addItem(ClipData.Item(it)) } }
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share clips"))
}
