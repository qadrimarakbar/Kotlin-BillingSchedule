package com.qadri.billingschedule.ui.screen

import android.content.Context
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.qadri.billingschedule.R
import com.qadri.billingschedule.data.firestore.BookCollection
import com.qadri.billingschedule.data.session.UserSession
import com.qadri.billingschedule.model.BookModel
import com.qadri.billingschedule.ui.components.ConfirmDialog
import com.qadri.billingschedule.ui.components.TopAppBarChild
import com.qadri.billingschedule.ui.components.fields.InputField
import com.qadri.billingschedule.ui.theme.InvoiceCardColor
import com.qadri.billingschedule.ui.theme.PrimaryContainer
import com.qadri.billingschedule.viewmodel.BookSessionViewModel
import com.qadri.billingschedule.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookScreen(
    context: Context,
    navController: NavHostController,
    bookViewModel: BookViewModel = viewModel(),
    bookSessionViewModel: BookSessionViewModel = viewModel()
) {
    val userAuth = UserSession(context).getUserSession()
    val userAuthUid = userAuth["uid"].toString()

    var isRefreshing by remember { mutableStateOf(false) }
    var isOpenModalEdit by remember { mutableStateOf(false) }
    var isOpenModalAdd by remember { mutableStateOf(false) }

    // view model
    val bookSession by bookSessionViewModel.book.collectAsState()
    val books by bookViewModel.books.collectAsState()
    val fetchBooksData = {
        bookViewModel.fetchBookByUid(userAuthUid, onComplete = {
            isRefreshing = false
        })
    }

    // edit data
    var editSelectBook by remember { mutableStateOf(BookModel()) }

    LaunchedEffect(userAuthUid) {
        // first load
        fetchBooksData()
    }

    Scaffold(
        topBar = {
            TopAppBarChild(title = "Books", onBackClick = { navController.popBackStack() })
        },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth()) {
                FloatingActionButton(
                    onClick = {
                        isOpenModalAdd = true
                    },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .align(Alignment.Center) // Pusatkan horizontal
                        .offset(y = -24.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                }
            }
        }
    ) { paddingValues ->

        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing = isRefreshing),
            onRefresh = {
                isRefreshing = true
                fetchBooksData()
            }
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(books) { item ->
                            ListItemCard(
                                item,
                                textColor = if(bookSession.bookId == item.bookId) PrimaryContainer else Color.LightGray,
                                onClick = {
                                    editSelectBook = item
                                    isOpenModalEdit = true
                                }
                            )
                        }
                    }
                }
            }
        }

        ModalAdd(
            isOpenModalAdd,
            onDismiss = { isOpenModalAdd = false },
            onSuccess = {
                fetchBooksData()
                isOpenModalAdd = false
            },
            userAuthUid = userAuthUid
        )

        ModalEdit(
            isOpenModalEdit,
            bookData = editSelectBook,
            isUse = bookSession.bookId == editSelectBook.bookId,
            onDismiss = { isOpenModalEdit = false },
            onSuccess = {
                fetchBooksData()
                isOpenModalEdit = false
            },
            onChangeUse = { changeBook ->
                bookSessionViewModel.setBookSession(changeBook)
                isOpenModalEdit = false
            }
        )
    }
}


@Composable
fun ListItemCard(item: BookModel, textColor: Color, onClick: () -> Unit) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp), // border radius
        elevation = CardDefaults.cardElevation(0.8.dp), // Tambahkan shadow
        colors = CardDefaults.cardColors(
            containerColor = InvoiceCardColor,
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(12.dp)
        ) {

            Column(
                modifier = Modifier.weight(2f)
            ) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = textColor,
                    lineHeight = 15.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = "Detail",
                    modifier = Modifier.size(18.dp),
                    tint = Color.LightGray
                )
            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalEdit(isOpen: Boolean, isUse: Boolean, bookData: BookModel, onDismiss: () -> Unit, onSuccess: () -> Unit, onChangeUse: (BookModel) -> Unit) {

    val bookCollection = BookCollection()

    val sheetState = rememberModalBottomSheetState()
    var updateBook by remember { mutableStateOf(BookModel()) }
    var bookError by remember { mutableStateOf("") }
    var isConfirmDelete by remember { mutableStateOf(false) }

    val modalDismiss = {
        onDismiss()
    }

    val modalSuccess = {
        onSuccess()
    }

    Log.d("ModalEdit", "$bookData")

    LaunchedEffect(isOpen) {
        updateBook = bookData
        bookError = ""
    }

    if (isOpen) {
        ModalBottomSheet(
            onDismissRequest = modalDismiss,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                InputField(
                    value = updateBook.title,
                    label = "book",
                    onValueChange = {
                        updateBook = updateBook.copy(title = it)
                        bookError = ""
                    },
                    errorMessage = bookError
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        // Submit
                        when {
                            updateBook.title.isBlank()
                                -> bookError = "Name is empty.."

                            else -> {
                                // Valid
                                bookCollection.updateBook(
                                    updateBook,
                                    onSuccess = {
                                        modalSuccess()
                                    }, onFailure = {
                                        // failed
                                    }
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryContainer,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Update")
                }

                if(!isUse)
                {
                    Button(
                        onClick = { onChangeUse(updateBook) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryContainer,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Use")
                    }

                    TextButton(
                        onClick = { isConfirmDelete = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Delete", color = Color.Red)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    ConfirmDialog(
        title = "Delete",
        desc = "Are you sure want to delete?",
        isConfirmDelete,
        onDismiss = {
            isConfirmDelete = false
        },
        onConfirm = {
            bookCollection.deleteBook(updateBook.bookId, onSuccess = {
                isConfirmDelete = false
                modalSuccess()
            })
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalAdd(isOpen: Boolean, onDismiss: () -> Unit, onSuccess: () -> Unit, userAuthUid: String) {

    val sheetState = rememberModalBottomSheetState()
    var title by remember { mutableStateOf("") }
    var bookError by remember { mutableStateOf("") }

    val resetForm = {
        title = ""
        bookError = ""
    }

    val modalDismiss = {
        resetForm()
        onDismiss()
    }

    val modalSuccess = {
        resetForm()
        onSuccess()
    }

    if (isOpen) {
        ModalBottomSheet(
            onDismissRequest = modalDismiss,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                InputField(
                    value = title,
                    label = "book",
                    onValueChange = {
                        title = it
                        bookError = ""
                    },
                    errorMessage = bookError
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        // Submit
                        when {
                            title.isBlank()
                                -> bookError = "Name is empty.."

                            else -> {
                                // Valid
                                BookCollection().createBook(
                                    uid = userAuthUid,
                                    title = title,
                                    onSuccess = {
                                        modalSuccess()
                                    },
                                    onFailure = {
                                        // Toast.makeText(context, "Oops, something went wrong..", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryContainer,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = stringResource(R.string.label_save))
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}