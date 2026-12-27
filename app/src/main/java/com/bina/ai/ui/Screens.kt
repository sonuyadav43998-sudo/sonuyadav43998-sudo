package com.bina.ai.ui

import android.Manifest
import android.app.Activity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.bina.ai.Languages
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bina.ai.ChatViewModel
import com.bina.ai.data.ChatMessage
import com.bina.ai.voice.VoiceManager
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BinaApp(vm: ChatViewModel = viewModel()) {
    val view = LocalView.current
    SideEffect {
        val w = (view.context as? Activity)?.window
        if (w != null) {
            WindowCompat.getInsetsController(w, view).isAppearanceLightStatusBars = !vm.dark.value
        }
    }
    BinaTheme(vm.dark.value) {
        var splash by remember { mutableStateOf(true) }
        LaunchedEffect(Unit) {
            delay(1800)
            splash = false
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            if (splash) SplashScreen() else MainShell(vm)
        }
    }
}

@Composable
fun SplashScreen() {
    val t = rememberInfiniteTransition(label = "splash")
    val s by t.animateFloat(
        initialValue = 0.9f, targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse"
    )
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF070B1A), Color(0xFF1A1050)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(110.dp).scale(s).clip(CircleShape).background(
                    Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF9C6BFF)))
                ),
                contentAlignment = Alignment.Center
            ) {
                Text("B", fontSize = 56.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
            Spacer(Modifier.height(24.dp))
            Text("BINA AI", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text("Your Smart AI Companion", fontSize = 15.sp, color = Color(0xFF9FB4FF))
        }
    }
}

@Composable
fun MainShell(vm: ChatViewModel) {
    val ctx = LocalContext.current
    val voice = remember { VoiceManager(ctx) { text -> vm.send(text, fromVoice = true) } }
    DisposableEffect(Unit) {
        vm.onReply = { reply -> voice.speak(reply, vm.lang.value) }
        onDispose {
            vm.onReply = null
            voice.destroy()
        }
    }

    var tab by remember { mutableIntStateOf(0) }
    val titles = listOf("💬 चैट", "🕘 हिस्ट्री", "⚙️ सेटिंग्स")

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(
                    Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF9C6BFF)))
                ),
                contentAlignment = Alignment.Center
            ) { Text("B", color = Color.White, fontWeight = FontWeight.Black) }
            Spacer(Modifier.size(10.dp))
            Column {
                Text("BINA AI", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "Your Smart AI Companion", fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.background) {
            titles.forEachIndexed { i, title ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title, fontSize = 13.sp) })
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (tab) {
                0 -> ChatScreen(vm, voice)
                1 -> HistoryScreen(vm)
                else -> SettingsScreen(vm)
            }
        }
    }
}

