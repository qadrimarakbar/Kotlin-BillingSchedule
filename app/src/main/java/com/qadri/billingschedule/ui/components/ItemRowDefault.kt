package com.qadri.billingschedule.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.qadri.billingschedule.R

@Composable
fun ItemRowDefault(
    icon: ImageVector? = null,
    iconAction: ImageVector? = null,
    title: String,
    description: String,
    onClick: () -> Unit = {},
    onActionClick: () -> Unit = {} // iconAction click
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = rememberRipple(
                    bounded = true, // dalam batas composable
                    color = Color.Gray // warna gelombang
                ),
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
            .padding(top = 16.dp, bottom = 16.dp)
    ) {

        icon?.let {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = Color.DarkGray.copy(0.7f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(5f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.DarkGray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description.ifBlank { stringResource(id = R.string.label_select) },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontStyle = if (description.isBlank()) FontStyle.Italic else FontStyle.Normal
                ),
                color = if (description.isBlank()) Color.LightGray else Color.DarkGray.copy(0.7f)
            )
        }

        iconAction?.let {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Tambahkan Modifier.clickable langsung ke Icon atau bungkus dengan Box/IconButton
                Icon(
                    imageVector = iconAction,
                    contentDescription = null,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable {
                            onActionClick()
                        },
                    tint = Color.DarkGray.copy(0.7f)
                )
            }
        }

    }
    Divider(color = Color.LightGray.copy(0.2f))
}

@Composable
fun ItemRowDropdown(
    title: String,
    description: String,
    onClick: () -> Unit = {},
    onClickEdit: () -> Unit = {},
    onClickDelete: () -> Unit = {},
) {
    var expanded by remember { mutableStateOf(false) }

    val dropdownColors = MenuDefaults.itemColors(
        textColor = MaterialTheme.colorScheme.onPrimary,
        leadingIconColor = MaterialTheme.colorScheme.onPrimary,
        trailingIconColor = MaterialTheme.colorScheme.onPrimary
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clickable(
                indication = rememberRipple(
                    bounded = true, // dalam batas composable
                    color = Color.Gray // warna gelombang
                ),
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
            .padding(top = 16.dp, bottom = 16.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxHeight().weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.DarkGray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Normal),
                color = Color.DarkGray.copy(0.7f)
            )
        }

        Column(
            modifier = Modifier.fillMaxHeight().width(25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp).clickable { expanded = true },
                    tint = Color.DarkGray.copy(0.7f)
                )

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.background)
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = {
                            onClickEdit()
                            expanded = false
                        },
                        colors = dropdownColors
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            onClickDelete()
                            expanded = false
                        },
                        colors = dropdownColors
                    )
                }
            }
        }

    }
    Divider(color = Color.LightGray.copy(0.2f))
}