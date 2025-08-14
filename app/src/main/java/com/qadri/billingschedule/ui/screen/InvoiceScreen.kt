package com.qadri.billingschedule.ui.screen

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Moving
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.qadri.billingschedule.ui.theme.InvoiceCardColor
import com.qadri.billingschedule.ui.theme.PrimaryContainer
import com.qadri.billingschedule.ui.theme.StatusOverdueColor
import com.qadri.billingschedule.ui.theme.StatusPaidColor
import com.qadri.billingschedule.ui.theme.extendedColors
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodel.InvoiceViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.qadri.billingschedule.model.ListItemInvoiceModel
import com.qadri.billingschedule.ui.components.fields.DatePickerPopup
import com.qadri.billingschedule.ui.components.fields.SearchTextField
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun InvoiceScreen(
    navController: NavHostController,
    viewModel: InvoiceViewModel = viewModel()
) {
    val invoiceList by viewModel.invoiceList.collectAsState()
    var isRefreshing by remember { mutableStateOf(false) }

    val filters = listOf("All", "This month", "Overdue", "Paid", "Canceled")
    var selectedFilter by remember { mutableStateOf(filters[1]) }
    var searchQuery by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    var debounceJob by remember { mutableStateOf<Job?>(null) }

    val refreshInvoices = {
        isRefreshing = true
        viewModel.fetchInvoices(
            selectedFilter = selectedFilter,
            searchQuery = searchQuery,
            onComplete = {
                isRefreshing = false
            }
        )
    }

    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing = isRefreshing),
        onRefresh = { refreshInvoices() }
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RowFilterInvoice(
                    filters = filters,
                    selectedFilter = selectedFilter,
                    searchQuery = searchQuery,
                    onChangeFilter = { thisSelectedFilter, thisSearchQuery ->
                        debounceJob?.cancel()  // Batalkan debounce sebelumnya jika masih berjalan
                        debounceJob = coroutineScope.launch {
                            delay(1000)  // Tunggu 1 detik sebelum memanggil callback

                            selectedFilter = thisSelectedFilter
                            searchQuery = thisSearchQuery

                            viewModel.fetchInvoices(
                                selectedFilter = selectedFilter,
                                searchQuery = searchQuery
                            )
                        }
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RowListInvoice(navController, invoiceList)
            }
        }
    }
}

@Composable
fun RowFilterInvoice(
    filters: List<String>,
    searchQuery: String,
    selectedFilter: String,
    onChangeFilter: (String, String) -> Unit
) {

    var stateSelectedFilter by remember { mutableStateOf(selectedFilter) }
    var stateSearchQuery by remember { mutableStateOf(searchQuery) }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Input Search
        SearchTextField(
            value = stateSearchQuery,
            onValueChange = {
                stateSearchQuery = it
                onChangeFilter(stateSelectedFilter, stateSearchQuery)
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter List
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { filter ->
                FilterItem(
                    text = filter,
                    isSelected = filter == stateSelectedFilter,
                    onClick = {
                        stateSelectedFilter = filter
                        onChangeFilter(stateSelectedFilter, stateSearchQuery)
                    }
                )
            }
        }
    }
}

@Composable
fun FilterItem(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 14.sp,
        color = if (isSelected) Color.White else PrimaryContainer,
        modifier = Modifier
            .background(
                color = if (isSelected) PrimaryContainer else PrimaryContainer.copy(alpha = 0.2f),
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clickable { onClick() }
    )
}

@Composable
fun RowListInvoice(navController: NavHostController, listData: List<ListItemInvoiceModel>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(listData) { item ->
            ListItemCard(item, onClick = {
                navController.navigate("invoice/detail/${item.id}")
            })
        }
    }
}

@Composable
fun ListItemCard(item: ListItemInvoiceModel, onClick: () -> Unit) {

    var statusColor = StatusOverdueColor
    if(item.status == "Paid")
        statusColor =  StatusPaidColor

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp), // border radius
        elevation = CardDefaults.cardElevation(0.5.dp), // Tambahkan shadow
        colors = CardDefaults.cardColors(
            containerColor = InvoiceCardColor
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(12.dp)
        ) {

            Column(
                modifier = Modifier.weight(2f)
            ) {
                Text(
                    text = item.invoiceNumber,
                    fontStyle = FontStyle.Italic,
                    fontSize = 12.sp,
                    color = MaterialTheme.extendedColors.textCardInvoiceColor.copy(alpha = 0.5f),
                    lineHeight = 20.sp
                )
                Text(
                    text = item.customerName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.extendedColors.TextTitleColor,
                    lineHeight = 15.sp
                )
                Text(
                    text = item.amount,
                    fontSize = 14.sp,
                    color = MaterialTheme.extendedColors.textCardInvoiceColor,
                    lineHeight = 20.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = item.dueDate,
                    fontSize = 13.sp,
                    color = MaterialTheme.extendedColors.textCardInvoiceColor,
                    lineHeight = 15.sp
                )

                Text(
                    text = item.status,
                    color = statusColor,
                    fontSize = 12.sp,
                    lineHeight = 20.sp
                )

            }

        }
    }
}