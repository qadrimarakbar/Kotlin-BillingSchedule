package com.qadri.billingschedule.ui.components.forms

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.qadri.billingschedule.model.ClientModel
import com.qadri.billingschedule.ui.components.fields.InputField
import com.qadri.billingschedule.ui.theme.PrimaryContainer

@Composable
fun FormClient(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    bookId: String,
    client: ClientModel? = null
) {
    var clientName by remember { mutableStateOf(client?.name ?: "") }
    var clientPhone by remember { mutableStateOf(client?.phone ?: "") }
    var clientDescription by remember { mutableStateOf(client?.description ?: "") }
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

    fun saveClient() {
        if (!validateName(clientName)) return

        isLoading = true
        val thisClient = ClientModel(
            bookId = bookId,
            name = clientName,
            phone = clientPhone,
            description = clientDescription
        )

        if (client?.clientId != null && client.clientId.isNotBlank()) {
            // Update jika clientId ada
            clientCollection.updateClient(
                clientId = client.clientId,
                client = thisClient,
                onSuccess = {
                    isLoading = false
                    onSuccess()
                },
                onFailure = {
                    isLoading = false
                    nameError = "Failed to update"
                }
            )
        } else {
            // Create baru jika client null
            clientCollection.createClient(
                client = thisClient,
                onSuccess = {
                    isLoading = false
                    onSuccess()
                },
                onFailure = {
                    isLoading = false
                    nameError = "Failed to save"
                }
            )
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = {
            Text(stringResource(R.string.label_add_new_client))
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InputField(
                    value = clientName,
                    label = stringResource(R.string.label_name) +"*",
                    onValueChange = {
                        clientName = it
                        validateName(it)
                    },
                    errorMessage = nameError
                )

                InputField(
                    value = clientPhone,
                    label = stringResource(R.string.label_phone),
                    onValueChange = {
                        clientPhone = it
                    }
                )

                InputField(
                    value = clientDescription,
                    label = stringResource(R.string.label_description),
                    onValueChange = {
                        clientDescription = it
                    }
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
                onClick = { saveClient() },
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