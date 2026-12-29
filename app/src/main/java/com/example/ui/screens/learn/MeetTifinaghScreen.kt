package com.example.ui.screens.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.InfoNoteBanner
import com.example.ui.components.TachelhitHeaderBar
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.extraCopyFor
import com.example.ui.theme.TifinaghFontFamily

@Composable
fun MeetTifinaghScreen(
    onBack: () -> Unit,
    onStartFirstBatch: () -> Unit
) {
    BackHandler(onBack = onBack)
    val copy = extraCopyFor(LocalAppLanguage.current).meet

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TachelhitHeaderBar(
                title = copy.title,
                leading = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("intro_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = copy.backContentDesc, tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ⵜⴰⵛⵍⵃⵉⵜ",
                                fontFamily = TifinaghFontFamily,
                                fontSize = 42.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = copy.standardLine,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = copy.heroBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }
                }

                item {
                    InfoNoteBanner(
                        icon = Icons.Outlined.AutoStories,
                        title = copy.lettersTitle,
                        body = copy.lettersBody
                    )
                }

                item {
                    InfoNoteBanner(
                        icon = Icons.Outlined.Translate,
                        title = copy.aidsTitle,
                        body = copy.aidsBody
                    )
                }

                item {
                    InfoNoteBanner(
                        icon = Icons.Outlined.GraphicEq,
                        title = copy.cycleTitle,
                        body = copy.cycleBody
                    )
                }

                item {
                    InfoNoteBanner(
                        icon = Icons.Outlined.Info,
                        title = copy.transparencyTitle,
                        body = copy.transparencyBody
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("ⴰ" to "ya", "ⵉ" to "yi", "ⵓ" to "yu", "ⵎ" to "yam", "ⵏ" to "yan").forEach { (g, n) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                tonalElevation = 1.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(g, fontFamily = TifinaghFontFamily, fontSize = 26.sp)
                                    Text(n, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = onStartFirstBatch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("intro_start_button")
                    ) {
                        Text(copy.startCta)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}
