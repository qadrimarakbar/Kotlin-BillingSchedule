package com.qadri.billingschedule.ui.components.fields

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qadri.billingschedule.ui.theme.PrimaryContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputFieldSearch(
    value: String,
    label: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = label, fontSize = 16.sp, color = PrimaryContainer) },
        textStyle = TextStyle(fontSize = 16.sp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(6.dp),
        colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = PrimaryContainer,
            unfocusedBorderColor = PrimaryContainer,
            errorBorderColor = Color.Red,
            disabledBorderColor = PrimaryContainer,
            focusedLabelColor = PrimaryContainer,
            cursorColor = PrimaryContainer,
            focusedTextColor = PrimaryContainer,
            unfocusedTextColor = PrimaryContainer,
            focusedPlaceholderColor = PrimaryContainer,
            disabledPlaceholderColor = PrimaryContainer,
            unfocusedPlaceholderColor = PrimaryContainer,
            disabledTextColor = PrimaryContainer,
            unfocusedSupportingTextColor = PrimaryContainer,
            focusedSupportingTextColor = PrimaryContainer,
            disabledSupportingTextColor = PrimaryContainer,
        )
    )
}