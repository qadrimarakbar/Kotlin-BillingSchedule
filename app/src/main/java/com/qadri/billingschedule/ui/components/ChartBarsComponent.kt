package com.qadri.billingschedule.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import com.qadri.billingschedule.ui.theme.BarPopupColor
import com.qadri.billingschedule.ui.theme.extendedColors
import com.qadri.billingschedule.utils.formatCurrency
import com.qadri.billingschedule.utils.formatNumberSimple

@Composable
fun BarChart(
    data: List<Int>,
    labels: List<String>,
    barColor: Color
) {
    val maxDataValue = data.maxOrNull() ?: 1  // Ambil nilai maksimum sebagai referensi tinggi
    val midDataValue = maxDataValue / 2       // Nilai tengah
    val midLowDataValue = midDataValue / 2    // Nilai tengah bawah
    val midHighDataValue = midDataValue + midLowDataValue    // Nilai tengah atas

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp)
    ) {
        // 🔥 Garis Referensi Skala
        BarLine(
            maxDataValue,
            midHighDataValue,
            midDataValue,
            midLowDataValue
        )

        // 🔥 Labels
        BarLabel(labels)

        // 🔥 Bar Chart
        Bars(
            data,
            maxDataValue,
            barColor
        )

    }
}

@Composable
fun BarLine(
    maxDataValue: Int,
    midHighDataValue: Int,
    midDataValue: Int,
    midLowDataValue: Int
){
    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 15.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        listOf(maxDataValue, midHighDataValue, midDataValue, midLowDataValue, 0).forEach { value ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Label skala di sebelah kiri
                Text(
                    text = formatNumberSimple(value),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.extendedColors.barLineColor
                    // modifier = Modifier.width(30.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Garis horizontal
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(MaterialTheme.extendedColors.barLineColor)
                )
            }
        }
    }
}

@Composable
fun BarLabel(labels: List<String>,){
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 30.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        labels.forEachIndexed { index, value ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(25.dp),
                ) {
                    // 🔥 Label di Bawah Bar
                    Text(
                        text = value,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.extendedColors.barLineColor,
                    )
                }
            }
        }
    }
}

@Composable
fun Bars(
    data: List<Int>,
    maxDataValue: Int,
    barColor: Color
){
    var selectedBar by remember { mutableStateOf(-1) } // Indeks bar yang diklik

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 30.dp, bottom = 27.dp, top = 12.dp), // Untuk memberi ruang pada label angka
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom // 🔥 Pastikan batang mulai dari bawah
    ) {
        data.forEachIndexed { index, value ->

            var animationTriggered by remember { mutableStateOf(false) }

            // 🔥 Animasi untuk tinggi batang
            val animatedHeight by animateFloatAsState(
                targetValue = if (animationTriggered) value.toFloat() / maxDataValue else 0f,
                animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                label = "BarAnimation"
            )

            LaunchedEffect(Unit) {
                animationTriggered = true
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(25.dp)
                        .fillMaxHeight(animatedHeight)
                        .shadow(if (selectedBar == index) 8.dp else 3.dp, shape = RoundedCornerShape(8.dp)) // 🔥 Tambahkan shadow saat ditekan
                        .background(barColor, shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    selectedBar = index // Saat ditekan, tampilkan tooltip
                                    tryAwaitRelease()  // Menunggu sampai pengguna melepaskan tekanannya
                                    selectedBar = -1   // Saat dilepas, hilangkan tooltip
                                }
                            )
                        }
                )

                // 🔥 Tooltip
                if (selectedBar == index) {
                    Popup(
                        alignment = Alignment.TopCenter,
                        offset = IntOffset(0, -65), // Geser ke atas
                        onDismissRequest = { selectedBar = -1 }
                    ) {
                        Box(
                            modifier = Modifier
                                .shadow(8.dp, shape = RoundedCornerShape(8.dp)) // 🔥 Tambahkan shadow
                                .background(BarPopupColor, shape = RoundedCornerShape(4.dp))
                                .padding(2.dp)
                        ) {
                            Text(
                                text = formatCurrency(value.toDouble()),
                                color = MaterialTheme.extendedColors.barLineColor,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}