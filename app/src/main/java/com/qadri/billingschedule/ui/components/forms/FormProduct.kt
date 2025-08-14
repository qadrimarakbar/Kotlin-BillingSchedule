package com.qadri.billingschedule.ui.components.forms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qadri.billingschedule.R
import com.qadri.billingschedule.data.firestore.ClientCollection
import com.qadri.billingschedule.data.firestore.ProductCollection
import com.qadri.billingschedule.model.ProductModel
import com.qadri.billingschedule.ui.components.fields.InputField
import com.qadri.billingschedule.ui.theme.PrimaryContainer

@Composable
fun FormProduct(
    product: ProductModel,
    onDismiss: () -> Unit,
    onSuccess: (ProductModel) -> Unit,
    bookId: String
) {
    var productName by remember { mutableStateOf(product.name) }
    var productPrice by remember { mutableStateOf(product.price.toString()) }
    var productDescription by remember { mutableStateOf(product.description ?: "") }
    var nameError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val clientCollection = remember { ClientCollection() }

    fun validateName(name: String): Boolean {
        if (name.isBlank()) {
            nameError = "Name is required"
            return false
        }
        nameError = ""
        return true
    }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = {
            Text(stringResource(R.string.label_add_new_product))
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InputField(
                    value = productName,
                    label = stringResource(R.string.label_name) +"*",
                    onValueChange = {
                        productName = it
                        validateName(it)
                    },
                    errorMessage = nameError
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = { if (!isLoading) onDismiss() },
                enabled = !isLoading
            ) {
                Text(text = stringResource(R.string.label_cancel), color = Color.LightGray)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {  },
                enabled = !isLoading
            ) {
                Text(
                    text = if (isLoading) stringResource(R.string.label_saving)+"..." else stringResource(R.string.label_save),
                    color = if (isLoading) Color.Gray else PrimaryContainer
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    )
}