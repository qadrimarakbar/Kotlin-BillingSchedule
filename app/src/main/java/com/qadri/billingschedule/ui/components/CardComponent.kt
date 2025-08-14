package com.qadri.billingschedule.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qadri.billingschedule.ui.theme.ColorDesc
import com.qadri.billingschedule.ui.theme.ColorTitle

@Composable
fun DashboardCard(
    cardColor: Color,
    cardIcon: @Composable () -> Unit,
    textTitle: String,
    textValue: String,
    textDesc: String,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .clickable { // Handle the click event
                onCardClick()
            },
        shape = RoundedCornerShape(8.dp), // border radius
        elevation = CardDefaults.cardElevation(0.5.dp), // Tambahkan shadow
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalArrangement = Arrangement.Center,  // Horizontal center
            verticalAlignment = Alignment.CenterVertically  // Vertical center
        ) {
            // Kolom 1: Icon
            Column(
                modifier = Modifier
                    .weight(1f)
                    .wrapContentWidth(Alignment.CenterHorizontally)
            ) {
                cardIcon()
            }

            // Kolom 2
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(6f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = textTitle,
                    color = ColorTitle,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Text(
                    text = textValue,
                    color = Color.Black,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = textDesc,
                    color = ColorDesc,
                    fontSize = 11.sp,
                    lineHeight = 20.sp
                )
            }

            // Kolom 3: Icon
            Column(
                modifier = Modifier
                    .weight(1f)
                    .wrapContentWidth(Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = "Detail card",
                    modifier = Modifier.size(18.dp),
                    tint = Color.LightGray
                )
            }

        }

    }
}

@Composable
fun DashboardInfoCard(
    cardColor: Color,
    cardIcon: @Composable () -> Unit,
    textTitle: String,
    textValue: String,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                onCardClick()
            },
        shape = RoundedCornerShape(8.dp), // border radius
        elevation = CardDefaults.cardElevation(0.5.dp), // Tambahkan shadow
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {

        Row(
            modifier = Modifier
                .fillMaxSize(),
            // horizontalArrangement = Arrangement.Center,  // Horizontal center
            verticalAlignment = Alignment.CenterVertically  // Vertical center
        ) {

            Column(
                modifier = Modifier.weight(5f)
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp)
                ) {
                    cardIcon()
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = textTitle,
                        color = ColorTitle,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
                Text(
                    modifier = Modifier.padding(top = 6.dp, start = 12.dp, end = 12.dp),
                    text = textValue,
                    color = Color.Black,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .wrapContentWidth(Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = "Detail card",
                    modifier = Modifier.size(18.dp),
                    tint = Color.LightGray
                )
            }
        }

    }
}