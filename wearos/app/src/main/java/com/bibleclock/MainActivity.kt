package com.bibleclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                BibleClockScreen()
            }
        }
    }
}

@Composable
fun BibleClockScreen() {
    val context = LocalContext.current
    val provider = remember { VerseProvider.get(context) }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var use24Hour by remember { mutableStateOf(false) }

    // Refresh exactly when the minute rolls over.
    LaunchedEffect(Unit) {
        while (true) {
            val n = LocalDateTime.now()
            now = n
            val msToNextMinute = (60L - n.second) * 1000L - (System.currentTimeMillis() % 1000L)
            delay(msToNextMinute.coerceAtLeast(1000L))
        }
    }

    val ref = provider.verseFor(now, use24Hour)
    val timeFmt = remember(use24Hour) {
        DateTimeFormatter.ofPattern(if (use24Hour) "HH:mm" else "h:mm")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { use24Hour = !use24Hour }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = now.format(timeFmt),
            fontSize = 36.sp,
            fontWeight = FontWeight.Light,
            color = Color.White
        )

        if (ref != null) {
            Text(
                text = ref.reference,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFB0B0B0),
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = ref.verse.text,
                    fontSize = 14.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!ref.exactMatch) {
                Text(
                    text = "(no verse for this minute — showing nearest)",
                    fontSize = 9.sp,
                    color = Color(0xFF707070),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Text(
                text = "Verses unavailable",
                fontSize = 12.sp,
                color = Color(0xFFB0B0B0)
            )
        }
    }
}
