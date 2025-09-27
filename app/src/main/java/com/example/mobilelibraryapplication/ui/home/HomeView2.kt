package com.example.mobilelibraryapplication.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.mobilelibraryapplication.data.book.Book
import com.example.mobilelibraryapplication.data.book.BookViewModel
import com.example.mobilelibraryapplication.data.scheduleNotification
import com.example.mobilelibraryapplication.data.user.User
import com.example.mobilelibraryapplication.data.user.UserViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView2(
    navController: NavController,
    isSignedIn: Boolean?,
    books: List<Book>,
    bookViewModel: BookViewModel,
    userViewModel: UserViewModel,
    users: List<User>
) {


    Scaffold(
        topBar = {
            if (isSignedIn != true) {
                TopAppBar(
                    title = {
                        Text("Home")
                    },
                    actions = {
                        // This will be implemented later on
                        //
                        //TextButton(
                        //    onClick = { navController.navigate("login") }
                        //) {
                        //    Text("Log in")
                        //}
                        IconButton(onClick = {navController.navigate("users")}) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = "Users")
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = {
                        Text("Home")
                    },
                    actions ={
                        IconButton(onClick = {navController.navigate("users")}) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = "Users")
                        }
                    }
                )
            }

        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("addBook") }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add book")
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            items(books) { book ->
                BookCard(book = book, navController, bookViewModel, userViewModel, users)
            }
        }
    }
}