@Composable
fun ChatScreen(vm: ChatViewModel, voice: VoiceManager) {
    val ctx = LocalContext.current
    val messages by vm.messages.collectAsState()
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) voice.start(vm.voiceTag()) else voice.error = "माइक की अनुमति नहीं मिली।"
    }
    fun onMic() {
        if (voice.listening) {
            voice.stopListening()
            return
        }
        val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) voice.start(vm.voiceTag()) else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(messages.size, vm.loading) {
        val n = messages.size + if (vm.loading) 1 else 0
        if (n > 0) listState.animateScrollToItem(n - 1)
    }

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(Modifier.padding(vertical = 24.dp)) {
                        Text("नमस्ते! मैं BINA AI हूँ 👋", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "मुझसे कुछ भी पूछिए, या बोलिए:\n" +
                                "• \"व्हाट्सएप खोलो\"\n• \"सुबह 6:30 का अलार्म लगाओ\"\n" +
                                "• \"बैटरी कितनी है\"\n• \"search python tutorial\"\n" +
                                "• \"YouTube के लिए स्क्रिप्ट लिखो\"",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(messages, key = { it.id }) { Bubble(it) }
            if (vm.loading) {
                item {
                    Text(
                        "BINA AI सोच रहा है…",
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }

        if (voice.listening) {
            Text(
                "🎤 सुन रहा हूँ… " + voice.heard,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        voice.error?.let {
            Text(it, color = Color(0xFFFF6B6B), fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
        }

        Row(
            Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("संदेश लिखें…") },
                maxLines = 4,
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(Modifier.size(8.dp))
            MicButton(listening = voice.listening, onClick = ::onMic)
            Spacer(Modifier.size(6.dp))
            Button(
                onClick = {
                    vm.send(input)
                    input = ""
                },
                enabled = input.isNotBlank() && !vm.loading,
                shape = CircleShape
            ) { Text("➤") }
        }
    }
}

@Composable
fun MicButton(listening: Boolean, onClick: () -> Unit) {
    val t = rememberInfiniteTransition(label = "mic")
    val pulse by t.animateFloat(
        initialValue = 1f, targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "pulse"
    )
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (listening) Color(0xFFFF4D6D) else MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(46.dp).scale(if (listening) pulse else 1f)
    ) {
        Box(contentAlignment = Alignment.Center) { Text("🎤", fontSize = 20.sp) }
    }
}

@Composable
fun Bubble(m: ChatMessage) {
    val mine = m.role == "user"
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (mine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (mine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(m.text, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
        }
    }
}

@Composable
fun HistoryScreen(vm: ChatViewModel) {
    val messages by vm.messages.collectAsState()
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        OutlinedButton(onClick = { vm.clearHistory() }, enabled = messages.isNotEmpty()) {
            Text("🗑️ पूरी हिस्ट्री मिटाएँ")
        }
        Spacer(Modifier.height(8.dp))
        if (messages.isEmpty()) {
            Text("अभी कोई बातचीत नहीं है।", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(messages.reversed(), key = { it.id }) { m ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            (if (m.role == "user") "आप" else "BINA AI") + " • " + fmt.format(Date(m.time)),
                            fontSize = 11.sp, color = MaterialTheme.colorScheme.primary
                        )
                        Text(m.text, maxLines = 4)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(vm: ChatViewModel) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("AI सेटिंग्स", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        OutlinedTextField(
            value = vm.apiKey.value, onValueChange = vm.apiKey::set,
            label = { Text("Anthropic API key") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.model.value, onValueChange = vm.model::set,
            label = { Text("Model") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )

        Text("पर्सनलाइज़ेशन और मेमोरी", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        SwitchRow("मेरी जानकारी AI को याद रखने दें", vm.memoryOn.value, vm.memoryOn::set)
        OutlinedTextField(
            value = vm.userName.value, onValueChange = vm.userName::set,
            label = { Text("आपका नाम") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.about.value, onValueChange = vm.about::set,
            label = { Text("आपके बारे में (पसंद, काम, आदि)") }, minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        Text("भाषा (AI के जवाब और वॉइस)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        LanguagePicker(vm)
        OutlinedTextField(
            value = vm.customLang.value, onValueChange = vm.customLang::set,
            label = { Text("कोई और भाषा लिखें, जैसे Bhojpuri (खाली = ऊपर वाली)") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )

        Text("वॉइस", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        SwitchRow("हर जवाब आवाज़ में सुनाएँ", vm.voiceReply.value, vm.voiceReply::set)

        Text("थीम", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        SwitchRow("डार्क थीम", vm.dark.value, vm.dark::set)

        Text("प्राइवेसी", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(
            "API key इस फ़ोन में encrypted रखी जाती है। चैट हिस्ट्री सिर्फ़ आपके फ़ोन में रहती है; " +
                "AI से जवाब के लिए आपके संदेश आपकी API key के ज़रिए Anthropic को भेजे जाते हैं।",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(onClick = { vm.clearHistory() }) { Text("🗑️ चैट हिस्ट्री मिटाएँ") }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun LanguagePicker(vm: ChatViewModel) {
    var open by remember { mutableStateOf(false) }
    val current = Languages.byTag(vm.lang.value)
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
            Text("🌐 " + (current?.label ?: vm.lang.value))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Languages.all.forEach { l ->
                DropdownMenuItem(
                    text = { Text(l.label) },
                    onClick = {
                        vm.lang.set(l.tag)
                        open = false
                    }
                )
            }
        }
    }
}
