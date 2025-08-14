package com.qadri.billingschedule.ui.components.fields

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Dock
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerPopup() {

    val dateState = remember { mutableStateOf("") }
    val showDatePicker = remember { mutableStateOf(false) }

    // Dialog DatePicker
    if (showDatePicker.value) {

        val dateRangePickerState = rememberDateRangePickerState()

        DatePickerDialog(
            onDismissRequest = { showDatePicker.value = false },
            confirmButton = {
                TextButton(onClick = {

                    val selectedStartDate = dateRangePickerState.selectedStartDateMillis
                    val selectedEndDate = dateRangePickerState.selectedEndDateMillis
                    var resultDate = ""

                    if (selectedStartDate != null) {
                        resultDate += getFormattedDate(selectedStartDate)
                    }
                    if (selectedEndDate != null) {
                        resultDate += " - "+getFormattedDate(selectedEndDate)
                    }

                    dateState.value = resultDate
                    showDatePicker.value = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker.value = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                title = {
                    Text(
                        modifier = Modifier.padding(16.dp),
                        text = "Select date range"
                    )
                },
                showModeToggle = false,
                headline = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Box(Modifier.weight(1f)) {
                            (if(dateRangePickerState.selectedStartDateMillis!=null) dateRangePickerState.selectedStartDateMillis?.let { getFormattedDate(it) } else "")?.let { Text(text = it, fontSize = 20.sp) }
                        }
                        Box(Modifier.weight(1f)) {
                            (if(dateRangePickerState.selectedEndDateMillis!=null) dateRangePickerState.selectedEndDateMillis?.let { getFormattedDate(it) } else "")?.let { Text(text = it, fontSize = 20.sp) }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
                    .padding(12.dp)
            )
        }
    }

    /*
    OutlinedTextField(
        value = dateState.value,
        onValueChange = {},
        label = { Text("Pilih Tanggal") },
        readOnly = true,
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(dateState) {
                awaitEachGesture {
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (upEvent != null) {
                        showDatePicker.value = true
                    }
                }
            },
        trailingIcon = {
            Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
        },
    )
     */

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            // 🔍 Ikon Search (di kiri)
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Search Icon",
                modifier = Modifier.size(20.dp),
                tint = Color.Gray
            )

            Spacer(modifier = Modifier.width(4.dp)) // Jarak antara ikon dan teks


            BasicTextField(
                value = dateState.value,
                onValueChange = {},
                textStyle = TextStyle(fontSize = 14.sp, color = Color.Black),
                readOnly = true,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(dateState) {
                        awaitEachGesture {
                            awaitFirstDown(pass = PointerEventPass.Initial)
                            val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                            if (upEvent != null) {
                                showDatePicker.value = true
                            }
                        }
                    },
            )
        }
    }

}

fun getFormattedDate(timeInMillis: Long, pattern: String = "dd MMM yyyy"): String {
    val sdf = SimpleDateFormat(pattern, Locale.getDefault())
    return sdf.format(Date(timeInMillis))
}