@Composable
fun UserCreationDialog(onDismiss: () -> Unit, viewModel: UserViewModel, name: String = "", user: User? = null) {

    var userName: String by remember { mutableStateOf(name) }

    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ){
            Column(modifier = Modifier.wrapContentWidth().padding(16.dp), horizontalAlignment = Alignment.End) {

                Text("Create User", modifier = Modifier.align(Alignment.Start), style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("Username") }
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(
                    onClick = {
                        if (name.isNotEmpty()) {
                            viewModel.updateUser(User(userName, user!!.id, user.pic, user.issuedBooks))
                        } else
                            viewModel.insertUser(User(name = userName, pic = "", issuedBooks = listOf()))
                        onDismiss()
                    }
                ) {
                    Text("Create")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCard(
    book: Book,
    navController: NavController,
    viewModel: BookViewModel,
    userViewModel: UserViewModel,
    users: List<User>
) {

    var showModalBottomSheet by remember { mutableStateOf(false) }

    var showUserDialog by remember { mutableStateOf(false) }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    var selectedUser by remember { mutableStateOf<User>(User("", 0, "", listOf())) }

    val context = LocalContext.current


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                showModalBottomSheet = true
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title ?: "No Title",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "by ${book.author}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = if (book.available == true) "Available" else "Issued",
                style = MaterialTheme.typography.bodySmall,
                color = if (book.available == true) Color.Green else Color.Red,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (showDeleteConfirmDialog) {
        Dialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.wrapContentWidth().padding(16.dp), horizontalAlignment = Alignment.End) {
                    Text("Are you sure you want to delete this book?", modifier = Modifier.align(Alignment.Start), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(
                            onClick = { showDeleteConfirmDialog = false }
                        ) {
                            Text("Cancel")
                        }
                        TextButton(
                            onClick = {
                                viewModel.deleteBook(book)
                                showDeleteConfirmDialog = false
                            }
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }

    if (showModalBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showModalBottomSheet = false },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .padding(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(
                            book.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "Author: ${book.author}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Thin)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            showDeleteConfirmDialog = true
                        }
                    ) {
                        Text("Delete", color = Color.Red)
                    }

                }


                if (book.available == true) {
                    SearchBar(
                        onUserDialog = {
                            selectedUser = it
                            showUserDialog = true
                        },
                        users
                    )
                } else {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Issued by ${book.bookedBy?.name}")
                        TextButton(onClick = {
                            viewModel.updateBookAvailability(
                                book.id,
                                true
                            )
                            showModalBottomSheet = false
                        }) {
                            Text("Return")
                        }
                    }
                }
            }
        }
    }
    if (showUserDialog) {
        UserDialog(
            selectedUser!!,
            onDismiss = { showUserDialog = false },
            viewModel,
            onDismissUserDialog = { showUserDialog = false },
            book,
            userViewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(onUserDialog: (User) -> Unit, users: List<User>) {
    var searchText by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    // Filter users based on search text
    val filteredUsers = remember(searchText) {
        if (searchText.isEmpty()) {
            users
        } else {
            users.filter { user ->
                user.name?.contains(searchText, ignoreCase = true) ?: false
            }
        }
    }

    Column {
        val colors1 = SearchBarDefaults.colors()
        // This content appears when search is active
        // You can add suggestions here if needed
        SearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = searchText,
                    onQueryChange = { searchText = it },
                    onSearch = { isSearchActive = false },
                    expanded = false,
                    onExpandedChange = { isSearchActive = it },
                    placeholder = {
                        Text("Search users...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchText = ""
                                    isSearchActive = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear"
                                )
                            }
                        }
                    },
                    colors = colors1.inputFieldColors,
                )
            },
            expanded = isSearchActive,
            onExpandedChange = { isSearchActive = it },
            modifier = Modifier.fillMaxWidth(),
            shape = SearchBarDefaults.inputFieldShape,
            colors = colors1,
            tonalElevation = SearchBarDefaults.TonalElevation,
            shadowElevation = SearchBarDefaults.ShadowElevation,
            windowInsets = SearchBarDefaults.windowInsets,
            // This content appears when search is active
            // You can add suggestions here if needed
            content = { // This content appears when search is active
                // You can add suggestions here if needed
            },
        )

        // Show results when there's search text
        if (searchText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Search Results (${filteredUsers.size})",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredUsers.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    items(filteredUsers) { user ->
                        UserCard(
                            user = user,
                            onClick = {
                                onUserDialog(user)
                            }
                        )
                    }
                }
            } else {
                Text(
                    text = "No users found",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Composable
fun UserCard(
    user: User,
    onClick: (User) -> Unit
) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick(user) },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (user.pic.isNullOrEmpty()) {
                // User avatar placeholder
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.name?.take(1)?.uppercase() ?: "1",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = user.name ?: "",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun UserDialog(
    user: User,
    onDismiss: () -> Unit,
    viewModel: BookViewModel,
    onDismissUserDialog: () -> Unit,
    book: Book,
    userViewModel: UserViewModel
) {

    val context = LocalContext.current


    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Issue this book to ${user.name}")

                Spacer(modifier = Modifier.height(32.dp))


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DateSelector(
                        selectedDateCallback = {
                            scheduleNotification(context, it)
                        }
                    )

                    TextButton(
                        onClick = {
                            viewModel.updateBookAvailability(book.id, false)
                            viewModel.updateIssuedUser(book.id, user.name!!)
                            userViewModel.updateIssuedBooks(user.id, user.issuedBooks?.plus(Pair(
                                book.title, false)) ?: listOf(Pair(book.title, false)))
                            onDismiss()
                            onDismissUserDialog()
                        }
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSelector(selectedDateCallback: (Long) -> Unit) {
    var showDatePickerInternal by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val confirmEnabled by remember {
        derivedStateOf { datePickerState.selectedDateMillis != null }
    }
    var currentSelectedDate by remember { mutableStateOf<Long?>(null) }
    val context = LocalContext.current

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            showDatePickerInternal = true
        } else {
            // Handle permission denial if needed (e.g., show a message)
        }
    }

    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    Button(onClick = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    showDatePickerInternal = true
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            showDatePickerInternal = true
        }
    }) {
        Text(text = currentSelectedDate?.let { dateFormatter.format(java.util.Date(it)) }
            ?: "Select a date")
    }

    if (showDatePickerInternal) {
        DatePickerDialog(
            onDismissRequest = {
                showDatePickerInternal = false
            },
            confirmButton = {
                Button(
                    onClick = {
                        currentSelectedDate = datePickerState.selectedDateMillis
                        showDatePickerInternal = false
                        currentSelectedDate?.let { selectedDateCallback(it) }
                    },
                    enabled = confirmEnabled
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showDatePickerInternal = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
