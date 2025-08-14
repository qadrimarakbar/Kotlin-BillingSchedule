package com.qadri.billingschedule.ui.screen

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.rememberPagerState
import kotlinx.coroutines.launch

data class TabItem(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabViewScreen(
    context: Context,
    navController: NavHostController,
    onClickLogout: () -> Unit
) {
    val pagerState = rememberPagerState()
    val scope = rememberCoroutineScope()
    val tabItems = listOf(
        TabItem("Dashboard", Icons.Default.Dashboard),
        TabItem("Invoices", Icons.Default.Payments)
    )
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(
            title = {  },
            modifier = Modifier
                .shadow(1.dp)
                .height(64.dp)
                .padding(horizontal = 8.dp),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            ),
            actions = {
                // dropdown
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More Options", tint = MaterialTheme.colorScheme.onPrimary)
                }

                val dropdownColors = MenuDefaults.itemColors(
                    textColor = MaterialTheme.colorScheme.onPrimary,
                    leadingIconColor = MaterialTheme.colorScheme.onPrimary,
                    trailingIconColor = MaterialTheme.colorScheme.onPrimary
                )

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.background)
                ) {
                    DropdownMenuItem(
                        text = { Text("Profile") },
                        onClick = { expanded = false },
                        colors = dropdownColors
                    )
                    DropdownMenuItem(
                        text = { Text("En") },
                        onClick = {
                            com.qadri.billingschedule.utils.LocaleManager.setLanguageAndRestart(context, "en")
                            expanded = false
                        },
                        colors = dropdownColors
                    )
                    DropdownMenuItem(
                        text = { Text("In") },
                        onClick = {
                            com.qadri.billingschedule.utils.LocaleManager.setLanguageAndRestart(context, "in")
                            expanded = false
                        },
                        colors = dropdownColors
                    )
                    DropdownMenuItem(
                        text = { Text("Logout") },
                        onClick = {
                            onClickLogout()
                        },
                        colors = dropdownColors
                    )
                }
            }
        ) },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth()) {

                TabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = MaterialTheme.colorScheme.background,
                    indicator = { tabPositions ->
                        Box(
                            Modifier
                                .tabIndicatorOffset(tabPositions[pagerState.currentPage])
                                .height(2.dp) // Ketebalan garis indikator
                                .background(MaterialTheme.colorScheme.primaryContainer) // Warna indikator aktif
                        )
                    },
                    modifier = Modifier.shadow(8.dp)
                ) {
                    tabItems.forEachIndexed { index, tabItem ->

                        val isSelected = pagerState.currentPage == index

                        // Warna dipilih dan tidak
                        val iconColor = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface

                        Tab(
                            icon = {
                                Icon(
                                    imageVector = tabItem.icon,
                                    contentDescription = tabItem.title,
                                    tint = iconColor, // Atur warna ikon
                                    modifier = Modifier.size(20.dp) // ukuran icon
                                )
                            },
                            text = {
                                Text(
                                    text = tabItem.title,
                                    fontSize = 12.sp,
                                    color = iconColor
                                )
                            },
                            selected = pagerState.currentPage == index,
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(index) }
                            }
                        )
                    }
                }

                FloatingActionButton(
                    onClick = { navController.navigate("add_schedule") },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .align(Alignment.Center) // Pusatkan horizontal
                        .offset(y = -24.dp) // Geser ke atas agar setengahnya keluar dari tab bar
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                }
            }
        },
    ) { paddingValues ->

        HorizontalPager(
            count = tabItems.size,
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) { page ->
            when (tabItems[page].title) {
                "Dashboard" -> DashboardScreen(navController)
                "Invoices" -> InvoiceScreen(navController)
            }
        }

    }
}

