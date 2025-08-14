package com.qadri.billingschedule.ui.components.fields

import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.qadri.billingschedule.ui.theme.PrimaryContainer
import com.qadri.billingschedule.ui.theme.StatusOverdueColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputAmount(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    errorMessage: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        label = {
            Text(
                text = label,
                color = when {
                    errorMessage.isNotEmpty() -> Color.Red
                    else -> PrimaryContainer
                }
            )
        },
        modifier = Modifier.fillMaxWidth(),
        isError = errorMessage.isNotEmpty(),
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
            disabledSupportingTextColor = PrimaryContainer
        )
    )

    if (errorMessage.isNotEmpty()) {
        Text(
            text = errorMessage,
            color = StatusOverdueColor,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 0.dp)
        )
    }
}