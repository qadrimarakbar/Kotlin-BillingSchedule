package com.qadri.billingschedule.ui.screen

import android.content.Context
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.qadri.billingschedule.R
import com.qadri.billingschedule.data.firestore.ClientCollection
import com.qadri.billingschedule.model.ClientModel
import com.qadri.billingschedule.ui.components.TopAppBarChild
import com.qadri.billingschedule.ui.components.fields.InputField
import com.qadri.billingschedule.ui.theme.PrimaryContainer
import com.qadri.billingschedule.viewmodel.BookSessionViewModel
import androidx.compose.runtime.collectAsState
import com.qadri.billingschedule.data.firestore.ProductCollection
import com.qadri.billingschedule.model.ProductModel
import com.qadri.billingschedule.ui.components.ConfirmDialog
import com.qadri.billingschedule.ui.components.ItemRowDefault
import com.qadri.billingschedule.ui.components.ItemRowDropdown
import com.qadri.billingschedule.ui.components.fields.InputFieldSearch
import com.qadri.billingschedule.ui.components.forms.FormClient
import com.qadri.billingschedule.ui.components.forms.FormProduct
import com.qadri.billingschedule.viewmodel.ClientViewModel

@Composable
fun AddScheduleScreen(
    context: Context,
    navController: NavHostController,
    bookSessionViewModel: BookSessionViewModel = viewModel(),
    clientViewModel: ClientViewModel = viewModel()
) {

    var showModalSelectClient by remember { mutableStateOf(false) }
    var showModalNewClient by remember { mutableStateOf(false) }
    var showModalSelectProduct by remember { mutableStateOf(false) }
    var showModalNewProduct by remember { mutableStateOf(false) }
    val bookSession by bookSessionViewModel.book.collectAsState()

    // Clients
    var selectedClient by remember { mutableStateOf(ClientModel()) }
    var updateClient by remember { mutableStateOf(ClientModel()) }
    val clients by clientViewModel.clients.collectAsState()
    val clientCollection = remember { ClientCollection() }
    var isConfirmDeleteClient by remember { mutableStateOf(false) }

    // Products
    var selectedProduct by remember { mutableStateOf(ProductModel()) }
    var updateProduct by remember { mutableStateOf(ProductModel()) }
    var products by remember { mutableStateOf<List<ProductModel>>(emptyList()) }
    val productCollection = remember { ProductCollection() }
    val getProductByBookId = {
        productCollection.getProductsByBookId(
            bookId = bookSession.bookId,
            onSuccess = { result ->
                products = result
            }
        )
    }

    LaunchedEffect(Unit) {
        clientViewModel.fetchClientsByBookId(bookSession.bookId)
    }

    Scaffold(
        topBar = {
            TopAppBarChild(title = stringResource(id = R.string.label_add), onBackClick = { navController.popBackStack() })
        }
    ) { paddingValues ->

        LazyColumn(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
        ) {

            item {
                Spacer(Modifier.height(16.dp))
                ItemRowDefault(
                    icon = Icons.Default.Person,
                    title = stringResource(id = R.string.label_client),
                    description = if (selectedClient.phone.isBlank()) {
                        selectedClient.name
                    } else {
                        "${selectedClient.name} - ${selectedClient.phone}"
                    },
                    onClick = { showModalSelectClient = true }
                )
            }

            item {
                ItemRowDefault(
                    icon = Icons.Default.ShoppingBasket,
                    title = stringResource(id = R.string.label_product),
                    description = if (selectedProduct.name.isBlank()) {
                        selectedProduct.name
                    } else {
                        "${selectedProduct.name} - ${selectedProduct.price}"
                    },
                    onClick = { showModalSelectProduct = true }
                )
            }

            item {
                ItemRowDefault(
                    icon = Icons.Default.CalendarMonth,
                    title = stringResource(id = R.string.label_type_of_billing_schedule),
                    description = "",
                    onClick = { Log.d("item", "Schedule") }
                )
            }

            item {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { /* aksi klik */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryContainer
                    )
                ) {
                    Text(text = stringResource(id = R.string.label_save), color = Color.White)
                }
            }
        }

        // CLIENT SECTION
        if (showModalSelectClient) {
            ModalSelectClient(
                clients = clients,
                onItemSelected = {
                    selectedClient = it
                    showModalSelectClient = false
                },
                onDismiss = { showModalSelectClient = false },
                onShowModalClient = { client ->
                    updateClient = client
                    showModalNewClient = true
                },
                onShowModalClientDelete = { client ->
                    updateClient = client
                    isConfirmDeleteClient = true
                }
            )

            ConfirmDialog(
                title = stringResource(R.string.label_confirmation_delete),
                desc = updateClient.name+" - "+updateClient.phone,
                showDialog = isConfirmDeleteClient,
                onDismiss = { isConfirmDeleteClient = false },
                onConfirm = {
                    isConfirmDeleteClient = false
                    clientCollection.deleteClient(clientId = updateClient.clientId, onSuccess = {
                        clientViewModel.fetchClientsByBookId(bookSession.bookId)
                    })
                }
            )
        }

        if(showModalNewClient) {
            FormClient(
                client = updateClient,
                onDismiss = { showModalNewClient = false },
                onSuccess = {
                    showModalNewClient = false
                    clientViewModel.fetchClientsByBookId(bookSession.bookId)
                    selectedClient = ClientModel()
                },
                bookId = bookSession.bookId
            )
        }

        // PRODUCT SECTION
        if (showModalSelectProduct) {
            ModalSelectProduct(
                products = products,
                onItemSelected = {
                    selectedProduct = it
                    showModalSelectProduct = false
                },
                onDismiss = { showModalSelectProduct = false },
                onShowModalProduct = { product ->
                    updateProduct = product
                    showModalNewProduct = true
                }
            )
        }

        if (showModalNewProduct) {
            FormProduct(
                product = updateProduct,
                onDismiss = { showModalNewProduct = false },
                onSuccess = {
                    showModalNewProduct = false
                    getProductByBookId()
                    selectedProduct = ProductModel()
                },
                bookId = bookSession.bookId
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalSelectClient(
    clients: List<ClientModel>,
    onItemSelected: (ClientModel) -> Unit,
    onDismiss: () -> Unit,
    onShowModalClient: (ClientModel) -> Unit,
    onShowModalClientDelete: (ClientModel) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    var query by remember { mutableStateOf("") }

    val filteredClients = remember(query, clients) {
        if (query.isEmpty()) clients
        else clients.filter { it.name.contains(query, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Button(
                onClick = { onShowModalClient(ClientModel()) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryContainer,
                    contentColor = Color.White
                )
            ) {
                androidx.compose.material3.Text(text = stringResource(R.string.label_add_new_client))
            }

            Spacer(modifier = Modifier.height(16.dp))

            InputFieldSearch(
                value = query,
                label = stringResource(R.string.label_search),
                onValueChange = { query = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(filteredClients) { client ->
                    ItemRowDropdown(
                        title = client.name,
                        description = client.phone.ifBlank { "-" },
                        onClick = { onItemSelected(client) },
                        onClickDelete = { onShowModalClientDelete(client) },
                        onClickEdit = { onShowModalClient(client) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalSelectProduct(
    products: List<ProductModel>,
    onItemSelected: (ProductModel) -> Unit,
    onDismiss: () -> Unit,
    onShowModalProduct: (ProductModel) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var query by remember { mutableStateOf("") }

    val filteredProducts = remember(query, products) {
        if (query.isEmpty()) products
        else products.filter { it.name.contains(query, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Button(
                onClick = { onShowModalProduct(ProductModel()) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryContainer,
                    contentColor = Color.White
                )
            ) {
                androidx.compose.material3.Text(text = stringResource(R.string.label_add_new_product))
            }

            Spacer(modifier = Modifier.height(16.dp))

            InputFieldSearch(
                value = query,
                label = stringResource(R.string.label_search),
                onValueChange = { query = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(filteredProducts) { product ->
                    ItemRowDropdown(
                        title = product.name,
                        description = product.price.toString(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

        }
    }
}