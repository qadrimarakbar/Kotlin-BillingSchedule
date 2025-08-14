package com.qadri.billingschedule.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleRight
import androidx.compose.material.icons.filled.Moving
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.qadri.billingschedule.R
import com.qadri.billingschedule.model.BookModel
import com.qadri.billingschedule.ui.components.BarChart
import com.qadri.billingschedule.ui.components.DashboardCard
import com.qadri.billingschedule.ui.components.DashboardInfoCard
import com.qadri.billingschedule.ui.theme.BarColor
import com.qadri.billingschedule.viewmodel.BookSessionViewModel

@Composable
fun DashboardScreen(
    navController: NavHostController,
    bookSessionViewModel: BookSessionViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        bookSessionViewModel.loadBookSession()
    }

    val bookSession by bookSessionViewModel.book.collectAsState()
    val incomingPaymentTotalAmountCurrency by bookSessionViewModel.incomingPaymentTotalAmountCurrency.collectAsState()
    val overdueInvoiceTotalAmountCurrency by bookSessionViewModel.overdueInvoiceTotalAmountCurrency.collectAsState()

    var isRefreshing by remember { mutableStateOf(false) }

    val pullRefresh = {
        isRefreshing = true
        bookSessionViewModel.freshBookSession(bookId = bookSession.bookId, onComplete = {
            isRefreshing = false
        })
    }

    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing = isRefreshing),
        onRefresh = { pullRefresh() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
//            RowBookInfo(navController, bookSession)
//
//            RowIncomingPayment(navController, incomingPaymentTotalAmountCurrency, bookSession.incomingPaymentTotalClient)
//
//            RowOverdueInvoice(navController, overdueInvoiceTotalAmountCurrency, bookSession.overdueInvoiceTotalClient)
//
//            RowTotalClientAndProduct(navController, bookSession.totalClients, bookSession.totalProducts)

            Row(
                modifier = Modifier.fillMaxWidth().weight(0.5f).padding(start = 16.dp, end = 16.dp, top = 16.dp)
            ) {
                RowBookInfo(navController, bookSession)
            }

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(start = 16.dp, end = 16.dp, top = 16.dp),
            ) {
                RowIncomingPayment(navController, incomingPaymentTotalAmountCurrency, bookSession.incomingPaymentTotalClient)
            }

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(start = 16.dp, end = 16.dp, top = 16.dp),
            ) {
                RowOverdueInvoice(navController, overdueInvoiceTotalAmountCurrency, bookSession.overdueInvoiceTotalClient)
            }

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(start = 16.dp, end = 16.dp, top = 16.dp),
            ) {
                RowTotalClientAndProduct(navController, bookSession.totalClients, bookSession.totalProducts)
            }

            Row(
                modifier = Modifier.fillMaxWidth().weight(3f).padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                val sampleData = listOf(3500000, 1600000, 2900000, 1500000, 4500000)
                val sampleLabels = listOf("Jan", "Feb", "Mar", "Apr", "May")

                ColumnChartBars(data = sampleData, labels = sampleLabels)
            }
        }
    }
}

@Composable
fun RowBookInfo(navController: NavHostController, bookData: BookModel?) {

    val textTitle = remember(bookData) {
        mutableStateOf(bookData?.title ?: "")
    }

    Row(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.weight(9f).fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
            ) {
                Text(
                    text = textTitle.value,
                    maxLines = 1, // 🔥 Batasi hanya 1 baris
                    overflow = TextOverflow.Ellipsis, // 🔥 "..." jika teks terlalu panjang
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxHeight()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(), // hanya lebar
                horizontalArrangement = Arrangement.End // ratakan ke kanan
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowCircleRight,
                    contentDescription = "Icon card",
                    modifier = Modifier
                        .size(22.dp)
                        .clickable {
                            navController.navigate("books")
                        },
                    tint = Color.LightGray
                )
            }
        }


    }
}

@Composable
fun RowIncomingPayment(navController: NavHostController, amount: String, totalClient: Int) {

    Row(
        modifier = Modifier.fillMaxSize()
    ) {
        DashboardCard(
            cardColor = Color(0xFFECF3EC),
            cardIcon = {
                Icon(
                    imageVector = Icons.Default.Moving,
                    contentDescription = "Icon card",
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFF42884A)
                )
            },
            textTitle = stringResource(id = R.string.label_incoming_payment),
            textValue = "Rp$amount",
            textDesc = "$totalClient ${stringResource(id = R.string.label_clients)}",
            onCardClick = {
                navController.navigate("incoming/payment/1")
            }
        )
    }
}

@Composable
fun RowOverdueInvoice(navController: NavHostController, amount: String, totalClient: Int) {
    Row(
        modifier = Modifier.fillMaxSize()
    ) {
        DashboardCard(
            cardColor = Color(0xFFF9E9EA),
            cardIcon = {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = "Icon card",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Red
                )
            },
            textTitle = stringResource(id = R.string.label_overdue_invoice),
            textValue = "Rp$amount",
            textDesc = "$totalClient ${stringResource(id = R.string.label_clients)}",
            onCardClick = {
                navController.navigate("incoming/payment/2")
            }
        )
    }
}

@Composable
fun RowTotalClientAndProduct(navController: NavHostController, totalClients: Int, totalProducts: Int) {
    Row(
        modifier = Modifier.fillMaxSize()
    ) {

        // Kolom pertama
        Column(
            modifier = Modifier
                .weight(1f) // 50% dari lebar total
                .padding(end = 8.dp) // Jarak antar kolom
        ) {
            DashboardInfoCard(
                cardColor = Color(0xFFE9F2F9),
                cardIcon = {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = "Total ${stringResource(id = R.string.label_clients)}",
                        modifier = Modifier.size(18.dp),
                        tint = Color.Blue
                    )
                },
                textTitle = stringResource(id = R.string.label_clients),
                textValue = totalClients.toString(),
                onCardClick = {
                    navController.navigate("incoming/payment/11")
                }
            )
        }

        // Kolom kedua
        Column(
            modifier = Modifier
                .weight(1f) // 50% dari lebar total
                .padding(start = 8.dp) // Jarak antar kolom
        ) {
            DashboardInfoCard(
                cardColor = Color(0xFFFEFBE5),
                cardIcon = {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = "Total ${stringResource(id = R.string.label_products)}",
                        modifier = Modifier.size(18.dp),
                        tint = Color(0xFFFED700)
                    )
                },
                textTitle = stringResource(id = R.string.label_products),
                textValue = totalProducts.toString(),
                onCardClick = {
                    navController.navigate("incoming/payment/12")
                }
            )
        }
    }
}

@Composable
fun ColumnChartBars(
    data: List<Int>,
    labels: List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        // horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Total ${stringResource(id = R.string.label_incoming_payment)}",
            maxLines = 1, // 🔥 Batasi hanya 1 baris
            overflow = TextOverflow.Ellipsis, // 🔥 "..." jika teks terlalu panjang
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )

        BarChart(
            data = data,
            labels = labels,
            barColor = BarColor
        )
    }
}