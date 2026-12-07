package com.viralcut.ai

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView

private val Ink = Color(0xFF090B14)
private val Panel = Color(0xFF151A2B)
private val Violet = Color(0xFF8B5CF6)
private val Cyan = Color(0xFF22D3EE)
private val Muted = Color(0xFF9CA3B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ViralCutApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViralCutApp() {
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var captionMode by remember { mutableStateOf("Auto multicolour") }
    var captionText by remember { mutableStateOf("Your captions appear here") }
    var status by remember { mutableStateOf("Import a video to begin editing") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            videoUri = uri
            status = "Video loaded. Preview is ready."
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Violet,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Ink) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(44.dp).background(
                            Brush.linearGradient(listOf(Violet, Cyan)),
                            RoundedCornerShape(14.dp)
                        ), contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Movie, null, tint = Color.White) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("VIRALCUT", fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Text("AI VIDEO STUDIO", color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp)
                    }
                    Surface(color = Color(0xFF25213D), shape = RoundedCornerShape(30.dp)) {
                        Text("BETA", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Color(0xFFC4B5FD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Box(
                    Modifier.fillMaxWidth().background(
                        Brush.linearGradient(listOf(Color(0xFF28204B), Color(0xFF123442))),
                        RoundedCornerShape(24.dp)
                    ).padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("Turn long videos into", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("scroll-stopping clips.", color = Cyan, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Import • Edit • Create", color = Color(0xFFD1D5E5), fontSize = 13.sp)
                        Button(
                            onClick = { picker.launch(arrayOf("video/*")) },
                            colors = ButtonDefaults.buttonColors(containerColor = Violet),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.VideoLibrary, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Import video")
                        }
                    }
                }

                SectionTitle("VIDEO PREVIEW", "9:16 VERTICAL")
                Box(
                    Modifier.fillMaxWidth().height(300.dp)
                        .background(Color(0xFF05060B), RoundedCornerShape(22.dp))
                        .border(1.dp, Color(0xFF30364D), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (videoUri != null) {
                        key(videoUri) {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            val player = remember(videoUri) {
                                ExoPlayer.Builder(context).build().apply {
                                    setMediaItem(MediaItem.fromUri(videoUri!!))
                                    prepare()
                                }
                            }
                            DisposableEffect(player) { onDispose { player.release() } }
                            AndroidView(
                                factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
                                modifier = Modifier.fillMaxHeight().aspectRatio(9f / 16f)
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.SmartDisplay, null, tint = Muted, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Your video preview", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Import a video to see it here", color = Muted, fontSize = 12.sp)
                        }
                    }
                }

                Text(status, color = Muted, fontSize = 12.sp)

                SectionTitle("AI CLIP FINDER", "UP TO 5 CLIPS")
                FeatureRow(Icons.Rounded.AutoAwesome, "Smart moment detection", "AI analysis will be connected in the next build")
                FeatureRow(Icons.Rounded.Crop, "9:16 smart reframing", "Vertical preview is ready; face tracking is planned")
                FeatureRow(Icons.Rounded.Translate, "80+ language captions", "Language detection and transcription need cloud AI")

                SectionTitle("CAPTION STUDIO", "WORD-BY-WORD")
                Column(
                    Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Caption style", fontWeight = FontWeight.SemiBold)
                    listOf("Auto multicolour", "Single colour", "Manual word colours").forEach { mode ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = captionMode == mode, onClick = { captionMode = mode }, colors = RadioButtonDefaults.colors(selectedColor = Cyan))
                            Text(mode, color = Color.White)
                        }
                    }
                    OutlinedTextField(
                        value = captionText, onValueChange = { captionText = it },
                        label = { Text("Caption text") }, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Cyan, unfocusedBorderColor = Color(0xFF454B60),
                            focusedLabelColor = Cyan, cursorColor = Cyan
                        )
                    )
                    CaptionSample(captionText, captionMode)
                }

                SectionTitle("CREATE", "COMING NEXT")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmallFeature("AI best 5 clips", Icons.Rounded.AutoAwesome, Modifier.weight(1f))
                    SmallFeature("Dub + lip sync", Icons.Rounded.RecordVoiceOver, Modifier.weight(1f))
                }
                Text(
                    "This is the first Android beta shell. Automatic viral-moment detection, export, dubbing and lip-sync are not active yet and require connected AI/video services.",
                    color = Muted, fontSize = 11.sp, lineHeight = 16.sp
                )
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, tag: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Color.White, modifier = Modifier.weight(1f))
        Text(tag, fontSize = 9.sp, color = Cyan, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun FeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(desc, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
fun CaptionSample(text: String, mode: String) {
    val words = text.split(" ").filter { it.isNotBlank() }
    val palette = listOf(Color(0xFF38BDF8), Color(0xFF4ADE80), Color(0xFFFACC15), Color(0xFFF472B6), Color(0xFFA78BFA))
    Row(Modifier.fillMaxWidth().background(Color(0xFF090B14), RoundedCornerShape(12.dp)).padding(12.dp), horizontalArrangement = Arrangement.Center) {
        words.take(8).forEachIndexed { index, word ->
            val color = if (mode == "Single colour") Color.White else palette[index % palette.size]
            Text("$word ", color = color, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun SmallFeature(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.background(Panel, RoundedCornerShape(14.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Violet, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(7.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
